import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Expedition expedition = new Expedition();
        boolean running = true;

        System.out.println("=== RELIC EXPEDITION ===");
        System.out.println("Objective: Collect all relics (R) and reach the exit (X) before your energy runs out.");
        System.out.println("Symbols: S=Start, X=Exit, R=Relic (+100 score), H=Hazard (-2 extra energy), C=Supply Cache (+5 energy once), .=Empty, @=You");

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    int rows = readDimension(scanner, "Enter number of rows (5-12): ");
                    int cols = readDimension(scanner, "Enter number of columns (5-12): ");

                    if (!expedition.startNewGame(rows, cols)) {
                        System.out.println("Could not start game. Rows and columns must be between 5 and 12.");
                        break;
                    }

                    playExpedition(scanner, expedition);
                    break;
                case "2":
                    System.out.println("Exiting Relic Expedition. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid input. Please enter 1 or 2.");
                    break;
            }
        }

        scanner.close();
    }

    private static int readDimension(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
    // Console flow delegates game state and rules to Expedition
    private static void playExpedition(Scanner scanner, Expedition expedition) {
        System.out.println("\nExpedition started! Moves: U (Up), D (Down), L (Left), R (Right), Q (Quit to menu).");

        while ("ACTIVE".equals(expedition.getStatus())) {
            printStatusAndMap(expedition);
            System.out.print("Command (U/D/L/R/Q): ");
            String cmd = scanner.nextLine().trim();

            if ("Q".equalsIgnoreCase(cmd)) {
                System.out.println("Returning to main menu...");
                return;
            }

            String result = expedition.move(cmd);
            switch (result) {
                case "MOVED":
                    System.out.println("Moved successfully.");
                    break;
                case "BLOCKED":
                    System.out.println("Blocked: cannot move outside the map boundaries.");
                    break;
                case "INVALID_COMMAND":
                    System.out.println("Invalid command. Use U, D, L, R (exact uppercase) or Q.");
                    break;
                case "VICTORY":
                case "DEFEAT":
                case "ABANDONED":
                    printStatusAndMap(expedition);
                    System.out.println("Game Over! Outcome: " + result + " | Final Score: " + expedition.getScore());
                    return;
                default:
                    System.out.println("Status: " + result);
                    break;
            }
        }
    }

    private static void printStatusAndMap(Expedition expedition) {
        System.out.println("\nStatus: " + expedition.getStatus()
                + " | Pos: (" + expedition.getRow() + ", " + expedition.getColumn() + ")"
                + " | Energy: " + expedition.getEnergy() + "/" + expedition.getMaxEnergy()
                + " | Relics: " + expedition.getCollectedRelics() + "/" + expedition.getRequiredRelics()
                + " | Moves: " + expedition.getMoves()
                + " | Score: " + expedition.getScore());
        System.out.println(expedition.renderMap());
    }
}
