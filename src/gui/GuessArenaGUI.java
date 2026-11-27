/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package gui;

import javax.swing.*;
import java.awt.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;

import model.GameMessage;

public class GuessArenaGUI extends JFrame {

    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField guessField;

    private JLabel lobbyLabel;
    private JLabel statusLabel;
    private JLabel roundLabel;
    private JLabel timerLabel;

    private ScoreboardWindow scoreboardWindow;

    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    private String username;

    private final Color BACKGROUND = new Color(25, 20, 40);
    private final Color PURPLE = new Color(110, 65, 180);
    private final Color LIGHT_PURPLE = new Color(190, 160, 255);
    private final Color WHITE = Color.WHITE;

    public GuessArenaGUI() {

        setTitle("GuessArena");
        setSize(750, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(BACKGROUND);

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(BACKGROUND);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        java.net.URL logoURL = getClass().getResource("logo.png");

        ImageIcon icon;

        if (logoURL != null) {
            icon = new ImageIcon(logoURL);
        } else {
            icon = new ImageIcon("src/gui/logo.png");
        }

        if (icon.getIconWidth() > 0) {

            Image image = icon.getImage().getScaledInstance(
                    100, 100, Image.SCALE_SMOOTH
            );

            logoLabel.setIcon(new ImageIcon(image));
        }

        JLabel titleLabel = new JLabel("GUESSARENA");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(LIGHT_PURPLE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("GUESS • PLAY • WIN");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(Box.createVerticalStrut(10));
        header.add(logoLabel);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(10));

        add(header, BorderLayout.NORTH);

        // GAME CONTROLS
        JPanel controlsPanel = new JPanel(
                new GridLayout(1, 3, 10, 10)
        );

        controlsPanel.setBackground(BACKGROUND);
        controlsPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        );

        JButton numberButton = createButton("Number Mode");
        JButton wordButton = createButton("Word Mode");
        JButton scoreButton = createButton("View Scores");

        controlsPanel.add(numberButton);
        controlsPanel.add(wordButton);
        controlsPanel.add(scoreButton);

        numberButton.addActionListener(
                e -> sendCommand("/start number")
        );

        wordButton.addActionListener(
                e -> sendCommand("/start word")
        );

        // SCOREBOARD BUTTON
        scoreButton.addActionListener(e -> {

            if (scoreboardWindow == null ||
                    !scoreboardWindow.isDisplayable()) {

                scoreboardWindow = new ScoreboardWindow();
                scoreboardWindow.setVisible(true);

            } else {

                scoreboardWindow.setVisible(true);
                scoreboardWindow.toFront();
            }

            sendCommand("/scores");
        });

        // LOBBY DISPLAY
        lobbyLabel = new JLabel("Lobby Players: Waiting...");
        lobbyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        lobbyLabel.setForeground(LIGHT_PURPLE);
        lobbyLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );
        lobbyLabel.setBackground(new Color(35, 29, 52));
        lobbyLabel.setOpaque(true);

        // GAME STATUS PANEL
        JPanel statusPanel = new JPanel(
                new GridLayout(1, 3, 10, 10)
        );

        statusPanel.setBackground(new Color(35, 29, 52));
        statusPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        statusLabel = createStatusLabel("Status: Waiting");
        roundLabel = createStatusLabel("Round: --");
        timerLabel = createStatusLabel("Timer: --");

        statusPanel.add(statusLabel);
        statusPanel.add(roundLabel);
        statusPanel.add(timerLabel);

        // CHAT AREA
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 15));
        chatArea.setBackground(new Color(35, 29, 52));
        chatArea.setForeground(WHITE);
        chatArea.setCaretColor(WHITE);
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(PURPLE, 2)
        );

        // GUESS INPUT
        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.PLAIN, 16));
        guessField.setBackground(new Color(45, 38, 65));
        guessField.setForeground(WHITE);
        guessField.setCaretColor(WHITE);

        JButton guessButton = createButton("Submit Guess");

        JPanel guessPanel = new JPanel(new BorderLayout(10, 10));
        guessPanel.setBackground(BACKGROUND);
        guessPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        );

        guessPanel.add(guessField, BorderLayout.CENTER);
        guessPanel.add(guessButton, BorderLayout.EAST);

        guessButton.addActionListener(e -> submitGuess());
        guessField.addActionListener(e -> submitGuess());

        // CENTER CONTENT
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(BACKGROUND);

        // TOP SECTION
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(BACKGROUND);

        topPanel.add(controlsPanel);
        topPanel.add(lobbyLabel);
        topPanel.add(statusPanel);

        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(guessPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // CHAT INPUT
        messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 16));
        messageField.setBackground(new Color(45, 38, 65));
        messageField.setForeground(WHITE);
        messageField.setCaretColor(WHITE);

        JButton sendButton = createButton("Send");

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(BACKGROUND);
        bottomPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 15, 15)
        );

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        add(bottomPanel, BorderLayout.SOUTH);

        connectToServer();
    }

    // CREATE STATUS LABEL
    private JLabel createStatusLabel(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(LIGHT_PURPLE);

        return label;
    }

    // CREATE BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(PURPLE);
        button.setForeground(WHITE);
        button.setFocusPainted(false);

        return button;
    }

    // SUBMIT GUESS
    private void submitGuess() {

        String guess = guessField.getText().trim();

        if (guess.isEmpty()) {
            return;
        }

        sendCommand("/guess " + guess);
        guessField.setText("");
    }

    // SEND GAME COMMAND
    private void sendCommand(String command) {
        sendToServer("CHAT", username, command);
    }

    // CONNECT TO SERVER
    private void connectToServer() {

        username = JOptionPane.showInputDialog(
                this,
                "Enter your username:",
                "GuessArena Login",
                JOptionPane.PLAIN_MESSAGE
        );

        if (username == null || username.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username is required!"
            );

            dispose();
            return;
        }

        username = username.trim();

        try {

            socket = new Socket("localhost", 5000);

            output = new ObjectOutputStream(
                    socket.getOutputStream()
            );
            output.flush();

            input = new ObjectInputStream(
                    socket.getInputStream()
            );

            appendMessage("Connected to GuessArena!");

            sendToServer(
                    "CHAT",
                    username,
                    "joined the lobby"
            );

            // RECEIVER THREAD
            Thread receiver = new Thread(() -> {

                try {

                    while (true) {

                        GameMessage message =
                                (GameMessage) input.readObject();

                        // UPDATE LOBBY DISPLAY
                        if (message.getSender().equals("LOBBY")) {

                            SwingUtilities.invokeLater(() ->
                                    lobbyLabel.setText(
                                            message.getContent()
                                    )
                            );

                        // UPDATE TIMER
                        } else if (message.getSender().equals("TIMER")) {

                            SwingUtilities.invokeLater(() ->
                                    timerLabel.setText(
                                            message.getContent()
                                    )
                            );

                            appendMessage(
                                    message.getSender() + ": "
                                    + message.getContent()
                            );

                        // UPDATE SCOREBOARD
                        } else if (message.getContent().trim().startsWith("{")
                                && message.getContent().trim().endsWith("}")) {

                            SwingUtilities.invokeLater(() -> {

                                if (scoreboardWindow != null
                                        && scoreboardWindow.isDisplayable()) {

                                    scoreboardWindow.updateScores(
                                            message.getContent()
                                    );
                                }
                            });

                            appendMessage("Scoreboard updated!");

                        } else {

                            updateGameStatus(message.getContent());

                            appendMessage(
                                    message.getSender() + ": "
                                    + message.getContent()
                            );
                        }
                    }

                } catch (IOException | ClassNotFoundException e) {

                    appendMessage("Disconnected from server.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

        } catch (IOException e) {

            appendMessage("Unable to connect to server!");

            JOptionPane.showMessageDialog(
                    this,
                    "Server is not running!"
            );
        }
    }

    // UPDATE GAME STATUS AND ROUND
    private void updateGameStatus(String content) {

        SwingUtilities.invokeLater(() -> {

            String text = content.toLowerCase();

            // FIXED ROUND DETECTION
            // Finds the round information even inside multiline messages
            java.util.regex.Matcher matcher =
                    java.util.regex.Pattern.compile(
                            "round\\s+(\\d+)\\s+of\\s+(\\d+)",
                            java.util.regex.Pattern.CASE_INSENSITIVE
                    ).matcher(content);

            if (matcher.find()) {

                roundLabel.setText(
                        "Round: " + matcher.group(1)
                        + " / " + matcher.group(2)
                );
            }

            // DETECT GAME START
            if (text.contains("game started")) {

                statusLabel.setText("Status: Running");
            }

            // DETECT GAME END
            if (text.contains("game over")
                    || text.contains("game finished")
                    || text.contains("all rounds completed")) {

                statusLabel.setText("Status: Finished");
                timerLabel.setText("Timer: --");
            }

            // DETECT WAITING STATE
            if (text.contains("waiting for players")
                    || text.contains("waiting for")) {

                statusLabel.setText("Status: Waiting");
            }

            // DETECT ROUND TRANSITION
            if (text.contains("round") && text.contains("begins")) {

                statusLabel.setText("Status: Running");
                timerLabel.setText("Timer: Starting...");
            }
        });
    }

    // SEND CHAT MESSAGE
    private void sendMessage() {

        String text = messageField.getText().trim();

        if (text.isEmpty()) {
            return;
        }

        sendToServer("CHAT", username, text);
        messageField.setText("");
    }

    // SEND DATA TO SERVER
    private void sendToServer(
            String type,
            String sender,
            String content) {

        try {

            if (output != null) {

                GameMessage message = new GameMessage(
                        type,
                        sender,
                        content
                );

                output.writeObject(message);
                output.flush();
            }

        } catch (IOException e) {

            appendMessage("Error sending message.");
        }
    }

    // DISPLAY MESSAGE
    private void appendMessage(String message) {

        SwingUtilities.invokeLater(() -> {

            chatArea.append(message + "\n");

            chatArea.setCaretPosition(
                    chatArea.getDocument().getLength()
            );
        });
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GuessArenaGUI gui = new GuessArenaGUI();
            gui.setVisible(true);
        });
    }
}