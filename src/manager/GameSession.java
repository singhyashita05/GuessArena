/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package manager;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameSession {

    private String gameMode;
    private boolean gameStarted;
    private int currentRound;
    private final int maxRounds = 3;

    private Map<String, Integer> scores;
    private Map<String, Integer> attempts;

    private Map<String, String> roundGuesses;
    private Map<String, Boolean> roundCorrect;
    private Map<String, Integer> roundPoints;

    private GameLogic numberGame;
    private WordGameLogic wordGame;

    private int timeRemaining;
    private ScheduledExecutorService timerExecutor;
    private ScheduledFuture<?> timerTask;

    private int gameId = -1;

    public GameSession() {

        gameStarted = false;
        currentRound = 1;

        scores = new HashMap<>();
        attempts = new HashMap<>();

        roundGuesses = new HashMap<>();
        roundCorrect = new HashMap<>();
        roundPoints = new HashMap<>();

        timerExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "GuessArena-Timer");
            thread.setDaemon(true);
            return thread;
        });
    }

    public synchronized void addPlayer(String username) {
        scores.putIfAbsent(username, 0);
    }

    public synchronized String startGame(String mode) {

        if (scores.size() < 2) {
            return "At least 2 players are required!";
        }

        if (scores.size() > 4) {
            return "Maximum 4 players allowed!";
        }

        if (gameStarted) {
            return "A game is already running!";
        }

        if (!mode.equalsIgnoreCase("number")
                && !mode.equalsIgnoreCase("word")) {
            return "Invalid game mode!";
        }

        gameMode = mode.toLowerCase();
        gameStarted = true;
        currentRound = 1;
        attempts.clear();

        roundGuesses.clear();
        roundCorrect.clear();
        roundPoints.clear();

        for (String player : scores.keySet()) {
            scores.put(player, 0);
        }

        createDatabaseGame();

        if (gameMode.equals("number")) {

            numberGame = new GameLogic();
            wordGame = null;

            startTimer();

            return "Game started! Number Mode | Round 1 of 3\n"
                    + numberGame.getInitialHint() + "\n"
                    + numberGame.getRangeHint()
                    + "\nTimer: 60 seconds!";

        } else {

            wordGame = new WordGameLogic();
            numberGame = null;

            startTimer();

            return "Game started! Word Mode | Round 1 of 3\n"
                    + wordGame.getHint()
                    + "\nTimer: 60 seconds!";
        }
    }

    private void createDatabaseGame() {

        gameId = -1;

        try (Connection connection = DBConnection.getConnection()) {

            String sql = "INSERT INTO games (game_mode, total_rounds, status) "
                    + "VALUES (?, ?, ?)";

            try (PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, gameMode);
                statement.setInt(2, maxRounds);
                statement.setString(3, "RUNNING");

                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {

                    if (keys.next()) {
                        gameId = keys.getInt(1);
                    }
                }
            }

            if (gameId == -1) {
                throw new SQLException("Game ID was not generated.");
            }

            for (String username : scores.keySet()) {

                int playerId = getPlayerId(connection, username);

                String playerSQL =
                        "INSERT INTO game_players (game_id, player_id, total_score) "
                        + "VALUES (?, ?, ?)";

                try (PreparedStatement statement =
                        connection.prepareStatement(playerSQL)) {

                    statement.setInt(1, gameId);
                    statement.setInt(2, playerId);
                    statement.setInt(3, 0);

                    statement.executeUpdate();
                }
            }

            System.out.println("Game saved to database. Game ID: " + gameId);

        } catch (SQLException e) {

            System.out.println("Database game creation failed!");
            e.printStackTrace();
        }
    }

    private int getPlayerId(Connection connection, String username)
            throws SQLException {

        String selectSQL = "SELECT player_id FROM players WHERE username = ?";

        try (PreparedStatement statement =
                connection.prepareStatement(selectSQL)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("player_id");
                }
            }
        }

        String insertSQL = "INSERT INTO players (username) VALUES (?)";

        try (PreparedStatement statement =
                connection.prepareStatement(
                        insertSQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, username);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Could not obtain player ID for " + username);
    }

    public synchronized String submitGuess(String username, String guess) {

        if (!gameStarted) {
            return "No game is running!";
        }

        if (!scores.containsKey(username)) {
            return "Player not registered!";
        }

        attempts.put(username,
                attempts.getOrDefault(username, 0) + 1);

        int points = Math.max(
                10,
                100 - (attempts.get(username) - 1) * 10
        );

        boolean correct = false;
        String hint = "";

        if (gameMode.equals("number")) {

            try {

                int value = Integer.parseInt(guess.trim());

                if (value < 1 || value > 100) {
                    attempts.put(username, attempts.get(username) - 1);
                    return "Enter a number between 1 and 100!";
                }

                int result = numberGame.checkNumber(value);

                if (result == 0) {
                    correct = true;
                } else if (result < 0) {
                    hint = "Too low!";
                } else {
                    hint = "Too high!";
                }

            } catch (NumberFormatException e) {

                attempts.put(username, attempts.get(username) - 1);
                return "Enter a valid number!";
            }

        } else {

            correct = wordGame.checkWord(guess);
        }

        roundGuesses.put(username, guess);
        roundCorrect.put(username, correct);
        roundPoints.put(username, 0);

        if (!correct) {

            if (gameMode.equals("number")) {

                return username + ": " + hint + "\n"
                        + numberGame.getRangeHint();

            } else {

                return username + ": Incorrect guess!\n"
                        + wordGame.getHint();
            }
        }

        // Correct guess
        scores.put(username, scores.get(username) + points);
        roundPoints.put(username, points);

        cancelTimer();

        String result = username + " won Round " + currentRound
                + " and earned " + points + " points!";

        saveRoundResults();

        if (currentRound >= maxRounds) {

            gameStarted = false;

            result += "\nGAME OVER! Final Scores: " + scores
                    + "\nOverall Winner: "
                    + Leaderboard.getWinner(scores);

            finishDatabaseGame();
            exportMatchSummary();

        } else {

            currentRound++;
            attempts.clear();

            roundGuesses.clear();
            roundCorrect.clear();
            roundPoints.clear();

            if (gameMode.equals("number")) {

                numberGame.nextRound();

                result += "\nRound " + currentRound + " of 3 begins!"
                        + "\n" + numberGame.getInitialHint()
                        + "\n" + numberGame.getRangeHint();

            } else {

                wordGame.nextRound();

                result += "\nRound " + currentRound + " of 3 begins!"
                        + "\n" + wordGame.getHint();
            }

            startTimer();

            result += "\nTimer: 60 seconds!";
        }

        return result;
    }

    private synchronized void startTimer() {

        cancelTimer();

        timeRemaining = 60;

        timerTask = timerExecutor.scheduleAtFixedRate(() -> {

            synchronized (GameSession.this) {

                if (!gameStarted) {
                    cancelTimer();
                    return;
                }

                timeRemaining--;

                if (timeRemaining == 0) {

                    handleTimeout();

                } else if (timeRemaining % 10 == 0
                        || timeRemaining <= 5) {

                    GameManager.broadcast(
                            "TIMER",
                            "Time remaining: " + timeRemaining + " seconds!"
                    );
                }
            }

        }, 1, 1, TimeUnit.SECONDS);
    }

    private synchronized void handleTimeout() {

        cancelTimer();

        String result = "TIME UP! Round " + currentRound
                + " ended without a winner.";

        saveRoundResults();

        attempts.clear();

        if (currentRound >= maxRounds) {

            gameStarted = false;

            result += "\nGAME OVER! Final Scores: " + scores
                    + "\nOverall Winner: "
                    + Leaderboard.getWinner(scores);

            finishDatabaseGame();
            exportMatchSummary();

        } else {

            currentRound++;

            roundGuesses.clear();
            roundCorrect.clear();
            roundPoints.clear();

            if (gameMode.equals("number")) {

                numberGame.nextRound();

                result += "\nRound " + currentRound + " of 3 begins!"
                        + "\n" + numberGame.getInitialHint()
                        + "\n" + numberGame.getRangeHint();

            } else {

                wordGame.nextRound();

                result += "\nRound " + currentRound + " of 3 begins!"
                        + "\n" + wordGame.getHint();
            }

            startTimer();

            result += "\nTimer: 60 seconds!";
        }

        GameManager.broadcast("SERVER", result);
    }

    private void saveRoundResults() {

        if (gameId == -1) {
            System.out.println("Round results not saved: no database game ID.");
            return;
        }

        String sql = "INSERT INTO round_results "
                + "(game_id, player_id, round_number, guess, is_correct, points) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            for (String username : scores.keySet()) {

                int playerId = getPlayerId(connection, username);

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, gameId);
                    statement.setInt(2, playerId);
                    statement.setInt(3, currentRound);

                    String playerGuess = roundGuesses.get(username);

                    if (playerGuess == null) {
                        statement.setNull(4, java.sql.Types.VARCHAR);
                    } else {
                        statement.setString(4, playerGuess);
                    }

                    statement.setBoolean(
                            5,
                            roundCorrect.getOrDefault(username, false)
                    );

                    statement.setInt(
                            6,
                            roundPoints.getOrDefault(username, 0)
                    );

                    statement.executeUpdate();
                }
            }

            System.out.println("Round " + currentRound
                    + " results saved to database.");

        } catch (SQLException e) {

            System.out.println("Round results database error!");
            e.printStackTrace();
        }
    }

    private void finishDatabaseGame() {

        if (gameId == -1) {
            System.out.println("Game results not saved: no database game ID.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            // Update each player's final score
            String scoreSQL = "UPDATE game_players "
                    + "SET total_score = ? "
                    + "WHERE game_id = ? AND player_id = ?";

            for (String username : scores.keySet()) {

                int playerId = getPlayerId(connection, username);

                try (PreparedStatement statement =
                        connection.prepareStatement(scoreSQL)) {

                    statement.setInt(1, scores.get(username));
                    statement.setInt(2, gameId);
                    statement.setInt(3, playerId);

                    statement.executeUpdate();
                }
            }

            // Update game status and winner
            String winner = Leaderboard.getWinner(scores);
            Integer winnerId = null;

            // Ties should not be stored as a player.
            if (!winner.equals("Tie") && !winner.equals("No players")) {
                winnerId = getPlayerId(connection, winner);
            }

            String gameSQL = "UPDATE games "
                    + "SET status = ?, winner_id = ? WHERE game_id = ?";

            try (PreparedStatement statement =
                    connection.prepareStatement(gameSQL)) {

                statement.setString(1, "COMPLETED");

                if (winnerId == null) {
                    statement.setNull(2, java.sql.Types.INTEGER);
                } else {
                    statement.setInt(2, winnerId);
                }

                statement.setInt(3, gameId);

                statement.executeUpdate();
            }

            System.out.println("Final game results saved successfully!");

        } catch (SQLException e) {

            System.out.println("Final game database error!");
            e.printStackTrace();
        }
    }

    // EXPORT MATCH SUMMARY TO TEXT FILE
    private void exportMatchSummary() {

        File folder = new File("MatchReports");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        File file = new File(folder,
                "Game_" + gameId + "_" + timestamp + ".txt");

        String winner = Leaderboard.getWinner(scores);

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("====================================\n");
            writer.write("          GUESSARENA REPORT          \n");
            writer.write("====================================\n\n");

            writer.write("Game ID: " + gameId + "\n");
            writer.write("Game Mode: " + gameMode + "\n");
            writer.write("Date: " + LocalDateTime.now() + "\n");
            writer.write("Rounds: " + maxRounds + "\n\n");

            writer.write("FINAL SCORES\n");
            writer.write("------------------------------------\n");

            for (Map.Entry<String, Integer> entry
                    : Leaderboard.getRanking(scores)) {

                writer.write(entry.getKey() + " : "
                        + entry.getValue() + " points\n");
            }

            writer.write("\nOverall Winner: " + winner + "\n");

            writer.write("\n====================================\n");
            writer.write("          GAME COMPLETED             \n");
            writer.write("====================================\n");

            System.out.println("Match summary exported: "
                    + file.getAbsolutePath());

        } catch (IOException e) {

            System.out.println("Could not export match summary!");
            e.printStackTrace();
        }
    }

    private synchronized void cancelTimer() {

        if (timerTask != null) {
            timerTask.cancel(false);
            timerTask = null;
        }
    }

    public synchronized int getTimeRemaining() {
        return timeRemaining;
    }

    public synchronized int getCurrentRound() {
        return currentRound;
    }

    public synchronized boolean isGameStarted() {
        return gameStarted;
    }

    public synchronized String getGameMode() {
        return gameMode;
    }

    public synchronized Map<String, Integer> getScores() {
        return new HashMap<>(scores);
    }
}