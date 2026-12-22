package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    boolean addClient(ClientHandler client, String username) {
        return clients.putIfAbsent(username, client) == null;
    }

    boolean removeClient(String username, ClientHandler client){
        return clients.remove(username,client);
    }

    ClientHandler getClient(String username){
        return clients.get(username);
    }

    String[] getActiveUsers() {
        return clients.keySet().toArray(new String[0]);
    }

}
