import Dao.Player;
import Dao.PlayerDaoImpl;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class MySever implements Runnable {

    private final Socket socket;
    private final PrintWriter writer;
    private final BufferedReader reader;
    private final PlayerDaoImpl playerDao;

    private String request = "";
    private String userID = "";
    private String userPassword = "";

    public static int count = 0;
    public static HashMap<Integer, String> map = new HashMap<>();

    public MySever(Socket socket) throws IOException, ClassNotFoundException {
        this.socket = socket;
        this.reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );
        this.writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true
        );
        this.playerDao = new PlayerDaoImpl();
    }

    @Override
    public void run() {
        System.out.println("waiting client message: " + socket);

        try {
            String content;
            while ((content = reader.readLine()) != null) {
                System.out.println("receive from client: " + content);

                parserJson(content);

                switch (request) {
                    case "register":
                        judgeRegister();
                        break;
                    case "login":
                        judgeLogin();
                        break;
                    default:
                        writer.println("unknown_operation");
                        System.out.println("unknown_operation");
                        break;
                }
            }

        } catch (JSONException e) {
            System.out.println("json parse error: " + e.getMessage());
            writer.println("json_error");
        } catch (IOException e) {
            System.out.println("io error: " + e.getMessage());
        } finally {
            closeQuietly(reader);
            closeQuietly(writer);
            closeSocket();
            System.out.println("client disconnected: " + socket);
        }
    }

    public void parserJson(String content) throws JSONException {
        JSONObject jsonObject = new JSONObject(content);

        request = jsonObject.getString("operation");
        userID = jsonObject.getString("ID");
        userPassword = jsonObject.getString("PSW");

        System.out.println("request = " + request + ", ID = " + userID + ", PSW = " + userPassword);
    }

    private void judgeRegister() {
        try {
            List<Player> players = playerDao.getPlayers();

            for (Player player : players) {
                if (Objects.equals(player.name, userID)) {
                    writer.println("register_failed");
                    System.out.println("register_failed");
                    return;
                }
            }

            playerDao.addPlayers(userID, userPassword);
            writer.println("register_success");
            System.out.println("register_success");

        } catch (Exception e) {
            System.out.println("register error: " + e.getMessage());
            writer.println("register_error");
        }
    }

    private void judgeLogin() {
        try {
            List<Player> players = playerDao.getPlayers();

            for (Player player : players) {
                if (Objects.equals(player.name, userID)) {
                    if (Objects.equals(player.passWord, userPassword)) {
                        writer.println("login_success");
                        System.out.println("login_success");

                        synchronized (MySever.class) {
                            count++;
                            map.put(count, userID);   //记录登陆顺序
                            System.out.println("login count = " + count + ", user = " + userID);
                        }
                    } else {
                        writer.println("password_failed");
                        System.out.println("password_failed");
                    }
                    return;
                }
            }

            writer.println("userID_failed");
            System.out.println("userID_failed");

        } catch (Exception e) {
            System.out.println("login error: " + e.getMessage());
            writer.println("login_error");
        }
    }

    private void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                System.out.println("close resource error: " + e.getMessage());
            }
        }
    }

    private void closeSocket() {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("close socket error: " + e.getMessage());
            }
        }
    }
}
