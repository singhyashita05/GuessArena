/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package model;

public class PlayerTest {

    public static void main(String[] args) {

        Player p1 = new Player(1, "Player1");

        System.out.println("Player ID: " + p1.getPlayerId());
        System.out.println("Username: " + p1.getUsername());
        System.out.println("Initial Score: " + p1.getTotalScore());

        p1.addPoints(10);
        p1.addPoints(5);

        System.out.println("Updated Score: " + p1.getTotalScore());
    }
}

