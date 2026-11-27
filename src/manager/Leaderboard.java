/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package manager;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class Leaderboard {

    public static List<Map.Entry<String, Integer>> getRanking(
            Map<String, Integer> scores) {

        List<Map.Entry<String, Integer>> ranking =
                new ArrayList<>(scores.entrySet());

        ranking.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        return ranking;
    }

    public static String getWinner(Map<String, Integer> scores) {

        List<Map.Entry<String, Integer>> ranking = getRanking(scores);

        if (ranking.isEmpty()) {
            return "No players";
        }

        if (ranking.size() > 1 &&
                ranking.get(0).getValue().equals(ranking.get(1).getValue())) {
            return "Tie";
        }

        return ranking.get(0).getKey();
    }
}