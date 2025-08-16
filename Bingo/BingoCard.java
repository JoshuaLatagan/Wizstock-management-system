import java.util.Set;

class BingoCard {
    private static final int SIZE = 5;
    private static final int[] RANGES = {15, 30, 45, 60, 75};
    public final int[][] numbers; // stores the numbers of the bingo card
    public final boolean[][] marked; // stores the marked status of the numbers
    public final String playerName;
    public final String cardName;
    private final Set<Pattern> winningPatterns;

    // Enum to represent possible winning patterns
    public enum Pattern {
        ROWS, COLUMNS, DIAGONALS, FOUR_CORNERS, FULL_CARD, T_SHAPE
    }
    // Constructor to initialize a new BingoCard
    public BingoCard(String playerName, int cardNumber, Set<Pattern> winningPatterns) {
        this.playerName = playerName;
        this.cardName = playerName + "'s Card " + cardNumber;
        this.numbers = new int[SIZE][SIZE];
        this.marked = new boolean[SIZE][SIZE];
        this.winningPatterns = winningPatterns;
        generateCard();
    }
    // Getters
    public Set<Pattern> getWinningPatterns() {
        return winningPatterns;
    }
    // Generates the numbers for the card randomly based on column ranges
    private void generateCard() {
        for (int col = 0; col < SIZE; col++) {
            int min = (col == 0) ? 1 : RANGES[col - 1] + 1;
            int max = (col == SIZE - 1) ? 75 : RANGES[col];
            boolean[] used = new boolean[max + 1];
            for (int row = 0; row < SIZE; row++) {
                int number;
                do {
                    number = (int) (Math.random() * (max - min + 1)) + min;
                } while (used[number]);
                used[number] = true;
                numbers[row][col] = number;
            }
        }
        numbers[2][2] = 0;
        marked[2][2] = true;
    }
    // Marks the number on the card and returns true if marked, false otherwise
    public boolean mark(int number) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (numbers[row][col] == number) {
                    marked[row][col] = true;
                    return true;
                }
            }
        }
        return false;
    }
}