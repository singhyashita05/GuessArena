/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package manager;

import java.util.Random;

public class WordGameLogic {

    private String secretWord;
    private String category;
    private int currentRound;
    private int maxRounds;
    private int roundScore;
    private int wrongGuesses;

    private Random random;

    private String[] words = {
        "JAVA", "APPLE", "TIGER", "HOUSE",
        "CLOUD", "PLANTS", "OCEAN", "GARDEN"
    };

    private String[] categories = {
        "Technology", "Fruit", "Animal", "Place",
        "Nature", "Nature", "Nature", "Place"
    };

    public WordGameLogic() {
        random = new Random();
        currentRound = 1;
        maxRounds = 3;
        roundScore = 100;
        wrongGuesses = 0;
        generateWord();
    }

    public void generateWord() {

        int index = random.nextInt(words.length);

        secretWord = words[index];
        category = categories[index];

        wrongGuesses = 0;
    }

    public boolean checkWord(String guess) {

        if (secretWord.equalsIgnoreCase(guess.trim())) {
            return true;
        }

        wrongGuesses++;
        roundScore -= 10;

        return false;
    }

    public String getHint() {

        String hint = "Category: " + category
                + "\nWord length: " + secretWord.length()
                + " letters";

        if (wrongGuesses >= 1) {
            hint += "\nFirst letter: " + secretWord.charAt(0);
        }

        if (wrongGuesses >= 2) {

            hint += "\nWord clue: " + secretWord.charAt(0);

            for (int i = 1; i < secretWord.length(); i++) {

                if (i < wrongGuesses) {
                    hint += secretWord.charAt(i);
                } else {
                    hint += "_";
                }
            }
        }

        return hint;
    }

    public String getSecretWord() {
        return secretWord;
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
        wrongGuesses = 0;

        generateWord();
    }

    public boolean isGameOver() {
        return currentRound > maxRounds;
    }
}
