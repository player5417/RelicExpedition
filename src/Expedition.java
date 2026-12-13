import java.util.Arrays;
import java.util.Random;

public class Expedition {
    private char[][] map;
    private int row;
    private int column;
    private int energy;
    private int maxEnergy;
    private int collectedRelics;
    private int requiredRelics;
    private int moves;
    private String status;

    public Expedition() {
        resetToInitialState();
    }

    private void resetToInitialState() {
        this.map = new char[0][0];
        this.row = -1;
        this.column = -1;
        this.energy = 0;
        this.maxEnergy = 0;
        this.collectedRelics = 0;
        this.requiredRelics = 0;
        this.moves = 0;
        this.status = "NOT_STARTED";
    }

    public boolean startNewGame(int rows, int cols) {
        if (rows < 5 || rows > 12 || cols < 5 || cols > 12) {
            return false;
        }

        Random random = new Random();
        char[][] newMap = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                newMap[r][c] = '.';
            }
        }

        newMap[0][0] = 'S';

        placeRandomTile(newMap, random, 'X', 1, false);
        placeRandomTile(newMap, random, 'R', 3, false);
        placeRandomTile(newMap, random, 'H', 3, false);
        placeRandomTile(newMap, random, 'C', 1, false);

        this.map = newMap;
        this.row = 0;
        this.column = 0;
        this.maxEnergy = 4 * rows * cols;
        this.energy = this.maxEnergy;
        this.collectedRelics = 0;
        this.requiredRelics = 3;
        this.moves = 0;
        this.status = "ACTIVE";

        return true;
    }

    private void placeRandomTile(char[][] grid, Random random, char symbol, int count, boolean allowStart) {
        int rows = grid.length;
        int cols = grid[0].length;
        int placed = 0;

        while (placed < count) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);

            if (!allowStart && r == 0 && c == 0) {
                continue;
            }
            if (grid[r][c] == '.') {
                grid[r][c] = symbol;
                placed++;
            }
        }
    }

    public char[][] getMap() {
        char[][] copy = new char[map.length][];
        for (int i = 0; i < map.length; i++) {
            copy[i] = Arrays.copyOf(map[i], map[i].length);
        }
        return copy;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }

    public int getScore() {
        return (100 * collectedRelics) + (5 * energy);
    }

    public String move(String direction) {
        if (!"ACTIVE".equals(status)) {
            return "NOT_ACTIVE";
        }

        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int dRow = 0;
        int dCol = 0;
        switch (direction) {
            case "U":
                dRow = -1;
                break;
            case "D":
                dRow = 1;
                break;
            case "L":
                dCol = -1;
                break;
            case "R":
                dCol = 1;
                break;
            default:
                return "INVALID_COMMAND";
        }

        int nextRow = row + dRow;
        int nextCol = column + dCol;

        if (nextRow < 0 || nextRow >= map.length || nextCol < 0 || nextCol >= map[0].length) {
            return "BLOCKED";
        }

        row = nextRow;
        column = nextCol;
        moves++;
        energy--;

        if (energy <= 0) {
            energy = 0;
            status = "DEFEAT";
            return "DEFEAT";
        }

        char tile = map[row][column];
        if (tile == 'R') {
            collectedRelics++;
            map[row][column] = '.';
        } else if (tile == 'C') {
            energy += 5;
            if (energy > maxEnergy) {
                energy = maxEnergy;
            }
            map[row][column] = '.';
        } else if (tile == 'H') {
            energy -= 2;
            if (energy <= 0) {
                energy = 0;
                status = "DEFEAT";
                return "DEFEAT";
            }
        }

        if (tile == 'X') {
            if (collectedRelics >= requiredRelics) {
                status = "VICTORY";
                return "VICTORY";
            } else {
                status = "ABANDONED";
                return "ABANDONED";
            }
        }

        return "MOVED";
    }

    public String execute(String command) {
        return "INVALID_COMMAND";
    }

    public String renderMap() {
        if ("NOT_STARTED".equals(status) || map.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length; c++) {
                if (c > 0) {
                    sb.append(' ');
                }
                if (r == row && c == column) {
                    sb.append('@');
                } else {
                    sb.append(map[r][c]);
                }
            }
            if (r < map.length - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}