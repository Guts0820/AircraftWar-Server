import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    public static final List<Socket> mList = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        int port1 = 9999; // 登录/注册端口
        int port2 = 8888; // 联机对战端口

        try {
            ServerSocket serverSocket1 = new ServerSocket(port1);
            ServerSocket serverSocket2 = new ServerSocket(port2);

            System.out.println("Server IP: " + InetAddress.getLocalHost().getHostAddress());
            System.out.println("Server started.");
            System.out.println("9999 -> user login/register");
            System.out.println("8888 -> online game");

            Thread userThread = new Thread(() -> {
                try {
                    acceptConnections1(serverSocket1);
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("9999 thread error: " + e.getMessage());
                    e.printStackTrace();
                }
            });

            Thread gameThread = new Thread(() -> {
                try {
                    acceptConnections2(serverSocket2);
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("8888 thread error: " + e.getMessage());
                    e.printStackTrace();
                }
            });

            userThread.start();
            gameThread.start();

        } catch (IOException e) {
            System.out.println("Server start failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 处理 9999：登录/注册
     */
    private static void acceptConnections1(ServerSocket serverSocket) throws IOException, ClassNotFoundException {
        while (true) {
            System.out.println("9999 waiting user client connect...");
            Socket socket = serverSocket.accept();
            System.out.println("9999 accept client connect: " + socket);
            new Thread(new MySever(socket)).start();
        }
    }

    /**
     * 处理 8888：联机对战
     */
    private static void acceptConnections2(ServerSocket serverSocket) throws IOException, ClassNotFoundException {
        while (true) {
            System.out.println("8888 waiting player1 connect...");
            Socket socket1 = serverSocket.accept();
            System.out.println("8888 player1 connected: " + socket1);

            System.out.println("8888 waiting player2 connect...");
            Socket socket2 = serverSocket.accept();
            System.out.println("8888 player2 connected: " + socket2);

            mList.add(socket1);
            mList.add(socket2);
            System.out.println("Current online socket count: " + mList.size());

            String user1 = getLatestUserName(2); // 倒数第二个登录用户
            String user2 = getLatestUserName(1); // 最后一个登录用户

            System.out.println("Match users: " + user1 + " VS " + user2);

            new Thread(new OnlineSever(socket1, socket2, user1, user2)).start();
            new Thread(new OnlineSever(socket2, socket1, user2, user1)).start();
        }
    }

    /**
     * 获取最近登录的用户名
     * offset = 1 表示最后一个登录的用户
     * offset = 2 表示倒数第二个登录的用户
     */
    private static String getLatestUserName(int offset) {
        synchronized (MySever.class) {
            int index = MySever.count - offset + 1;
            String userName = MySever.map.get(index);

            if (userName == null) {
                return "unknown";
            }
            return userName;
        }
    }
}
