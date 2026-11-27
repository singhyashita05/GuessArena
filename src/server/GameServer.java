/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;
/**
 *
 * @author rakes
 */

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    private ServerSocket serverSocket;

    public void startServer() {

        try {
            serverSocket = new ServerSocket(5000);

            System.out.println("GuessArena Server started!");
            System.out.println("Waiting for players...");

            while (true) {
                Socket socket = serverSocket.accept();

                System.out.println("A player connected!");

               Thread thread = new Thread(new ClientHandler(socket));
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error!");
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.startServer();
    }
}
