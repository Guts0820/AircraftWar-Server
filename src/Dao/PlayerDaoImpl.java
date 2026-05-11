package Dao;


import java.util.ArrayList;
import java.util.HashMap;

public class PlayerDaoImpl {


    private ArrayList<Player> players;

    public PlayerDaoImpl(){
        players = new ArrayList<>();
    }

    public ArrayList<Player> getPlayers() {
        HashMap<String, String> list = MyDataBase.getAllUser();
        for(String i : list.keySet()){
            Player player = new Player();
            player.name=i;
            player.passWord=list.get(i);
            players.add(player);
        }
        return players;
    }

    public void addPlayers(String name,String password){
        MyDataBase.createNewAccount(name,password);
    }

}