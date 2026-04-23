import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.Stack;

public class Sudoku extends JFrame {
    // Pastel Color Palette
    private static final Color PASTEL_BACKGROUND = new Color(253, 245, 230); // Soft cream
    private static final Color PASTEL_GRID_BORDER = new Color(176, 196, 222); // Pastel blue-gray
    private static final Color PASTEL_CELL_BORDER = new Color(221, 160, 221); // Pastel plum
    private static final Color PASTEL_FIXED_CELL = new Color(230, 230, 250); // Lavender
    private static final Color PASTEL_BUTTON_NORMAL = new Color(176, 224, 230); // Powder blue
    private static final Color PASTEL_BUTTON_SELECTED = new Color(152, 251, 152); // Pale green
    private static final Color PASTEL_TEXT = new Color(72, 61, 139); // Dark slate blue

    private JPanel mainBoardPanel, numberSelectorPanel, controlPanel;
    private JTextField[][] cells;
    private JLabel attemptLabel; // Label to show incorrect attempts
    private int gridSize = 9;
    private int subGridSize = 3;
    private int selectedNumber = 0;
    private int incorrectAttempts = 0; // Variable to count incorrect attempts
    private Stack<Move> moveHistory = new Stack<>(); // Stack to track moves

    public Sudoku() {
        setTitle("Pastel Sudoku");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // Main Sudoku Board
        mainBoardPanel = new JPanel();
        mainBoardPanel.setBackground(PASTEL_BACKGROUND);
        rebuildBoard();
        add(mainBoardPanel, BorderLayout.CENTER);

        // Number Selector Panel
        numberSelectorPanel = new JPanel();
        numberSelectorPanel.setLayout(new GridLayout(1, 9, 10, 10));
        numberSelectorPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        numberSelectorPanel.setBackground(PASTEL_BACKGROUND);

        for (int i = 1; i <= 9; i++) {
            JButton numberButton = createNumberButton(i);
            numberSelectorPanel.add(numberButton);
        }
        add(numberSelectorPanel, BorderLayout.SOUTH);

        // Control Panel with Undo and Restart Buttons
        controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBackground(PASTEL_BACKGROUND);

        JButton undoButton = new JButton("Undo");
        undoButton.setBackground(PASTEL_BUTTON_NORMAL);
        undoButton.setForeground(PASTEL_TEXT);
        undoButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        undoButton.addActionListener(e -> undoMove());

        JButton restartButton = new JButton("Restart");
        restartButton.setBackground(PASTEL_BUTTON_NORMAL);
        restartButton.setForeground(PASTEL_TEXT);
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        restartButton.addActionListener(e -> restartGame());

        // Create attemptLabel to display incorrect attempts
        attemptLabel = new JLabel("Incorrect Attempts: 0/5");
        attemptLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        attemptLabel.setForeground(PASTEL_TEXT);

        controlPanel.add(undoButton);
        controlPanel.add(restartButton);
        controlPanel.add(attemptLabel); // Add attempt label to the control panel
        add(controlPanel, BorderLayout.NORTH);

        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createNumberButton(int number) {
        JButton button = new JButton(String.valueOf(number));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setBackground(PASTEL_BUTTON_NORMAL);
        button.setForeground(PASTEL_TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(PASTEL_GRID_BORDER, 2));

        button.addActionListener(e -> {
            selectedNumber = number;

            button.setBackground(PASTEL_BUTTON_SELECTED);

            for (Component comp : numberSelectorPanel.getComponents()) {
                if (comp instanceof JButton && comp != button) {
                    comp.setBackground(PASTEL_BUTTON_NORMAL);
                }
            }
        });

        return button;
    }

    private void rebuildBoard() {
        if (mainBoardPanel != null) {
            mainBoardPanel.removeAll();
        }
        mainBoardPanel.setLayout(new GridLayout(subGridSize, subGridSize, 3, 3));
        mainBoardPanel.setBorder(BorderFactory.createLineBorder(PASTEL_GRID_BORDER, 2));

        cells = new JTextField[gridSize][gridSize];

        for (int subRow = 0; subRow < subGridSize; subRow++) {
            for (int subCol = 0; subGridSize > subCol; subCol++) {
                JPanel subGridPanel = new JPanel(new GridLayout(3, 3));
                subGridPanel.setBorder(BorderFactory.createLineBorder(PASTEL_GRID_BORDER, 1));
                subGridPanel.setBackground(PASTEL_BACKGROUND);

                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        int cellRow = subRow * 3 + row;
                        int cellCol = subCol * 3 + col;

                        JTextField cell = new JTextField();
                        cell.setHorizontalAlignment(JTextField.CENTER);
                        cell.setFont(new Font("SansSerif", Font.BOLD, 18));
                        cell.setEditable(false);
                        cell.setBackground(PASTEL_BACKGROUND);
                        cell.setForeground(PASTEL_TEXT);
                        cell.setBorder(BorderFactory.createLineBorder(PASTEL_CELL_BORDER));
                        cells[cellRow][cellCol] = cell;

                        cell.addMouseListener(new java.awt.event.MouseAdapter() {
                            @Override
                            public void mouseClicked(java.awt.event.MouseEvent e) {
                                if (selectedNumber > 0 && isValidMove(cellRow, cellCol, selectedNumber)) {
                                    String previousValue = cell.getText();
                                    cell.setText(String.valueOf(selectedNumber));
                                    cell.setForeground(PASTEL_TEXT);
                                    moveHistory.push(new Move(cellRow, cellCol, previousValue)); // Track the move

                                    // เช็คว่าเกมชนะหรือไม่
                                    if (checkVictory()) {
                                        JOptionPane.showMessageDialog(Sudoku.this, "คุณชนะ!", "Game Over",
                                                JOptionPane.INFORMATION_MESSAGE);
                                    }
                                } else {
                                    incorrectAttempts++; // Increment the incorrect attempt counter
                                    attemptLabel.setText("Incorrect Attempts: " + incorrectAttempts + "/5"); // Update
                                                                                                             // the
                                                                                                             // label
                                    if (incorrectAttempts >= 5) {
                                        showGameOver();
                                    }
                                }
                            }
                        });

                        subGridPanel.add(cell);
                    }
                }
                mainBoardPanel.add(subGridPanel);
            }
        }

        mainBoardPanel.revalidate();
        mainBoardPanel.repaint();

        fillRandomNumbers();
    }

    private void fillRandomNumbers() {
        // กำหนดชุดตัวเลขสำหรับตาราง Sudoku หลายชุด
        int[][][] predefinedBoards = {
                {
                        { 0, 5, 0, 1, 0, 3, 0, 0, 8 },
                        { 0, 2, 0, 4, 0, 0, 0, 0, 9 },
                        { 0, 0, 4, 0, 7, 0, 0, 0, 3 },
                        { 0, 0, 1, 2, 6, 0, 0, 7, 0 },
                        { 4, 0, 0, 0, 0, 0, 0, 0, 1 },
                        { 0, 7, 0, 0, 5, 1, 6, 0, 0 },
                        { 3, 0, 0, 0, 2, 0, 4, 0, 0 },
                        { 7, 0, 0, 0, 0, 9, 0, 1, 0 },
                        { 5, 0, 0, 6, 1, 8, 0, 9, 7 }
                },
                {
                        { 8, 0, 0, 0, 0, 0, 0, 0, 2 },
                        { 0, 0, 3, 6, 0, 0, 0, 0, 0 },
                        { 0, 7, 0, 0, 9, 0, 0, 0, 0 },
                        { 0, 5, 0, 0, 0, 7, 0, 0, 0 },
                        { 0, 0, 0, 3, 0, 8, 0, 0, 0 },
                        { 0, 0, 0, 2, 0, 0, 0, 4, 0 },
                        { 0, 0, 0, 0, 4, 0, 0, 5, 0 },
                        { 0, 0, 0, 0, 0, 9, 7, 0, 0 },
                        { 5, 0, 0, 0, 0, 0, 0, 0, 3 }
                },
                {
                        { 1, 0, 0, 0, 0, 0, 2, 0, 0 },
                        { 0, 0, 0, 0, 0, 3, 0, 8, 0 },
                        { 0, 0, 0, 5, 0, 0, 0, 0, 0 },
                        { 0, 2, 0, 0, 0, 0, 0, 0, 0 },
                        { 0, 0, 8, 0, 0, 0, 7, 0, 0 },
                        { 0, 0, 0, 0, 0, 0, 0, 5, 0 },
                        { 0, 0, 0, 0, 0, 7, 0, 0, 0 },
                        { 0, 3, 0, 8, 0, 0, 0, 0, 0 },
                        { 0, 0, 7, 0, 0, 0, 0, 0, 4 }
                }
        };

        // สุ่มเลือกตาราง
        Random random = new Random();
        int[][] selectedBoard = predefinedBoards[random.nextInt(predefinedBoards.length)];

        // เติมตัวเลขที่เลือกลงในเซลล์
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                int number = selectedBoard[row][col];
                if (number != 0) {
                    cells[row][col].setText(String.valueOf(number));
                    cells[row][col].setForeground(PASTEL_TEXT);
                    cells[row][col].setEditable(false);
                    cells[row][col].setBackground(PASTEL_FIXED_CELL);
                } else {
                    cells[row][col].setText("");
                    cells[row][col].setEditable(true);
                    cells[row][col].setBackground(PASTEL_BACKGROUND);
                }
            }
        }
    }

    private boolean isValidMove(int row, int col, int number) {
        // ตรวจสอบแถว
        for (int c = 0; c < gridSize; c++) {
            if (cells[row][c] != null && cells[row][c].getText().equals(String.valueOf(number))) {
                return false; // ถ้ามีเลขซ้ำในแถว
            }
        }

        // ตรวจสอบคอลัมน์
        for (int r = 0; r < gridSize; r++) {
            if (cells[r][col] != null && cells[r][col].getText().equals(String.valueOf(number))) {
                return false; // ถ้ามีเลขซ้ำในคอลัมน์
            }
        }

        // ตรวจสอบในกลุ่มย่อย 3x3
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (r < gridSize && c < gridSize && cells[r][c] != null
                        && cells[r][c].getText().equals(String.valueOf(number))) {
                    return false; // ถ้ามีเลขซ้ำในกลุ่มย่อย 3x3
                }
            }
        }

        return true; // ถ้าไม่มีเลขซ้ำ
    }

    private void showGameOver() {
        JOptionPane.showMessageDialog(this, "Game Over! You made 5 incorrect attempts.", "Game Over",
                JOptionPane.ERROR_MESSAGE);
        resetGame(); // Optionally reset the game
    }

    private void resetGame() {
        incorrectAttempts = 0; // Reset incorrect attempts
        moveHistory.clear(); // Clear move history
        attemptLabel.setText("Incorrect Attempts: 0/5"); // Reset the label
        fillRandomNumbers(); // เติมตัวเลขใหม่
    }

    private boolean checkVictory() {
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                if (cells[row][col].getText().isEmpty()
                        || !isValidMove(row, col, Integer.parseInt(cells[row][col].getText()))) {
                    return false;
                }
            }
        }
        return true;
    }

    private void undoMove() {
        if (!moveHistory.isEmpty()) {
            Move lastMove = moveHistory.pop();
            JTextField cell = cells[lastMove.row][lastMove.col];
            cell.setText(lastMove.previousValue);
        }
    }

    private void restartGame() {
        resetGame();
    }

    private static class Move {
        int row, col;
        String previousValue;

        Move(int row, int col, String previousValue) {
            this.row = row;
            this.col = col;
            this.previousValue = previousValue;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Sudoku());
    }
}