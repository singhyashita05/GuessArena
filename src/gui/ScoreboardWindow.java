/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ScoreboardWindow extends JFrame {

    private DefaultTableModel model;
    private JTable table;

    public ScoreboardWindow() {

        setTitle("GuessArena - Scoreboard");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(
                new Color(25, 20, 40)
        );

        JLabel title = new JLabel(
                "GUESSARENA SCOREBOARD",
                SwingConstants.CENTER
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        title.setForeground(
                new Color(190, 160, 255)
        );

        model = new DefaultTableModel(
                new String[]{"Rank", "Player", "Score"}, 0
        );

        table = new JTable(model);

        table.setFont(new Font("Arial", Font.PLAIN, 15));
        table.setRowHeight(30);
        table.setBackground(new Color(35, 29, 52));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(110, 65, 180));

        table.getTableHeader().setBackground(
                new Color(110, 65, 180)
        );

        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(table);

        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(
                e -> dispose()
        );

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(25, 20, 40));
        bottomPanel.add(closeButton);

        setLayout(new BorderLayout(10, 10));

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void updateScores(String scoreData) {

        model.setRowCount(0);

        scoreData = scoreData.replace("{", "")
                             .replace("}", "");

        String[] entries = scoreData.split(",");

        java.util.List<String[]> players =
                new java.util.ArrayList<>();

        for (String entry : entries) {

            String[] parts = entry.trim().split("=");

            if (parts.length == 2) {

                players.add(parts);
            }
        }

        players.sort((a, b) ->
                Integer.compare(
                        Integer.parseInt(b[1].trim()),
                        Integer.parseInt(a[1].trim())
                )
        );

        int rank = 1;

        for (String[] player : players) {

            model.addRow(new Object[]{
                    rank++,
                    player[0].trim(),
                    player[1].trim()
            });
        }
    }
}
