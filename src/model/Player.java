/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package model;
/**
 *
 * @author rakes
 */

import java.io.Serializable;

public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private int playerId;
    private String username;
    private int totalScore;

    public Player(int playerId, String username) {
        this.playerId = playerId;
        this.username = username;
        this.totalScore = 0;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void addPoints(int points) {
        this.totalScore += points;
    }
}

