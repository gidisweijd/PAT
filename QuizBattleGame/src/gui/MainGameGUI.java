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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * MainGameGUI is the main JFrame container
 * Manages screen transitions and overall game flow
 */
public class MainGameGUI extends JFrame implements ActionListener, KeyListener {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private LoginScreen loginScreen;
    private GamePanel gamePanel;
    private AchievementScreen achievementScreen;
    
    private Player currentPlayer;
    private DatabaseHelper dbHelper;
    
    private JMenuBar menuBar;
    private JMenu gameMenu;
    private JMenu helpMenu;
    private JMenuItem newGameItem;
    private JMenuItem achievementsItem;
    private JMenuItem logoutItem;
    private JMenuItem exitItem;
    private JMenuItem aboutItem;
    private JMenuItem instructionsItem;
    
    /**
     * Constructor
     */
    public MainGameGUI() {
        this.dbHelper = DatabaseHelper.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupStyling();
        setupMenuBar();
        
        // Start with login screen
        showLoginScreen();
    }
    
    /**
     * Initializes all GUI components
     */
    private void initializeComponents() {
        // Main panel with card layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Initialize screens
        loginScreen = new LoginScreen(new LoginScreen.LoginCallback() {
            @Override
            public void onLoginSuccess(Player player) {
                handleLoginSuccess(player);
            }
            
            @Override
            public void onLoginError(String message) {
                handleLoginError(message);
            }
        });
        
        gamePanel = null; // Will be initialized after login
        achievementScreen = null; // Will be initialized after login
        
        // Menu components
        menuBar = new JMenuBar();
        gameMenu = new JMenu("Game");
        helpMenu = new JMenu("Help");
        
        newGameItem = new JMenuItem("New Game");
        achievementsItem = new JMenuItem("Achievements");
        logoutItem = new JMenuItem("Logout");
        exitItem = new JMenuItem("Exit");
        aboutItem = new JMenuItem("About");
        instructionsItem = new JMenuItem("Instructions");
    }
    
    /**
     * Sets up the layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Add screens to main panel
        mainPanel.add(loginScreen, GameConstants.STATE_LOGIN);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        // Menu item listeners
        newGameItem.addActionListener(this);
        achievementsItem.addActionListener(this);
        logoutItem.addActionListener(this);
        exitItem.addActionListener(this);
        aboutItem.addActionListener(this);
        instructionsItem.addActionListener(this);
        
        // Window listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
        
        // Keyboard listener
        addKeyListener(this);
        setFocusable(true);
    }
    
    /**
     * Sets up component styling
     */
    private void setupStyling() {
        setTitle("Quiz Battle Game");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(GameConstants.MIN_WINDOW_WIDTH, GameConstants.MIN_WINDOW_HEIGHT));
        setLocationRelativeTo(null); // Center on screen
        
        // Set look and feel
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
        
        // Set icon (if available)
        try {
            setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icon.png")));
        } catch (Exception e) {
            // Icon not found, continue without it
        }
    }
    
    /**
     * Sets up the menu bar
     */
    private void setupMenuBar() {
        // Game menu
        gameMenu.setMnemonic(KeyEvent.VK_G);
        gameMenu.add(newGameItem);
        gameMenu.add(achievementsItem);
        gameMenu.addSeparator();
        gameMenu.add(logoutItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        
        // Help menu
        helpMenu.setMnemonic(KeyEvent.VK_H);
        helpMenu.add(instructionsItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        
        // Add menus to menu bar
        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
        
        // Initially disable game-related menu items
        updateMenuState(false);
    }
    
    /**
     * Handles action events
     * @param e Action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == newGameItem) {
            handleNewGame();
        } else if (e.getSource() == achievementsItem) {
            handleShowAchievements();
        } else if (e.getSource() == logoutItem) {
            handleLogout();
        } else if (e.getSource() == exitItem) {
            handleExit();
        } else if (e.getSource() == aboutItem) {
            handleAbout();
        } else if (e.getSource() == instructionsItem) {
            handleInstructions();
        }
    }
    
    /**
     * Handles key events
     * @param e Key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F1) {
            handleInstructions();
        } else if (e.getKeyCode() == KeyEvent.VK_F2) {
            handleShowAchievements();
        } else if (e.getKeyCode() == KeyEvent.VK_F5) {
            if (currentPlayer != null) {
                handleNewGame();
            }
        } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            if (currentPlayer != null) {
                handleLogout();
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    /**
     * Shows the login screen
     */
    private void showLoginScreen() {
        cardLayout.show(mainPanel, GameConstants.STATE_LOGIN);
        updateMenuState(false);
        loginScreen.focusUsernameField();
        requestFocus();
    }
    
    /**
     * Handles successful login
     * @param player The logged-in player
     */
    private void handleLoginSuccess(Player player) {
        System.out.println("MainGameGUI.handleLoginSuccess called for player: " + player.getUsername());
        
        // Prevent multiple calls
        if (this.currentPlayer != null) {
            System.out.println("Login already in progress, ignoring duplicate call");
            return;
        }
        
        this.currentPlayer = player;
        
        try {
            System.out.println("Creating GamePanel...");
            // Initialize game panel
            gamePanel = new GamePanel(player, new GamePanel.GameCallback() {
            @Override
            public void onGameOver() {
                handleGameOver();
            }
            
            @Override
            public void onLevelUp(int newLevel) {
                handleLevelUp(newLevel);
            }
            
            @Override
            public void onAchievementUnlocked(Achievement achievement) {
                handleAchievementUnlocked(achievement);
            }
            
            @Override
            public void onQuestionAnswered(boolean correct) {
                // Could add sound effects or animations here
            }
        });
        
        // Initialize achievement screen
        achievementScreen = new AchievementScreen(player, new AchievementScreen.AchievementCallback() {
            @Override
            public void onBackToGame() {
                switchToGame();
            }
        });
        
            System.out.println("GamePanel created successfully");
            
            // Add screens to main panel
            System.out.println("Adding panels to main panel...");
            mainPanel.add(gamePanel, GameConstants.STATE_GAME);
            mainPanel.add(achievementScreen, GameConstants.STATE_ACHIEVEMENTS);
            System.out.println("Panels added successfully");
            
            // Switch to game
            switchToGame();
            updateMenuState(true);
            
        } catch (Exception e) {
            System.err.println("ERROR creating GamePanel: " + e.getMessage());
            e.printStackTrace();
            // Reset currentPlayer so login can be attempted again
            this.currentPlayer = null;
        }
    }
    
    /**
     * Handles login error
     * @param message Error message
     */
    private void handleLoginError(String message) {
        // Error is already displayed in login screen
        // Could add additional error handling here if needed
    }
    
    /**
     * Switches to game screen
     */
    private void switchToGame() {
        System.out.println("Switching to game screen...");
        cardLayout.show(mainPanel, GameConstants.STATE_GAME);
        requestFocus();
        System.out.println("Game screen should now be visible");
    }
    
    /**
     * Switches to login screen
     */
    private void switchToLogin() {
        cardLayout.show(mainPanel, GameConstants.STATE_LOGIN);
        currentPlayer = null;
        gamePanel = null;
        achievementScreen = null;
        updateMenuState(false);
        requestFocus();
    }
    
    /**
     * Switches to achievements screen
     */
    private void switchToAchievements() {
        if (achievementScreen != null) {
            achievementScreen.updatePlayer(currentPlayer);
            cardLayout.show(mainPanel, GameConstants.STATE_ACHIEVEMENTS);
            requestFocus();
        }
    }
    
    /**
     * Handles new game
     */
    private void handleNewGame() {
        if (currentPlayer != null) {
            // Reset player for new game
            currentPlayer.setHealth(GameConstants.DEFAULT_HEALTH);
            currentPlayer.setTimer(GameConstants.DEFAULT_TIMER);
            
            // Create new game panel
            gamePanel = new GamePanel(currentPlayer, new GamePanel.GameCallback() {
                @Override
                public void onGameOver() {
                    handleGameOver();
                }
                
                @Override
                public void onLevelUp(int newLevel) {
                    handleLevelUp(newLevel);
                }
                
                @Override
                public void onAchievementUnlocked(Achievement achievement) {
                    handleAchievementUnlocked(achievement);
                }
                
                @Override
                public void onQuestionAnswered(boolean correct) {
                    // Could add sound effects or animations here
                }
            });
            
            mainPanel.add(gamePanel, GameConstants.STATE_GAME);
            switchToGame();
        }
    }
    
    /**
     * Handles show achievements
     */
    private void handleShowAchievements() {
        if (currentPlayer != null) {
            switchToAchievements();
        }
    }
    
    /**
     * Handles logout
     */
    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (result == JOptionPane.YES_OPTION) {
            switchToLogin();
        }
    }
    
    /**
     * Handles exit
     */
    private void handleExit() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit the game?",
            "Exit Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (result == JOptionPane.YES_OPTION) {
            // Close database connection only when actually exiting
            // dbHelper.closeConnection();
            System.exit(0);
        }
    }
    
    /**
     * Handles game over
     */
    private void handleGameOver() {
        String message = String.format(
            "Game Over!\n\nFinal Score: %d\nLevel: %d\n\nWould you like to play again?",
            currentPlayer.getScore(),
            currentPlayer.getLevel()
        );
        
        int result = JOptionPane.showConfirmDialog(
            this,
            message,
            "Game Over",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE
        );
        
        if (result == JOptionPane.YES_OPTION) {
            handleNewGame();
        } else {
            switchToAchievements();
        }
    }
    
    /**
     * Handles level up
     * @param newLevel The new level
     */
    private void handleLevelUp(int newLevel) {
        String message = String.format(
            "Congratulations!\n\nYou've reached Level %d!\n\nYou've earned bonus health!",
            newLevel
        );
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Level Up!",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Handles achievement unlocked
     * @param achievement The unlocked achievement
     */
    private void handleAchievementUnlocked(Achievement achievement) {
        String message = String.format(
            "Achievement Unlocked!\n\n%s\n\n%s",
            achievement.getName(),
            achievement.getDescription()
        );
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Achievement Unlocked!",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Handles about dialog
     */
    private void handleAbout() {
        String message = "Quiz Battle Game\n\n" +
                        "Version 1.0\n\n" +
                        "A Java Swing desktop application for quiz battles.\n" +
                        "Test your knowledge across various categories!\n\n" +
                        "Developed with Java Swing and MySQL.";
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "About Quiz Battle Game",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Handles instructions dialog
     */
    private void handleInstructions() {
        String message = "Quiz Battle Game Instructions\n\n" +
                        "Gameplay:\n" +
                        "• Answer multiple choice questions correctly\n" +
                        "• Each correct answer gives you points\n" +
                        "• Wrong answers reduce your health\n" +
                        "• Time runs out for each question\n\n" +
                        "Controls:\n" +
                        "• Use A, B, C, D keys or click buttons to answer\n" +
                        "• Press Escape to pause/go back\n" +
                        "• F1 - Show instructions\n" +
                        "• F2 - Show achievements\n" +
                        "• F5 - New game\n\n" +
                        "Power-ups:\n" +
                        "• Add Time: Extra seconds for questions\n" +
                        "• Restore Health: Heal yourself\n" +
                        "• Double Points: Next answers worth double\n" +
                        "• Skip Question: Skip difficult questions\n\n" +
                        "Achievements:\n" +
                        "• Unlock achievements by reaching milestones\n" +
                        "• View your progress in the achievements screen";
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Game Instructions",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Updates menu state based on login status
     * @param loggedIn Whether user is logged in
     */
    private void updateMenuState(boolean loggedIn) {
        newGameItem.setEnabled(loggedIn);
        achievementsItem.setEnabled(loggedIn);
        logoutItem.setEnabled(loggedIn);
        
        // Set accelerators
        if (loggedIn) {
            newGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
            achievementsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        }
        
        instructionsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
    }
    
    /**
     * Main method to start the application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Set system properties for better look and feel
        System.setProperty("swing.aatext", "true");
        System.setProperty("swing.useSystemFontSettings", "true");
        
        // Create and show the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                new MainGameGUI().setVisible(true);
            } catch (Exception e) {
                System.err.println("Error starting application: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
