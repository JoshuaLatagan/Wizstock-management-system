import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

public class Bingo extends JFrame {

    private static final int SIZE = 5;
    private static final int[] RANGES = {15, 30, 45, 60, 75};
    private List<List<BingoCard>> playerCards = new ArrayList<>(); // stores all player cards
    private List<Integer> calledNumbers = new ArrayList<>(); // stores numbers that have been called
    private Random rand = new Random();
    private JLabel calledNumberLabel; // label to display the called number
    private JPanel cardsPanel; // panel to display the Bingo cards

    private JComboBox<String> playerSelector; // dropdown to select a player
    private JComboBox<Integer> cardSelector; // dropdown to select a card
    private JButton drawButton; // button to draw a new number
    private JButton undoButton; // button to undo the last mark
    private JButton lastClickedButton = null; // stores the last clicked button
    private final Map<BingoCard, Map<Integer, JButton>> buttonMap = new HashMap<>(); // maps buttons to numbers on a card
    private final Map<BingoCard, Boolean> winStatus = new HashMap<>(); // maps card to win status

    public Bingo() {
        // Sets up the main frame, title and basic layout
        setTitle("Bingo Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Main panel using GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        // Setup panel for players creation
        JPanel setupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        setupPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        JLabel numPlayersLabel = new JLabel("Number of Players:");
        JTextField numPlayersField = new JTextField(3);
        JButton createPlayersButton = new JButton("Create Players");
        createPlayersButton.addActionListener(e -> createPlayers(Integer.parseInt(numPlayersField.getText())));
        createPlayersButton.setFocusPainted(false);
        setupPanel.add(numPlayersLabel);
        setupPanel.add(numPlayersField);
        setupPanel.add(createPlayersButton);

        mainPanel.add(setupPanel, gbc);

        gbc.gridy++;
        // Panel for selecting player and card
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        JLabel playerSelectLabel = new JLabel("Select Player:");
        playerSelector = new JComboBox<>();
        playerSelector.setFocusable(false);

        JLabel cardSelectLabel = new JLabel("Select Card:");
        cardSelector = new JComboBox<>();
        cardSelector.setFocusable(false);

        selectionPanel.add(playerSelectLabel);
        selectionPanel.add(playerSelector);
        selectionPanel.add(cardSelectLabel);
        selectionPanel.add(cardSelector);
        playerSelector.addActionListener(e -> updateCardSelector());
        cardSelector.addActionListener(e -> updateCardDisplay());
        mainPanel.add(selectionPanel, gbc);

        gbc.gridy++;
        // Game panel, contains called number label and cards display
        JPanel gamePanel = new JPanel(new BorderLayout());
        gamePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        calledNumberLabel = new JLabel("No Number Called Yet");
        calledNumberLabel.setHorizontalAlignment(JLabel.CENTER);
        calledNumberLabel.setFont(new Font(calledNumberLabel.getFont().getName(), Font.BOLD, 16));
        gamePanel.add(calledNumberLabel, BorderLayout.NORTH);

        cardsPanel = new JPanel(new GridLayout(1, 1));
        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        gamePanel.add(scrollPane, BorderLayout.CENTER);

        // Panel with buttons for drawing number and undo
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        drawButton = new JButton("Draw Number");
        drawButton.addActionListener(e -> drawNumber());
        drawButton.setFocusPainted(false);
        buttonPanel.add(drawButton);
        undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> undoLastMark());
        undoButton.setEnabled(false);
        undoButton.setFocusPainted(false);
        buttonPanel.add(undoButton);
        gamePanel.add(buttonPanel, BorderLayout.SOUTH);

        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(gamePanel, gbc);
        add(mainPanel);
        drawButton.setEnabled(false);
        setVisible(true);
    }
    // Undo Mark
    private void undoLastMark() {
        if (lastClickedButton != null) {
            String lastClickedText = lastClickedButton.getText();
            if (!lastClickedText.equals("FREE")) {
                String selectedPlayer = playerSelector.getSelectedItem().toString();
                int playerIndex = playerSelector.getSelectedIndex();
                int cardIndex = cardSelector.getSelectedIndex();
                BingoCard currentCard = playerCards.get(playerIndex).get(cardIndex);
                for (int row = 0; row < SIZE; row++) {
                    for (int col = 0; col < SIZE; col++) {
                        if (currentCard.numbers[row][col] == Integer.parseInt(lastClickedText)) {
                            currentCard.marked[row][col] = false;
                            lastClickedButton.setBackground(Color.WHITE);
                            lastClickedButton.setEnabled(true);
                            lastClickedButton = null;
                            undoButton.setEnabled(false);
                            return;
                        }
                    }
                }
            }
        }
    }

    // Creates players and their cards.
    private void createPlayers(int numPlayers) {
        playerCards.clear();
        buttonMap.clear();
        winStatus.clear();
        playerSelector.removeAllItems();
        for (int i = 0; i < numPlayers; i++) {
            String playerName = JOptionPane.showInputDialog(this, "Enter name for Player " + (i + 1) + ":");
            if (playerName == null || playerName.trim().isEmpty()) {
                playerName = "Player " + (i + 1);
            }

            Set<BingoCard.Pattern> selectedPatterns = selectPatterns();
            int numCards = selectNumberOfCards();

            List<BingoCard> cardsForPlayer = new ArrayList<>();
            for (int j = 1; j <= numCards; j++) {
                BingoCard card = new BingoCard(playerName, j, selectedPatterns);
                cardsForPlayer.add(card);
                buttonMap.put(card, new HashMap<>());
                winStatus.put(card, false);
            }
            playerCards.add(cardsForPlayer);
            playerSelector.addItem(playerName);
            playerSelector.setSelectedIndex(0);

            calledNumbers = generateCalledNumbers(5);
            cardsPanel.removeAll();
            updateCardSelector();
            drawButton.setEnabled(true);
        }
        JOptionPane.showMessageDialog(this, "Players and cards created.");
        updateCardDisplay();
        validate();
        repaint();

    }

    // Display Update
    private void updateCardSelector() {
        cardSelector.removeAllItems();
        if (playerSelector.getSelectedItem() != null) {
            String selectedPlayer = playerSelector.getSelectedItem().toString();
            int index = playerSelector.getSelectedIndex();
            List<BingoCard> cards = playerCards.get(index);
            for (int i = 1; i <= cards.size(); i++) {
                cardSelector.addItem(i);
            }
        }
        cardSelector.setSelectedIndex(0);
    }

    private void updateCardDisplay() {
        cardsPanel.removeAll();
        if (playerSelector.getSelectedItem() != null && cardSelector.getSelectedItem() != null) {
            String selectedPlayer = playerSelector.getSelectedItem().toString();
            int playerIndex = playerSelector.getSelectedIndex();
            int cardIndex = cardSelector.getSelectedIndex();

            BingoCard currentCard = playerCards.get(playerIndex).get(cardIndex);

            JPanel bingoCardPanel = createBingoCardPanel(currentCard);
            cardsPanel.add(bingoCardPanel);
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    // Visual Bingo Panel
    private JPanel createBingoCardPanel(BingoCard card) {
        JPanel cardPanel = new JPanel(new GridLayout(SIZE + 1, SIZE));
        cardPanel.setBorder(BorderFactory.createTitledBorder(card.playerName + "'s Card " + card.cardName.split(" ")[2]));
        String[] header = {"B", "I", "N", "G", "O"};
        Color[] headerColors = {Color.RED, Color.BLUE, Color.YELLOW, Color.MAGENTA, Color.PINK};
        for (int i = 0; i < header.length; i++) {
            JLabel label = new JLabel(header[i]);
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setForeground(headerColors[i]);
            cardPanel.add(label);
        }
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                JButton button;
                int number = card.numbers[row][col];
                if (number == 0) {
                    button = new JButton("FREE");
                    button.setEnabled(false);
                    button.setBackground(Color.LIGHT_GRAY);
                } else {
                    if (buttonMap.get(card).containsKey(number)) {
                        button = buttonMap.get(card).get(number);
                    } else {
                        button = new JButton(String.valueOf(number));
                        button.setBackground(Color.WHITE);
                        button.setFocusPainted(false);
                        button.setFocusable(false);
                        buttonMap.get(card).put(number, button);
                    }
                    if (card.marked[row][col]) {
                        button.setBackground(Color.GREEN);
                        button.setEnabled(false);
                    }
                    int finalRow = row;
                    int finalCol = col;
                    button.addActionListener(e -> {
                        if (card.mark(Integer.parseInt(button.getText()))) {
                            button.setBackground(Color.GREEN);
                            button.setEnabled(false);
                            lastClickedButton = button;
                            undoButton.setEnabled(true);
                            if (checkWin(card) && !winStatus.get(card)) {
                                winStatus.put(card, true);
                                JOptionPane.showMessageDialog(this, "Congratulations! " + card.playerName
                                        + " has won with Card " + card.cardName.split(" ")[2] + "!");
                            }
                        }
                    });
                }
                cardPanel.add(button);
            }
        }
        return cardPanel;
    }

    // Drawing a new random number
    private void drawNumber() {
        if (!calledNumbers.isEmpty()) {
            int calledNumberIndex = rand.nextInt(calledNumbers.size());
            int calledNumber = calledNumbers.get(calledNumberIndex);
            calledNumberLabel.setText("Called Number: " + formatCalledNumber(calledNumber));
            calledNumbers.remove(calledNumberIndex);
            updateCardDisplay();
            if ((calledNumbers.size() % 5 == 0 || calledNumbers.size() < 5)
                    && !calledNumbers.isEmpty()) {
                List<Integer> newCalledNumbers = generateCalledNumbers(5);
                calledNumbers.addAll(newCalledNumbers);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No more numbers to draw!");
            drawButton.setEnabled(false);
        }
    }

    // Lets player to select winning patterns
    private Set<BingoCard.Pattern> selectPatterns() {
        Set<BingoCard.Pattern> selectedPatterns = new HashSet<>();
        JPanel panel = new JPanel(new GridLayout(0, 1));
        JCheckBox rows = new JCheckBox("Rows");
        JCheckBox columns = new JCheckBox("Columns");
        JCheckBox diagonals = new JCheckBox("Diagonals");
        JCheckBox fourCorners = new JCheckBox("Four Corners");
        JCheckBox fullCard = new JCheckBox("Full Card");
        JCheckBox tShape = new JCheckBox("T-Shape");
        panel.add(rows);
        panel.add(columns);
        panel.add(diagonals);
        panel.add(fourCorners);
        panel.add(fullCard);
        panel.add(tShape);
        int result = JOptionPane.showConfirmDialog(this, panel, "Select Winning Patterns", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (rows.isSelected()) selectedPatterns.add(BingoCard.Pattern.ROWS);
            if (columns.isSelected()) selectedPatterns.add(BingoCard.Pattern.COLUMNS);
            if (diagonals.isSelected()) selectedPatterns.add(BingoCard.Pattern.DIAGONALS);
            if (fourCorners.isSelected()) selectedPatterns.add(BingoCard.Pattern.FOUR_CORNERS);
            if (fullCard.isSelected()) selectedPatterns.add(BingoCard.Pattern.FULL_CARD);
            if (tShape.isSelected()) selectedPatterns.add(BingoCard.Pattern.T_SHAPE);

        }
        if (selectedPatterns.isEmpty()) {
            selectedPatterns.add(BingoCard.Pattern.ROWS);
        }
        return selectedPatterns;
    }

    //  Lets player to select number of cards
    private int selectNumberOfCards() {
        int numCards = 0;
        while (numCards < 1 || numCards > 10) {
            String input = JOptionPane.showInputDialog(this, "How many cards would you like to draw (1-10)?");
            try {
                if (input == null) return 1;
                numCards = Integer.parseInt(input);
                if (numCards < 1 || numCards > 10) {
                    JOptionPane.showMessageDialog(this, "Invalid number of cards. Please enter a number between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter a number.");
            }
        }
        return numCards;
    }

    // Generates a list of random numbers to be called
    private List<Integer> generateCalledNumbers(int count) {
        List<Integer> calledNumbers = new ArrayList<>();
        while (calledNumbers.size() < count) {
            int columnIndex = rand.nextInt(5);
            int minValue = columnIndex == 0 ? 1 : RANGES[columnIndex - 1] + 1;
            int maxValue = columnIndex == 4 ? 75 : RANGES[columnIndex];
            int number;
            do {
                number = rand.nextInt(maxValue - minValue + 1) + minValue;
            } while (calledNumbers.contains(number));
            calledNumbers.add(number);
        }
        return calledNumbers;
    }

    // Formats the called number for the display label
    private String formatCalledNumber(int number) {
        char columnChar;
        if (number >= 1 && number <= 15) columnChar = 'B';
        else if (number >= 16 && number <= 30) columnChar = 'I';
        else if (number >= 31 && number <= 45) columnChar = 'N';
        else if (number >= 46 && number <= 60) columnChar = 'G';
        else columnChar = 'O';
        return columnChar + String.valueOf(number);
    }

    // Checks if the current card has a win
    private boolean checkWin(BingoCard card) {
        BingoPatterns patternsChecker = new BingoPatterns(card.marked, card.getWinningPatterns());
        return patternsChecker.checkWin();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Bingo::new);
    }
}