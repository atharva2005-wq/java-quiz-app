// File: ModernQuizApp.java

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ModernQuizApp extends JFrame {

    // --- CONFIGURATION ---
    private int TOTAL_QUESTIONS = 15; // Changed to non-final
    private static final int QUESTION_TIME = 10; // Seconds per question
    private static final Color BACKGROUND_COLOR = new Color(43, 43, 43);
    private static final Color PANEL_COLOR = new Color(60, 63, 65);
    private static final Color TEXT_COLOR = new Color(220, 220, 220);
    private static final Color ACCENT_COLOR = new Color(0, 123, 255);
    private static final Color CORRECT_COLOR = new Color(40, 167, 69);
    private static final Color INCORRECT_COLOR = new Color(220, 53, 69);

    // --- UI COMPONENTS ---
    private JLabel questionLabel, timerLabel, progressLabel;
    private RoundedButton nextButton;
    private Timer mainTimer, pauseTimer;

    // --- QUIZ LOGIC ---
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int timeLeft = QUESTION_TIME;
    private boolean answerRevealed = false;
    private final List<CustomRadioButton> optionButtons = new ArrayList<>();

    // --- DATA ---
    private final List<String[]> questions = new ArrayList<>();

    public ModernQuizApp() {
        setupFrame();
        loadQuestionsFromCSV(); // Load questions from CSV file
        setupUI();
        loadQuestion();
        setVisible(true);
    }

    private void setupFrame() {
        setTitle("Modern Java Quiz");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout());
    }

    private void loadQuestionsFromCSV() {
        try {
            // Create questions.csv file if it doesn't exist
            File csvFile = new File("questions.csv");
            if (!csvFile.exists()) {
                createDefaultQuestionsCSV(csvFile);
                System.out.println("Created default questions.csv file");
            }
            
            // Read all lines from CSV
            List<String> lines = Files.readAllLines(csvFile.toPath());
            
            // Parse each line (skip header if exists)
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                // Skip empty lines and potential header
                if (line.trim().isEmpty() || (i == 0 && line.toLowerCase().contains("question"))) {
                    continue;
                }
                
                // Parse CSV line (handle commas in questions)
                String[] parts = parseCSVLine(line);
                if (parts.length >= 6) {
                    questions.add(parts);
                }
            }
            
            // Update total questions count
            TOTAL_QUESTIONS = questions.size();
            System.out.println("Loaded " + TOTAL_QUESTIONS + " questions from CSV");
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading questions from CSV. Using default questions.", 
                "File Error", 
                JOptionPane.ERROR_MESSAGE);
            loadDefaultQuestions();
        }
    }

    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString().trim());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        result.add(field.toString().trim());
        return result.toArray(new String[0]);
    }

    private void createDefaultQuestionsCSV(File csvFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            // Write header
            writer.println("Question,Option1,Option2,Option3,Option4,CorrectAnswer");
            
            // Write default questions
            String[][] defaultQuestions = {
                {"Which of the following is not a Java feature?", "Dynamic", "Architecture Neutral", "Use of pointers", "Object-oriented", "Use of pointers"},
                {"What is the extension of Java code files?", ".js", ".txt", ".class", ".java", ".java"},
                {"Which of these is not a Java keyword?", "class", "interface", "extends", "unsigned", "unsigned"},
                {"Which package contains the Random class?", "java.util", "java.lang", "java.io", "java.net", "java.util"},
                {"Which method can be defined only once in a program?", "main method", "finalize method", "static method", "private method", "main method"},
                {"Which keyword is used to inherit a class in Java?", "super", "this", "extends", "implements", "extends"},
                {"Which of these cannot be used for a variable name in Java?", "identifier", "keyword", "variable", "none of the above", "keyword"},
                {"What is the default value of a local variable?", "0", "null", "depends on type", "no default value", "no default value"},
                {"Which of the following is not an OOP concept?", "Encapsulation", "Inheritance", "Polymorphism", "Compilation", "Compilation"},
                {"Which keyword is used to prevent inheritance in Java?", "stop", "final", "static", "private", "final"},
                {"Which collection class allows you to grow or shrink its size and provides indexed access?", "ArrayList", "HashMap", "LinkedList", "TreeSet", "ArrayList"},
                {"Which exception is thrown when dividing by zero?", "ArithmeticException", "NullPointerException", "ClassNotFoundException", "NumberFormatException", "ArithmeticException"},
                {"Which of these statements is correct about interfaces?", "Interfaces can have constructors", "Interfaces can extend other interfaces", "Interfaces can be instantiated", "All of the above", "Interfaces can extend other interfaces"},
                {"Which of the following is a marker interface?", "Runnable", "Serializable", "Comparable", "Cloneable", "Serializable"},
                {"Which of these is not part of Java's memory management?", "Stack", "Queue", "Heap", "Garbage Collection", "Queue"}
            };
            
            for (String[] question : defaultQuestions) {
                // Format each field with quotes to handle commas
                writer.println("\"" + question[0] + "\"," +
                              "\"" + question[1] + "\"," +
                              "\"" + question[2] + "\"," +
                              "\"" + question[3] + "\"," +
                              "\"" + question[4] + "\"," +
                              "\"" + question[5] + "\"");
            }
        }
    }

    private void loadDefaultQuestions() {
        // Fallback to original questions if CSV fails
        String[][] defaultQuestions = {
            {"Which of the following is not a Java feature?", "Dynamic", "Architecture Neutral", "Use of pointers", "Object-oriented", "Use of pointers"},
            {"What is the extension of Java code files?", ".js", ".txt", ".class", ".java", ".java"},
            {"Which of these is not a Java keyword?", "class", "interface", "extends", "unsigned", "unsigned"},
            {"Which package contains the Random class?", "java.util", "java.lang", "java.io", "java.net", "java.util"},
            {"Which method can be defined only once in a program?", "main method", "finalize method", "static method", "private method", "main method"}
        };
        
        questions.clear();
        questions.addAll(Arrays.asList(defaultQuestions));
        TOTAL_QUESTIONS = questions.size();
    }

    private void setupUI() {
        // --- HEADER PANEL ---
        RoundedPanel headerPanel = new RoundedPanel(15);
        headerPanel.setBackground(PANEL_COLOR);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        progressLabel = new JLabel("Question 1 / " + TOTAL_QUESTIONS);
        progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        progressLabel.setForeground(TEXT_COLOR);
        headerPanel.add(progressLabel, BorderLayout.WEST);

        timerLabel = new JLabel("Time: " + timeLeft + "s");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        timerLabel.setForeground(ACCENT_COLOR);
        headerPanel.add(timerLabel, BorderLayout.EAST);

        // --- QUESTION PANEL ---
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setOpaque(false);
        questionPanel.setBorder(new EmptyBorder(40, 25, 40, 25));
        questionLabel = new JLabel("<html>Loading question...</html>");
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        questionLabel.setForeground(TEXT_COLOR);
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        // --- OPTIONS PANEL ---
        JPanel optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new GridLayout(2, 2, 20, 20));
        optionsPanel.setBorder(new EmptyBorder(0, 25, 0, 25));

        for (int i = 0; i < 4; i++) {
            CustomRadioButton option = new CustomRadioButton("Option " + (i + 1));
            optionButtons.add(option);
            optionsPanel.add(option);
            int optionIndex = i;
            option.addActionListener(e -> handleOptionSelection(optionIndex));
        }

        // --- FOOTER PANEL ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(10, 25, 20, 25));
        nextButton = new RoundedButton("Submit");
        nextButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nextButton.setPreferredSize(new Dimension(150, 50));
        nextButton.addActionListener(e -> revealAnswer());
        footerPanel.add(nextButton);

        // --- MAIN LAYOUT ---
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setOpaque(false);
        mainContent.add(questionPanel, BorderLayout.NORTH);
        mainContent.add(optionsPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        setupTimers();
    }

    private void handleOptionSelection(int selectedIndex) {
        if (answerRevealed) return;
        for (int i = 0; i < optionButtons.size(); i++) {
            optionButtons.get(i).setSelected(i == selectedIndex);
        }
    }

    private void setupTimers() {
        mainTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time: " + timeLeft + "s");
            if (timeLeft <= 5) {
                timerLabel.setForeground(INCORRECT_COLOR);
            }
            if (timeLeft <= 0) {
                revealAnswer();
            }
        });

        pauseTimer = new Timer(1500, e -> loadQuestion()); // 1.5-second pause
        pauseTimer.setRepeats(false);
    }
    
    private void loadQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            showResult();
            return;
        }

        pauseTimer.stop();
        answerRevealed = false;
        nextButton.setText("Submit");
        nextButton.setEnabled(true);
        
        String[] currentQ = questions.get(currentQuestionIndex);
        questionLabel.setText("<html><body style='width: 550px;'>" + currentQ[0] + "</body></html>");
        
        for (int i = 0; i < 4; i++) {
            CustomRadioButton btn = optionButtons.get(i);
            btn.setText(currentQ[i + 1]);
            btn.setState(CustomRadioButton.State.NORMAL);
            btn.setEnabled(true);
            btn.setSelected(false);
        }
        
        progressLabel.setText("Question " + (currentQuestionIndex + 1) + " / " + TOTAL_QUESTIONS);
        timeLeft = QUESTION_TIME;
        timerLabel.setText("Time: " + timeLeft + "s");
        timerLabel.setForeground(ACCENT_COLOR);
        mainTimer.start();
    }

    private void revealAnswer() {
        mainTimer.stop();
        answerRevealed = true;
        nextButton.setText("Next");

        String correctAnswer = questions.get(currentQuestionIndex)[5];
        CustomRadioButton selectedButton = null;

        for (CustomRadioButton btn : optionButtons) {
            btn.setEnabled(false); // Disable all buttons
            if (btn.getText().equals(correctAnswer)) {
                btn.setState(CustomRadioButton.State.CORRECT);
            }
            if (btn.isSelected()) {
                selectedButton = btn;
            }
        }

        if (selectedButton != null) {
            if (selectedButton.getText().equals(correctAnswer)) {
                score++;
            } else {
                selectedButton.setState(CustomRadioButton.State.INCORRECT);
            }
        }

        currentQuestionIndex++;
        pauseTimer.start(); // Start the pause before the next question
    }

    private void showResult() {
        getContentPane().removeAll();
        setLayout(new GridBagLayout());

        JLabel resultTitle = new JLabel("Quiz Completed!");
        resultTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        resultTitle.setForeground(TEXT_COLOR);

        double percentage = ((double) score / TOTAL_QUESTIONS) * 100;
        JLabel scoreLabel = new JLabel(String.format("Your Score: %d / %d (%.2f%%)", score, TOTAL_QUESTIONS, percentage));
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        scoreLabel.setForeground(ACCENT_COLOR);

        // Add restart button
        RoundedButton restartButton = new RoundedButton("Restart Quiz");
        restartButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        restartButton.setPreferredSize(new Dimension(200, 50));
        restartButton.addActionListener(e -> restartQuiz());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 0, 10, 0);

        add(resultTitle, gbc);
        add(scoreLabel, gbc);
        add(restartButton, gbc);

        revalidate();
        repaint();
    }

    private void restartQuiz() {
        currentQuestionIndex = 0;
        score = 0;
        getContentPane().removeAll();
        setupUI();
        loadQuestion();
        revalidate();
        repaint();
    }

    // --- MAIN METHOD ---
    public static void main(String[] args) {
        // Set a modern Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            JOptionPane.showMessageDialog(null, "Error setting Look and Feel: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        SwingUtilities.invokeLater(ModernQuizApp::new);
    }
    
    // =================================================================================
    // --- CUSTOM UI COMPONENTS (INNER CLASSES) ---
    // =================================================================================

    /**
     * A custom JPanel with rounded corners.
     */
    class RoundedPanel extends JPanel {
    private final int cornerRadius;
        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            g2.dispose();
        }
    }
    
    /**
     * A custom JButton with rounded corners and hover effects.
     */
    class RoundedButton extends JButton {
        private Color hoverBackgroundColor;
        private Color pressedBackgroundColor;

        public RoundedButton(String text) {
            super(text);
            super.setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setBackground(ACCENT_COLOR);
            hoverBackgroundColor = ACCENT_COLOR.brighter();
            pressedBackgroundColor = ACCENT_COLOR.darker();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) setBackground(hoverBackgroundColor);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(ACCENT_COLOR);
                }
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) setBackground(pressedBackgroundColor);
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (isEnabled()) setBackground(hoverBackgroundColor);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
            super.paintComponent(g);
            g2.dispose();
        }
    }

    /**
     * A custom JRadioButton-like component that is more stylable.
     */
    class CustomRadioButton extends JButton {
        public enum State { NORMAL, CORRECT, INCORRECT }
        private State currentState = State.NORMAL;
        private boolean selected = false;

        public CustomRadioButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 18));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            updateAppearance();
        }

        public void setState(State state) {
            this.currentState = state;
            updateAppearance();
        }

    @Override
    public void setSelected(boolean selected) {
            this.selected = selected;
            updateAppearance();
        }

    @Override
    public boolean isSelected() {
            return selected;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

            // Border
            if (selected) {
                g2.setColor(getForeground().brighter());
                g2.setStroke(new BasicStroke(3));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 18, 18));
            }
            
            super.paintComponent(g);
            g2.dispose();
        }

        private void updateAppearance() {
            switch (currentState) {
                case CORRECT:
                    setBackground(CORRECT_COLOR);
                    setForeground(Color.WHITE);
                    break;
                case INCORRECT:
                    setBackground(INCORRECT_COLOR);
                    setForeground(Color.WHITE);
                    break;
                case NORMAL:
                default:
                    setBackground(PANEL_COLOR);
                    setForeground(TEXT_COLOR);
                    break;
            }
        }
    }
}