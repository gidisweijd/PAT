package gui;

import models.*;
import database.DatabaseHelper;
import utils.GameConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * GamePanel displays the main quiz interface
 * Shows questions, answers, timer, health, points, and power-ups
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private JLabel questionLabel;
    private JButton[] answerButtons;
    private JLabel timerLabel;
    private JLabel healthLabel;
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private JPanel powerUpPanel;
    private JProgressBar healthProgressBar;
    private JProgressBar timerProgressBar;
    private JLabel categoryLabel;
    private JLabel statusLabel;
    
    private Player currentPlayer;
    private Question currentQuestion;
    private List<Question> questions;
    private DatabaseHelper dbHelper;
    private GameCallback gameCallback;
    
    private Timer gameTimer;
    private int questionIndex;
    private boolean gameActive;
    private boolean answerSubmitted;
    
    /**
     * Interface for game callbacks
     */
    public interface GameCallback {
        void onGameOver();
        void onLevelUp(int newLevel);
        void onAchievementUnlocked(Achievement achievement);
        void onQuestionAnswered(boolean correct);
    }
    
    /**
     * Constructor
     * @param player The current player
     * @param callback Game callback interface
     */
    public GamePanel(Player player, GameCallback callback) {
        System.out.println("GamePanel constructor called for player: " + player.getUsername());
        try {
            this.currentPlayer = player;
            this.gameCallback = callback;
            this.dbHelper = DatabaseHelper.getInstance();
            this.gameActive = false;
            this.answerSubmitted = false;
            
            System.out.println("Initializing GamePanel components...");
            initializeComponents();
            System.out.println("Components initialized successfully");
            
            System.out.println("Setting up layout...");
            setupLayout();
            System.out.println("Layout setup completed");
            
            System.out.println("Setting up event handlers...");
            setupEventHandlers();
            System.out.println("Event handlers setup completed");
            
            System.out.println("Setting up styling...");
            setupStyling();
            System.out.println("Styling setup completed");
            
            System.out.println("Loading questions...");
            loadQuestions();
            System.out.println("GamePanel constructor completed successfully");
        } catch (Exception e) {
            System.err.println("ERROR in GamePanel constructor: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    /**
     * Initializes all GUI components
     */
    private void initializeComponents() {
        // Question display
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_LARGE));
        questionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        questionLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Category label
        categoryLabel = new JLabel();
        categoryLabel.setFont(new Font("Arial", Font.ITALIC, GameConstants.FONT_SIZE_MEDIUM));
        categoryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Answer buttons
        answerButtons = new JButton[4];
        String[] buttonLabels = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            answerButtons[i] = new JButton(buttonLabels[i]);
            answerButtons[i].setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM));
            answerButtons[i].setPreferredSize(new Dimension(200, 50));
            answerButtons[i].setToolTipText("Press " + buttonLabels[i] + " or click to select this answer");
        }
        
        // Status labels
        timerLabel = new JLabel("Time: 60");
        healthLabel = new JLabel("Health: 100");
        scoreLabel = new JLabel("Score: 0");
        levelLabel = new JLabel("Level: 1");
        
        // Progress bars
        healthProgressBar = new JProgressBar(0, GameConstants.MAX_HEALTH);
        healthProgressBar.setStringPainted(true);
        healthProgressBar.setString("Health");
        
        timerProgressBar = new JProgressBar(0, GameConstants.DEFAULT_TIMER);
        timerProgressBar.setStringPainted(true);
        timerProgressBar.setString("Time");
        
        // Power-up panel
        powerUpPanel = new JPanel();
        powerUpPanel.setLayout(new FlowLayout());
        powerUpPanel.setBorder(BorderFactory.createTitledBorder("Power-ups"));
        
        // Status label for messages
        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM));
    }
    
    /**
     * Sets up the layout using BorderLayout and GridBagLayout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Top panel for player stats
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel for question and answers
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel for power-ups and status
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Creates the top panel with player statistics
     * @return Top panel
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Player stats
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        topPanel.add(scoreLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        topPanel.add(levelLabel, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0;
        topPanel.add(healthLabel, gbc);
        
        gbc.gridx = 3; gbc.gridy = 0;
        topPanel.add(timerLabel, gbc);
        
        // Progress bars
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        topPanel.add(healthProgressBar, gbc);
        
        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2;
        topPanel.add(timerProgressBar, gbc);
        
        return topPanel;
    }
    
    /**
     * Creates the center panel with question and answers
     * @return Center panel
     */
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        
        // Question panel
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.add(categoryLabel, BorderLayout.NORTH);
        questionPanel.add(questionLabel, BorderLayout.CENTER);
        
        // Answer buttons panel
        JPanel answerPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        answerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        for (JButton button : answerButtons) {
            answerPanel.add(button);
        }
        
        centerPanel.add(questionPanel, BorderLayout.NORTH);
        centerPanel.add(answerPanel, BorderLayout.CENTER);
        
        return centerPanel;
    }
    
    /**
     * Creates the bottom panel with power-ups and status
     * @return Bottom panel
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(240, 240, 240));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        bottomPanel.add(powerUpPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        
        return bottomPanel;
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        for (JButton button : answerButtons) {
            button.addActionListener(this);
        }
        
        // Add keyboard listeners
        addKeyListener(this);
        setFocusable(true);
        
        // Set default button (will be set when component is added to window)
        // getRootPane().setDefaultButton(answerButtons[0]);
    }
    
    /**
     * Sets up component styling
     */
    private void setupStyling() {
        // Style answer buttons
        Color buttonColor = new Color(46, 134, 171); // Dark blue
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM);
        
        for (JButton button : answerButtons) {
            button.setBackground(buttonColor);
            button.setForeground(buttonTextColor);
            button.setFont(buttonFont);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createRaisedBevelBorder());
            button.setOpaque(true); // Ensure background color is visible
        }
        
        // Style progress bars
        healthProgressBar.setForeground(new Color(40, 167, 69)); // Green
        timerProgressBar.setForeground(new Color(220, 53, 69)); // Red
        
        // Style labels
        Font labelFont = new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM);
        scoreLabel.setFont(labelFont);
        levelLabel.setFont(labelFont);
        healthLabel.setFont(labelFont);
        timerLabel.setFont(labelFont);
        
        // Set colors for labels
        scoreLabel.setForeground(new Color(40, 167, 69));
        levelLabel.setForeground(new Color(162, 59, 114));
        healthLabel.setForeground(new Color(220, 53, 69));
        timerLabel.setForeground(new Color(255, 193, 7));
    }
    
    /**
     * Handles action events
     * @param e Action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameActive || answerSubmitted) return;
        
        for (int i = 0; i < answerButtons.length; i++) {
            if (e.getSource() == answerButtons[i]) {
                handleAnswer((char) ('A' + i));
                break;
            }
        }
    }
    
    /**
     * Handles key events
     * @param e Key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (!gameActive || answerSubmitted) return;
        
        char key = Character.toUpperCase(e.getKeyChar());
        if (key >= 'A' && key <= 'D') {
            handleAnswer(key);
        } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            pauseGame();
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    /**
     * Loads questions from database
     */
    private void loadQuestions() {
        System.out.println("loadQuestions() called");
        SwingWorker<List<Question>, Void> worker = new SwingWorker<List<Question>, Void>() {
            @Override
            protected List<Question> doInBackground() throws Exception {
                System.out.println("SwingWorker: Getting all questions from database...");
                return dbHelper.getAllQuestions();
            }
            
            @Override
            protected void done() {
                try {
                    System.out.println("SwingWorker: Questions loaded, processing results...");
                    questions = get();
                    if (questions != null && !questions.isEmpty()) {
                        System.out.println("SwingWorker: " + questions.size() + " questions loaded successfully");
                        questionIndex = 0;
                        startGame();
                    } else {
                        System.out.println("SwingWorker: No questions available");
                        showStatus("No questions available. Please contact administrator.", Color.RED);
                    }
                } catch (Exception e) {
                    System.out.println("SwingWorker: Error loading questions: " + e.getMessage());
                    e.printStackTrace();
                    showStatus("Error loading questions: " + e.getMessage(), Color.RED);
                }
            }
        };
        
        System.out.println("Starting SwingWorker to load questions...");
        worker.execute();
    }
    
    /**
     * Starts the game
     */
    private void startGame() {
        gameActive = true;
        answerSubmitted = false;
        updatePlayerStatus();
        displayNextQuestion();
        startTimer();
    }
    
    /**
     * Displays the next question
     */
    private void displayNextQuestion() {
        if (questionIndex >= questions.size()) {
            endGame();
            return;
        }
        
        currentQuestion = questions.get(questionIndex);
        answerSubmitted = false;
        
        // Update display
        categoryLabel.setText("Category: " + currentQuestion.getCategory());
        questionLabel.setText("<html><div style='text-align: center; width: 600px;'>" + 
                             currentQuestion.getQuestionText() + "</div></html>");
        
        // Update answer buttons
        answerButtons[0].setText("A) " + currentQuestion.getOptionA());
        answerButtons[1].setText("B) " + currentQuestion.getOptionB());
        answerButtons[2].setText("C) " + currentQuestion.getOptionC());
        answerButtons[3].setText("D) " + currentQuestion.getOptionD());
        
        // Reset button colors to default blue and enable buttons
        Color defaultButtonColor = new Color(46, 134, 171); // Dark blue
        for (JButton button : answerButtons) {
            button.setBackground(defaultButtonColor);
            button.setEnabled(true);
        }
        
        // Reset timer
        currentPlayer.resetTimer();
        updateTimerDisplay();
        
        // Start timer for this question
        startTimer();
        
        // Request focus for keyboard input
        requestFocus();
    }
    
    /**
     * Handles answer submission
     * @param answer The selected answer
     */
    private void handleAnswer(char answer) {
        if (answerSubmitted || currentQuestion == null) return;
        
        answerSubmitted = true;
        stopTimer();
        
        boolean correct = currentQuestion.validateAnswer(answer);
        
        // Highlight correct and incorrect answers
        highlightAnswers(answer, correct);
        
        // Update player score
        if (correct) {
            int points = currentQuestion.getPoints();
            currentPlayer.updateScore(points);
            showStatus("Correct! +" + points + " points", Color.GREEN);
            
            if (gameCallback != null) {
                gameCallback.onQuestionAnswered(true);
            }
        } else {
            currentPlayer.takeDamage(10);
            showStatus("Incorrect! The correct answer was " + currentQuestion.getCorrectAnswer(), Color.RED);
            
            if (gameCallback != null) {
                gameCallback.onQuestionAnswered(false);
            }
        }
        
        // Check for level up first
        checkLevelUp();
        
        // Check for achievements
        checkAchievements();
        
        // Update player status after level/achievement checks
        updatePlayerStatus();
        
        // Check if player is still alive
        if (!currentPlayer.isAlive()) {
            endGame();
            return;
        }
        
        // Move to next question after delay
        Timer delayTimer = new Timer();
        delayTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    questionIndex++;
                    displayNextQuestion();
                });
            }
        }, 2000); // 2 second delay
    }
    
    /**
     * Highlights the correct and incorrect answers
     * @param selectedAnswer The answer selected by player
     * @param correct Whether the selected answer is correct
     */
    private void highlightAnswers(char selectedAnswer, boolean correct) {
        // Reset all button colors
        for (JButton button : answerButtons) {
            button.setBackground(new Color(46, 134, 171));
        }
        
        // Highlight correct answer in green
        int correctIndex = currentQuestion.getCorrectAnswer() - 'A';
        answerButtons[correctIndex].setBackground(new Color(40, 167, 69));
        
        // Highlight incorrect selected answer in red
        if (!correct && selectedAnswer >= 'A' && selectedAnswer <= 'D') {
            int selectedIndex = selectedAnswer - 'A';
            answerButtons[selectedIndex].setBackground(new Color(220, 53, 69));
        }
        
        // Disable all buttons
        for (JButton button : answerButtons) {
            button.setEnabled(false);
        }
    }
    
    /**
     * Starts the game timer
     */
    private void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        
        gameTimer = new Timer();
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    currentPlayer.decrementTimer();
                    updateTimerDisplay();
                    
                    if (currentPlayer.getTimer() <= 0) {
                        handleTimeUp();
                    }
                });
            }
        }, 1000, 1000); // Update every second
    }
    
    /**
     * Stops the game timer
     */
    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }
    
    /**
     * Handles time up event
     */
    private void handleTimeUp() {
        if (answerSubmitted) return;
        
        answerSubmitted = true;
        stopTimer();
        
        // Show correct answer
        highlightAnswers(' ', false);
        
        currentPlayer.takeDamage(5); // Time penalty
        showStatus("Time's up! The correct answer was " + currentQuestion.getCorrectAnswer(), Color.ORANGE);
        
        updatePlayerStatus();
        
        if (!currentPlayer.isAlive()) {
            endGame();
            return;
        }
        
        // Move to next question
        Timer delayTimer = new Timer();
        delayTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    questionIndex++;
                    displayNextQuestion();
                });
            }
        }, 2000);
    }
    
    /**
     * Updates timer display
     */
    private void updateTimerDisplay() {
        int timer = currentPlayer.getTimer();
        timerLabel.setText("Time: " + timer);
        timerProgressBar.setValue(timer);
        
        // Change color based on time remaining
        if (timer <= GameConstants.TIMER_CRITICAL_THRESHOLD) {
            timerProgressBar.setForeground(Color.RED);
        } else if (timer <= GameConstants.TIMER_WARNING_THRESHOLD) {
            timerProgressBar.setForeground(Color.ORANGE);
        } else {
            timerProgressBar.setForeground(new Color(40, 167, 69));
        }
    }
    
    /**
     * Updates player status display
     */
    private void updatePlayerStatus() {
        scoreLabel.setText("Score: " + currentPlayer.getScore());
        levelLabel.setText("Level: " + currentPlayer.getLevel());
        healthLabel.setText("Health: " + currentPlayer.getHealth());
        
        healthProgressBar.setValue(currentPlayer.getHealth());
        
        // Change health bar color based on health level
        if (currentPlayer.getHealth() <= 25) {
            healthProgressBar.setForeground(Color.RED);
        } else if (currentPlayer.getHealth() <= 50) {
            healthProgressBar.setForeground(Color.ORANGE);
        } else {
            healthProgressBar.setForeground(new Color(40, 167, 69));
        }
        
        // Update power-ups display
        updatePowerUpsDisplay();
        
        // Save player progress to database
        savePlayerProgress();
    }
    
    /**
     * Updates power-ups display
     */
    private void updatePowerUpsDisplay() {
        powerUpPanel.removeAll();
        
        List<PowerUp> powerUps = currentPlayer.getPowerUps();
        if (powerUps.isEmpty()) {
            powerUpPanel.add(new JLabel("No power-ups available"));
        } else {
            for (PowerUp powerUp : powerUps) {
                JButton powerUpButton = new JButton(powerUp.getName());
                powerUpButton.setToolTipText(powerUp.getDescription());
                powerUpButton.addActionListener(e -> usePowerUp(powerUp));
                powerUpPanel.add(powerUpButton);
            }
        }
        
        powerUpPanel.revalidate();
        powerUpPanel.repaint();
    }
    
    /**
     * Uses a power-up
     * @param powerUp The power-up to use
     */
    private void usePowerUp(PowerUp powerUp) {
        if (currentPlayer.usePowerUp(powerUp.getPowerUpId())) {
            showStatus("Used " + powerUp.getName() + "!", Color.BLUE);
            updatePlayerStatus();
        } else {
            showStatus("Failed to use " + powerUp.getName(), Color.RED);
        }
    }
    
    /**
     * Checks for level up
     */
    private void checkLevelUp() {
        int newLevel = (currentPlayer.getScore() / GameConstants.LEVEL_UP_THRESHOLD) + 1;
        if (newLevel > currentPlayer.getLevel()) {
            System.out.println("Level up! Score: " + currentPlayer.getScore() + ", New level: " + newLevel);
            currentPlayer.setLevel(newLevel);
            showStatus("Level Up! You are now level " + newLevel, Color.MAGENTA);
            
            // Update the level display immediately
            levelLabel.setText("Level: " + newLevel);
            
            if (gameCallback != null) {
                gameCallback.onLevelUp(newLevel);
            }
        }
    }
    
    /**
     * Checks for achievements
     */
    private void checkAchievements() {
        List<Achievement> newAchievements = currentPlayer.checkAchievements();
        for (Achievement achievement : newAchievements) {
            showStatus("Achievement Unlocked: " + achievement.getName(), Color.CYAN);
            
            if (gameCallback != null) {
                gameCallback.onAchievementUnlocked(achievement);
            }
        }
    }
    
    /**
     * Saves player progress to database
     */
    private void savePlayerProgress() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                dbHelper.updatePlayerScore(currentPlayer.getPlayerId(), currentPlayer.getScore());
                dbHelper.updatePlayerHealth(currentPlayer.getPlayerId(), currentPlayer.getHealth());
                dbHelper.updatePlayerLevel(currentPlayer.getPlayerId(), currentPlayer.getLevel());
                return null;
            }
            
            @Override
            protected void done() {
                // Progress saved silently
            }
        };
        
        worker.execute();
    }
    
    /**
     * Shows status message
     * @param message The message to show
     * @param color The color of the message
     */
    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
        
        // Clear status after 3 seconds
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> statusLabel.setText(" "));
            }
        }, 3000);
    }
    
    /**
     * Pauses the game
     */
    private void pauseGame() {
        stopTimer();
        gameActive = false;
        showStatus("Game Paused - Press any key to continue", Color.BLUE);
    }
    
    /**
     * Ends the game
     */
    private void endGame() {
        stopTimer();
        gameActive = false;
        
        showStatus("Game Over! Final Score: " + currentPlayer.getScore(), Color.RED);
        
        if (gameCallback != null) {
            gameCallback.onGameOver();
        }
    }
    
    /**
     * Gets the current player
     * @return Current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
}
