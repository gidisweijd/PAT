package gui;

import models.*;
import database.DatabaseHelper;
import utils.GameConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * AchievementScreen displays player achievements and progress
 * Shows unlocked achievements and progress towards locked ones
 */
public class AchievementScreen extends JPanel implements ActionListener {
    private JLabel titleLabel;
    private JLabel playerInfoLabel;
    private JScrollPane scrollPane;
    private JPanel achievementPanel;
    private JButton backButton;
    private JButton refreshButton;
    
    private Player currentPlayer;
    private DatabaseHelper dbHelper;
    private AchievementCallback achievementCallback;
    
    /**
     * Interface for achievement screen callbacks
     */
    public interface AchievementCallback {
        void onBackToGame();
    }
    
    /**
     * Constructor
     * @param player The current player
     * @param callback Achievement callback interface
     */
    public AchievementScreen(Player player, AchievementCallback callback) {
        this.currentPlayer = player;
        this.achievementCallback = callback;
        this.dbHelper = DatabaseHelper.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupStyling();
        
        loadAchievements();
    }
    
    /**
     * Initializes all GUI components
     */
    private void initializeComponents() {
        // Title
        titleLabel = new JLabel("Achievements");
        titleLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_TITLE));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Player info
        playerInfoLabel = new JLabel();
        playerInfoLabel.setFont(new Font("Arial", Font.PLAIN, GameConstants.FONT_SIZE_MEDIUM));
        playerInfoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Achievement panel
        achievementPanel = new JPanel();
        achievementPanel.setLayout(new BoxLayout(achievementPanel, BoxLayout.Y_AXIS));
        achievementPanel.setBackground(Color.WHITE);
        
        // Scroll pane
        scrollPane = new JScrollPane(achievementPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        // Buttons
        backButton = new JButton("Back to Game");
        backButton.setToolTipText("Return to the game (Escape)");
        backButton.setPreferredSize(new Dimension(150, 35));
        
        refreshButton = new JButton("Refresh");
        refreshButton.setToolTipText("Refresh achievements");
        refreshButton.setPreferredSize(new Dimension(100, 35));
    }
    
    /**
     * Sets up the layout using BorderLayout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(playerInfoLabel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.add(backButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        backButton.addActionListener(this);
        refreshButton.addActionListener(this);
        
        // Add keyboard listener for Escape key
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    handleBackToGame();
                }
            }
        });
        setFocusable(true);
    }
    
    /**
     * Sets up component styling
     */
    private void setupStyling() {
        // Style buttons
        backButton.setBackground(new Color(46, 134, 171));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM));
        
        refreshButton.setBackground(new Color(162, 59, 114));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM));
        
        // Style scroll pane
        scrollPane.getViewport().setBackground(Color.WHITE);
    }
    
    /**
     * Handles action events
     * @param e Action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            handleBackToGame();
        } else if (e.getSource() == refreshButton) {
            loadAchievements();
        }
    }
    
    /**
     * Handles back to game action
     */
    private void handleBackToGame() {
        if (achievementCallback != null) {
            achievementCallback.onBackToGame();
        }
    }
    
    /**
     * Loads achievements from database
     */
    private void loadAchievements() {
        SwingWorker<List<Achievement>, Void> worker = new SwingWorker<List<Achievement>, Void>() {
            @Override
            protected List<Achievement> doInBackground() throws Exception {
                return dbHelper.getAllAchievements();
            }
            
            @Override
            protected void done() {
                try {
                    List<Achievement> achievements = get();
                    displayAchievements(achievements);
                } catch (Exception e) {
                    showError("Error loading achievements: " + e.getMessage());
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Displays achievements in the panel
     * @param achievements List of achievements to display
     */
    private void displayAchievements(List<Achievement> achievements) {
        achievementPanel.removeAll();
        
        // Update player info
        updatePlayerInfo();
        
        if (achievements == null || achievements.isEmpty()) {
            JLabel noAchievementsLabel = new JLabel("No achievements available");
            noAchievementsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noAchievementsLabel.setFont(new Font("Arial", Font.ITALIC, GameConstants.FONT_SIZE_LARGE));
            noAchievementsLabel.setForeground(Color.GRAY);
            achievementPanel.add(noAchievementsLabel);
        } else {
            // Sort achievements by unlocked status and points required
            achievements.sort((a1, a2) -> {
                if (a1.isUnlocked() != a2.isUnlocked()) {
                    return a1.isUnlocked() ? -1 : 1; // Unlocked first
                }
                return Integer.compare(a1.getPointsRequired(), a2.getPointsRequired());
            });
            
            for (Achievement achievement : achievements) {
                JPanel achievementCard = createAchievementCard(achievement);
                achievementPanel.add(achievementCard);
                achievementPanel.add(Box.createVerticalStrut(10));
            }
        }
        
        achievementPanel.revalidate();
        achievementPanel.repaint();
    }
    
    /**
     * Creates an achievement card
     * @param achievement The achievement to display
     * @return Achievement card panel
     */
    private JPanel createAchievementCard(Achievement achievement) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Set background color based on unlock status
        if (achievement.isUnlocked()) {
            card.setBackground(new Color(240, 255, 240)); // Light green
        } else {
            card.setBackground(new Color(250, 250, 250)); // Light gray
        }
        
        // Icon and name panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(card.getBackground());
        
        JLabel iconLabel = new JLabel(achievement.getIcon());
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        
        JLabel nameLabel = new JLabel(achievement.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_LARGE));
        if (achievement.isUnlocked()) {
            nameLabel.setForeground(new Color(40, 167, 69)); // Green
        } else {
            nameLabel.setForeground(Color.GRAY);
        }
        
        headerPanel.add(iconLabel);
        headerPanel.add(nameLabel);
        
        // Description panel
        JPanel descPanel = new JPanel(new BorderLayout());
        descPanel.setBackground(card.getBackground());
        
        JLabel descLabel = new JLabel("<html><div style='width: 400px;'>" + achievement.getDescription() + "</div></html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, GameConstants.FONT_SIZE_MEDIUM));
        descLabel.setForeground(Color.BLACK);
        
        descPanel.add(descLabel, BorderLayout.CENTER);
        
        // Progress panel
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(card.getBackground());
        
        String progressText = achievement.getProgressDescription(currentPlayer.getScore());
        JLabel progressLabel = new JLabel(progressText);
        progressLabel.setFont(new Font("Arial", Font.ITALIC, GameConstants.FONT_SIZE_SMALL));
        
        if (achievement.isUnlocked()) {
            progressLabel.setForeground(new Color(40, 167, 69));
        } else {
            progressLabel.setForeground(Color.BLUE);
        }
        
        // Progress bar for locked achievements
        if (!achievement.isUnlocked() && achievement.getPointsRequired() > 0) {
            JProgressBar progressBar = new JProgressBar(0, achievement.getPointsRequired());
            progressBar.setValue(Math.min(currentPlayer.getScore(), achievement.getPointsRequired()));
            progressBar.setStringPainted(true);
            progressBar.setString(progressBar.getValue() + "/" + achievement.getPointsRequired());
            progressBar.setForeground(new Color(46, 134, 171));
            
            progressPanel.add(progressBar, BorderLayout.CENTER);
            progressPanel.add(progressLabel, BorderLayout.SOUTH);
        } else {
            progressPanel.add(progressLabel, BorderLayout.CENTER);
        }
        
        // Rarity label
        JLabel rarityLabel = new JLabel(achievement.getRarity());
        rarityLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_SMALL));
        rarityLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        switch (achievement.getRarity()) {
            case "Legendary":
                rarityLabel.setForeground(new Color(255, 215, 0)); // Gold
                break;
            case "Epic":
                rarityLabel.setForeground(new Color(138, 43, 226)); // Purple
                break;
            case "Rare":
                rarityLabel.setForeground(new Color(0, 191, 255)); // Blue
                break;
            case "Uncommon":
                rarityLabel.setForeground(new Color(50, 205, 50)); // Green
                break;
            default:
                rarityLabel.setForeground(Color.GRAY);
        }
        
        // Assemble the card
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(descPanel, BorderLayout.CENTER);
        card.add(progressPanel, BorderLayout.SOUTH);
        card.add(rarityLabel, BorderLayout.EAST);
        
        return card;
    }
    
    /**
     * Updates player information display
     */
    private void updatePlayerInfo() {
        String playerInfo = String.format(
            "Player: %s | Score: %d | Level: %d | Health: %d",
            currentPlayer.getUsername(),
            currentPlayer.getScore(),
            currentPlayer.getLevel(),
            currentPlayer.getHealth()
        );
        playerInfoLabel.setText(playerInfo);
    }
    
    /**
     * Shows error message
     * @param message Error message to display
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Refreshes the achievement display
     */
    public void refresh() {
        loadAchievements();
    }
    
    /**
     * Updates the current player
     * @param player New player object
     */
    public void updatePlayer(Player player) {
        this.currentPlayer = player;
        updatePlayerInfo();
    }
}
