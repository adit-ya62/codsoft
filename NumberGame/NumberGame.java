import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class NumberGame {

    // Default configuration
    private static final int DEFAULT_MIN = 1;
    private static final int DEFAULT_MAX = 100;
    private static final int DEFAULT_MAX_ATTEMPTS = 7;

    private final Scanner scanner = new Scanner(System.in);

    // Scoreboard
    private int totalRounds = 0;
    private int roundsWon = 0;
    private int totalPoints = 0;
    private int totalValidGuesses = 0;

    public static void main(String[] args) {
        new NumberGame().start();
    }

    private void start() {
        printHeader();

        // Configuration (with defaults and validation)
        int min = promptOptionalInt("Enter minimum number [default " + DEFAULT_MIN + "]: ",
                Integer.MIN_VALUE + 1, Integer.MAX_VALUE - 1, DEFAULT_MIN);
        int max = promptOptionalInt("Enter maximum number [default " + DEFAULT_MAX + "]: ",
                min + 1, Integer.MAX_VALUE - 1, DEFAULT_MAX);
        int maxAttempts = promptOptionalInt("Enter max attempts per round [default " + DEFAULT_MAX_ATTEMPTS + "]: ",
                1, 1000, DEFAULT_MAX_ATTEMPTS);

        System.out.println();
        System.out.println("Great! Range set to [" + min + ", " + max + "], " + maxAttempts + " attempts per round.");
        System.out.println("Let's play!\n");

        boolean keepPlaying = true;
        while (keepPlaying) {
            totalRounds++;
            System.out.println("===== Round " + totalRounds + " =====");
            RoundResult result = playRound(min, max, maxAttempts);

            // Update global scoreboard
            totalPoints += result.points;
            totalValidGuesses += result.attemptsUsed;
            if (result.won) {
                roundsWon++;
            }

            // Round summary
            System.out.println();
            System.out.println("--- Round " + totalRounds + " summary ---");
            if (result.won) {
                System.out.println("You won in " + result.attemptsUsed + " valid guess(es). Points this round: " + result.points);
            } else {
                System.out.println("You lost this round. The number was: " + result.target);
                System.out.println("Points this round: 0");
            }
            System.out.println("Score so far: " + totalPoints + " point(s) | Rounds won: " + roundsWon + "/" + totalRounds);
            System.out.println();

            keepPlaying = promptYesNo("Play again? (y/n): ");
            System.out.println();
        }

        // Final summary
        System.out.println("===== Final summary =====");
        System.out.println("Rounds played: " + totalRounds);
        System.out.println("Rounds won: " + roundsWon);
        System.out.println("Total points: " + totalPoints);
        if (roundsWon > 0) {
            double avgGuessesWhenWon = (double) totalValidGuesses / roundsWon;
            System.out.printf("Avg valid guesses on wins: %.2f%n", avgGuessesWhenWon);
        }
        System.out.println("Thanks for playing!");
        scanner.close();
    }

    private RoundResult playRound(int min, int max, int maxAttempts) {
        int target = ThreadLocalRandom.current().nextInt(min, max + 1);
        int attemptsUsed = 0;
        boolean won = false;

        System.out.println("I have picked a number between " + min + " and " + max + ".");
        System.out.println("You have " + maxAttempts + " attempt(s). Good luck!\n");

        while (attemptsUsed < maxAttempts) {
            int remaining = maxAttempts - attemptsUsed;
            int guess = promptInt(
                    "Attempt " + (attemptsUsed + 1) + " of " + maxAttempts + ". Enter your guess [" + min + "-" + max + "]: ",
                    min, max
            );

            attemptsUsed++;

            if (guess == target) {
                won = true;
                int points = (maxAttempts - attemptsUsed) + 1; // more points for fewer guesses
                System.out.println("Correct! " + guess + " is the number.");
                return new RoundResult(won, attemptsUsed, points, target);
            } else if (guess < target) {
                System.out.println("Too low. " + (remaining - 1) + " attempt(s) left.\n");
            } else {
                System.out.println("Too high. " + (remaining - 1) + " attempt(s) left.\n");
            }
        }

        // Out of attempts
        return new RoundResult(false, attemptsUsed, 0, target);
    }

    // ----- Input helpers -----

    private int promptInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ". This did not count as an attempt.");
                    continue;
                }
                return value;
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid input. Enter a whole number. This did not count as an attempt.");
            }
        }
    }

    private int promptOptionalInt(String prompt, int min, int max, int defaultValue) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return clamp(defaultValue, min, max);
            }
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid input. Press Enter for default (" + defaultValue + ") or enter a whole number.");
            }
        }
    }

    private boolean promptYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no")) return false;
            System.out.println("Please answer with y/yes or n/no.");
        }
    }

    private int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    // ----- Data holder for a round -----

    private static class RoundResult {
        final boolean won;
        final int attemptsUsed;
        final int points;
        final int target;

        RoundResult(boolean won, int attemptsUsed, int points, int target) {
            this.won = won;
            this.attemptsUsed = attemptsUsed;
            this.points = points;
            this.target = target;
        }
    }

    // ----- UI -----

    private void printHeader() {
        System.out.println("==================================");
        System.out.println("      Number Guessing Game");
        System.out.println("==================================");
        System.out.println("Rules:");
        System.out.println(" - Guess the secret number within the chosen range.");
        System.out.println(" - You have a limited number of attempts.");
        System.out.println(" - Points per win = remaining attempts + 1.");
        System.out.println(" - Invalid or out-of-range inputs do not consume attempts.");
        System.out.println();
    }
}