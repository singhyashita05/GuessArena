/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package manager;

import java.util.Random;

public class GameLogic {

    private int secretNumber;
    private int currentRound;
    private int maxRounds;
    private int roundScore;

    private int lowerBound;
    private int upperBound;

    private Random random;

    public GameLogic() {
        random = new Random();
        maxRounds = 3;
        currentRound = 1;
        roundScore = 100;

        lowerBound = 1;
        upperBound = 100;

        generateNumber();
    }

    public void generateNumber() {
        secretNumber = random.nextInt(100) + 1;
        lowerBound = 1;
        upperBound = 100;
    }

    public int checkNumber(int guess) {

        roundScore -= 10;

        if (guess < secretNumber) {
            lowerBound = Math.max(lowerBound, guess + 1);
            return -1;
        }
        else if (guess > secretNumber) {
            upperBound = Math.min(upperBound, guess - 1);
            return 1;
        }
        else {
            return 0;
        }
    }

    public String getInitialHint() {
        if (secretNumber % 2 == 0) {
            return "Hint: The secret number is EVEN.";
        } else {
            return "Hint: The secret number is ODD.";
        }
    }

    public String getRangeHint() {
        return "Possible range: " + lowerBound + " - " + upperBound;
    }

    public int getRoundScore() {
        return Math.max(roundScore, 0);
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public void nextRound() {
        currentRound++;
        roundScore = 100;
        generateNumber();
    }

    public boolean isGameOver() {
        return currentRound > maxRounds;
    }
}