/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package manager;

import java.util.ArrayList;
import java.util.List;
import server.ClientHandler;
import model.GameMessage;

public class GameManager {

    private static List<ClientHandler> clients = new ArrayList<>();
    private static GameSession session = new GameSession();

    // Add a player to the lobby
    public static synchronized boolean addClient(ClientHandler client) {

        // Prevent joining during a running game
        if (session.isGameStarted()) {

            client.sendMessage(new GameMessage(
                    "CHAT",
                    "SERVER",
                    "A game is already running. You cannot join now."
            ));

            return false;
        }

        // Maximum 4 players
        if (clients.size() >= 4) {

            client.sendMessage(new GameMessage(
                    "CHAT",
                    "SERVER",
                    "Lobby is full! Maximum 4 players allowed."
            ));

            return false;
        }

        clients.add(client);
        session.addPlayer(client.getUsername());

        broadcast("SERVER",
                client.getUsername() + " joined the lobby!");

        broadcastLobbyStatus();

        System.out.println("Players connected: " + clients.size());

        return true;
    }

    // Remove a player
    public static synchronized void removeClient(ClientHandler client) {

        clients.remove(client);

        broadcast("SERVER", "A player left the lobby/game.");

        broadcastLobbyStatus();

        System.out.println("Players connected: " + clients.size());
    }

    // Send message to all connected clients
    public static synchronized void broadcast(String sender, String message) {

        GameMessage gameMessage = new GameMessage(
                "CHAT",
                sender,
                message
        );

        for (ClientHandler client : clients) {
            client.sendMessage(gameMessage);
        }
    }

    // Broadcast lobby count and player names
    public static synchronized void broadcastLobbyStatus() {

        broadcast("SERVER",
                "Players in lobby: " + clients.size() + "/4");

        broadcast("LOBBY",
                "Lobby Players: " + getLobbyPlayers());
    }

    // Get number of connected players
    public static synchronized int getPlayerCount() {
        return clients.size();
    }

    // Get usernames of connected players
    public static synchronized String getLobbyPlayers() {

        StringBuilder players = new StringBuilder();

        for (ClientHandler client : clients) {

            if (players.length() > 0) {
                players.append(", ");
            }

            players.append(client.getUsername());
        }

        return players.toString();
    }

    // Get current game session
    public static GameSession getSession() {
        return session;
    }
}