/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import model.GameMessage;

public class GameClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 5000);

            ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();

            ObjectInputStream input = new ObjectInputStream(socket.getInputStream());

            Scanner scanner = new Scanner(System.in);

            System.out.println("Connected to GuessArena!");

            System.out.print("Enter username: ");
            String username = scanner.nextLine();

            // Receiving messages in background
            Thread receiver = new Thread(() -> {

                try {
                    while (true) {

                        GameMessage message = (GameMessage) input.readObject();

                        System.out.println("\n" + message.getSender() + ": " + message.getContent());
                    }

                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Disconnected from server.");
                }
            });

            receiver.start();

            // Sending messages
            while (true) {

                String text = scanner.nextLine();

                if (text.equalsIgnoreCase("exit")) {
                    socket.close();
                    break;
                }

                GameMessage message = new GameMessage(
                        "CHAT",
                        username,
                        text
                );

                output.writeObject(message);
                output.flush();
            }

        } catch (IOException e) {
            System.out.println("Client error!");
            e.printStackTrace();
        }
    }
}