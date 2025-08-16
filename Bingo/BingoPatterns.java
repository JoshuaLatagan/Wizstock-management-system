import java.util.Set;

class BingoPatterns {
    private final boolean[][] marked; // stores the marked status of the card
    private static final int SIZE = 5;
    private Set<BingoCard.Pattern> patternsToCheck; // stores the patterns to check for a win
    // Constructor to initialize the checker with the marked status and winning patterns
    public BingoPatterns(boolean[][] marked, Set<BingoCard.Pattern> patternsToCheck) {
        this.marked = marked;
        this.patternsToCheck = patternsToCheck;
    }
    // Checks if a card has a win based on patterns
    public boolean checkWin() {
        if (patternsToCheck.contains(BingoCard.Pattern.ROWS) && checkRows()) return true;
        if (patternsToCheck.contains(BingoCard.Pattern.COLUMNS) && checkColumns()) return true;
        if (patternsToCheck.contains(BingoCard.Pattern.DIAGONALS) && checkDiagonals()) return true;
        if (patternsToCheck.contains(BingoCard.Pattern.FOUR_CORNERS) && checkFourCorners()) return true;
        if (patternsToCheck.contains(BingoCard.Pattern.FULL_CARD) && checkFullCard()) return true;
        if (patternsToCheck.contains(BingoCard.Pattern.T_SHAPE) && checkTShape()) return true;
        return false;
    }
    // Checks for winning rows
    private boolean checkRows() {
        for (int row = 0; row < SIZE; row++) {
            boolean rowWin = true;
            for (int col = 0; col < SIZE; col++) {
                if (!marked[row][col]) {
                    rowWin = false;
                    break;
                }
            }
            if (rowWin) return true;
        }
        return false;
    }
    // Checks for winning columns
    private boolean checkColumns() {
        for (int col = 0; col < SIZE; col++) {
            boolean colWin = true;
            for (int row = 0; row < SIZE; row++) {
                if (!marked[row][col]) {
                    colWin = false;
                    break;
                }
            }
            if (colWin) return true;
        }
        return false;
    }
    // Checks for winning diagonals
    private boolean checkDiagonals() {
        boolean diag1Win = true;
        boolean diag2Win = true;
        for (int i = 0; i < SIZE; i++) {
            if (!marked[i][i]) diag1Win = false;
            if (!marked[i][SIZE - 1 - i]) diag2Win = false;
        }
        return diag1Win || diag2Win;
    }
    // Checks for winning four corners
    private boolean checkFourCorners() {
        return marked[0][0] && marked[0][SIZE - 1] && marked[SIZE - 1][0] && marked[SIZE - 1][SIZE - 1];
    }
    // Checks for a full card win
    private boolean checkFullCard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (!marked[row][col]) return false;
            }
        }
        return true;
    }
    // Checks for winning T shape
    private boolean checkTShape() {
        boolean middleRowWin = true;
        for (int col = 0; col < SIZE; col++) {
            if (!marked[2][col]) {
                middleRowWin = false;
                break;
            }
        }
        boolean middleColWin = true;
        for (int row = 0; row < SIZE; row++) {
            if (!marked[row][2]) {
                middleColWin = false;
                break;
            }
        }
        return middleRowWin || middleColWin;
    }
}