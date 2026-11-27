/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;

import model.GameMessage;
import manager.GameManager;
import manager.GameSession;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;

    private String username;
    private boolean registered = false;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {

            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();

            input = new ObjectInputStream(socket.getInputStream());

            System.out.println("Client communication started!");

            while (true) {

                GameMessage message = (GameMessage) input.readObject();

                if (!registered) {

                    username = message.getSender();

                    // Attempt to join the lobby
                    if (!GameManager.addClient(this)) {
                        return;
                    }

                    registered = true;
                }

                String content = message.getContent().trim();

                if (content.startsWith("/start ")) {

                    String mode = content.substring(7).trim();

                    GameSession session = GameManager.getSession();

                    String result = session.startGame(mode);

                    GameManager.broadcast("SERVER", result);

                } else if (content.startsWith("/guess ")) {

                    String guess = content.substring(7).trim();

                    GameSession session = GameManager.getSession();

                    String result = session.submitGuess(username, guess);

                    GameManager.broadcast("SERVER", result);

                } else if (content.equalsIgnoreCase("/scores")) {

                    GameManager.broadcast(
                            "SERVER",
                            GameManager.getSession().getScores().toString()
                    );

                } else {

                    System.out.println(username + ": " + content);

                    GameManager.broadcast(username, content);
                }
            }

        } catch (IOException | ClassNotFoundException e) {

            System.out.println(username + " disconnected.");

        } finally {

            if (registered) {
                GameManager.removeClient(this);
            }

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(GameMessage message) {

        try {

            if (output != null) {
                output.writeObject(message);
                output.flush();
            }

        } catch (IOException e) {

            System.out.println("Error sending message.");
        }
    }

    public String getUsername() {
        return username;
    }
}