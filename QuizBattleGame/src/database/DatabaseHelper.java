package database;

import models.*;
import utils.GameConstants;
import java.sql.*;
import java.util.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * DatabaseHelper manages all database interactions
 * Uses JDBC for MySQL connectivity with prepared statements
 */
public class DatabaseHelper {
    private static DatabaseHelper instance;
    private Connection connection;
    
    /**
     * Private constructor for singleton pattern
     */
    private DatabaseHelper() {
        initializeConnection();
    }
    
    /**
     * Gets the singleton instance of DatabaseHelper
     * @return DatabaseHelper instance
     */
    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }
    
    /**
     * Initializes database connection
     */
    private void initializeConnection() {
        try {
            Class.forName(GameConstants.DB_DRIVER);
            connection = DriverManager.getConnection(
                GameConstants.DB_URL, 
                GameConstants.DB_USER, 
                GameConstants.DB_PASSWORD
            );
            System.out.println("Database connection established successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }
    
    /**
     * Gets a database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                initializeConnection();
            }
            // Test the connection
            if (!connection.isValid(5)) {
                System.out.println("Connection invalid, reconnecting...");
                initializeConnection();
            }
        } catch (SQLException e) {
            System.err.println("Connection error, attempting to reconnect: " + e.getMessage());
            initializeConnection();
        }
        return connection;
    }
    
    /**
     * Authenticates user with username and password
     * @param username The username
     * @param password The password
     * @return Player object if authentication successful, null otherwise
     */
    public Player authenticate(String username, String password) {
        System.out.println("DatabaseHelper.authenticate called for user: " + username);
        if (username == null || password == null || username.trim().isEmpty()) {
            System.out.println("Invalid credentials provided");
            return null;
        }
        
        String sql = "SELECT player_id, username, score, level, health FROM users WHERE username = ? AND password = ?";
        
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            System.out.println("Getting database connection...");
            stmt = getConnection().prepareStatement(sql);
            System.out.println("Prepared statement created successfully");
            stmt.setString(1, username.trim());
            stmt.setString(2, hashPassword(password));
            
            System.out.println("Executing query...");
            rs = stmt.executeQuery();
            if (rs.next()) {
                Player player = new Player(
                    rs.getInt("player_id"),
                    rs.getString("username"),
                    rs.getInt("health"),
                    rs.getInt("score"),
                    rs.getInt("level")
                );
                
                // Load player's power-ups, achievements, and inventory
                loadPlayerPowerUps(player);
                loadPlayerAchievements(player);
                loadPlayerInventory(player);
                
                return player;
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
        
        return null;
    }
    
    /**
     * Registers a new user
     * @param username The username
     * @param password The password
     * @return true if registration successful, false otherwise
     */
    public boolean registerUser(String username, String password) {
        if (username == null || password == null || 
            username.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }
        
        // Check if username already exists
        if (userExists(username)) {
            return false;
        }
        
        String sql = "INSERT INTO users (username, password, score, level, health) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            stmt.setString(2, hashPassword(password));
            stmt.setInt(3, GameConstants.DEFAULT_SCORE);
            stmt.setInt(4, GameConstants.DEFAULT_LEVEL);
            stmt.setInt(5, GameConstants.DEFAULT_HEALTH);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if username already exists
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    public boolean userExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("User existence check error: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Gets questions by category
     * @param category The question category
     * @return List of Question objects
     */
    public List<Question> getQuestions(String category) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE category = ? ORDER BY RAND() LIMIT 10";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, category);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question(
                        rs.getInt("question_id"),
                        rs.getString("category"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_answer").charAt(0),
                        rs.getInt("points")
                    );
                    questions.add(question);
                }
            }
        } catch (SQLException e) {
            System.err.println("Get questions error: " + e.getMessage());
        }
        
        return questions;
    }
    
    /**
     * Gets all available questions
     * @return List of all Question objects
     */
    public List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY RAND()";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Question question = new Question(
                    rs.getInt("question_id"),
                    rs.getString("category"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_answer").charAt(0),
                    rs.getInt("points")
                );
                questions.add(question);
            }
        } catch (SQLException e) {
            System.err.println("Get all questions error: " + e.getMessage());
        }
        
        return questions;
    }
    
    /**
     * Updates player score
     * @param playerId The player ID
     * @param score The new score
     * @return true if update successful
     */
    public boolean updatePlayerScore(int playerId, int score) {
        String sql = "UPDATE users SET score = ? WHERE player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, score);
            stmt.setInt(2, playerId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Update score error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Updates player health
     * @param playerId The player ID
     * @param health The new health value
     * @return true if update successful
     */
    public boolean updatePlayerHealth(int playerId, int health) {
        String sql = "UPDATE users SET health = ? WHERE player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, health);
            stmt.setInt(2, playerId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Update health error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Updates player level
     * @param playerId The player ID
     * @param level The new level
     * @return true if update successful
     */
    public boolean updatePlayerLevel(int playerId, int level) {
        String sql = "UPDATE users SET level = ? WHERE player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, level);
            stmt.setInt(2, playerId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Update level error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Saves power-up to player's collection
     * @param playerId The player ID
     * @param powerUpId The power-up ID
     * @param quantity The quantity to add
     * @return true if save successful
     */
    public boolean savePowerUp(int playerId, int powerUpId, int quantity) {
        String sql = "INSERT INTO user_powerups (player_id, powerup_id, quantity) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE quantity = quantity + ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            stmt.setInt(2, powerUpId);
            stmt.setInt(3, quantity);
            stmt.setInt(4, quantity);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Save power-up error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Unlocks achievement for player
     * @param playerId The player ID
     * @param achievementId The achievement ID
     * @return true if unlock successful
     */
    public boolean unlockAchievement(int playerId, int achievementId) {
        String sql = "INSERT IGNORE INTO user_achievements (player_id, achievement_id) VALUES (?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            stmt.setInt(2, achievementId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Unlock achievement error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets player information
     * @param playerId The player ID
     * @return Player object
     */
    public Player getPlayerInfo(int playerId) {
        String sql = "SELECT player_id, username, score, level, health FROM users WHERE player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Player player = new Player(
                        rs.getInt("player_id"),
                        rs.getString("username"),
                        rs.getInt("health"),
                        rs.getInt("score"),
                        rs.getInt("level")
                    );
                    
                    loadPlayerPowerUps(player);
                    loadPlayerAchievements(player);
                    loadPlayerInventory(player);
                    
                    return player;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get player info error: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Updates player inventory
     * @param playerId The player ID
     * @param itemName The item name
     * @param quantity The quantity
     * @return true if update successful
     */
    public boolean updateInventory(int playerId, String itemName, int quantity) {
        String sql = "INSERT INTO inventory (player_id, item_name, quantity) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE quantity = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            stmt.setString(2, itemName);
            stmt.setInt(3, quantity);
            stmt.setInt(4, quantity);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Update inventory error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets all power-ups
     * @return List of PowerUp objects
     */
    public List<PowerUp> getAllPowerUps() {
        List<PowerUp> powerUps = new ArrayList<>();
        String sql = "SELECT * FROM powerups";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                PowerUp powerUp = new PowerUp(
                    rs.getInt("powerup_id"),
                    rs.getString("name"),
                    rs.getString("effect"),
                    rs.getInt("value"),
                    rs.getString("description")
                );
                powerUps.add(powerUp);
            }
        } catch (SQLException e) {
            System.err.println("Get power-ups error: " + e.getMessage());
        }
        
        return powerUps;
    }
    
    /**
     * Gets all achievements
     * @return List of Achievement objects
     */
    public List<Achievement> getAllAchievements() {
        List<Achievement> achievements = new ArrayList<>();
        String sql = "SELECT * FROM achievements";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Achievement achievement = new Achievement(
                    rs.getInt("achievement_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("points_required"),
                    false // Will be set based on player's unlocked achievements
                );
                achievements.add(achievement);
            }
        } catch (SQLException e) {
            System.err.println("Get achievements error: " + e.getMessage());
        }
        
        return achievements;
    }
    
    /**
     * Loads player's power-ups
     * @param player The player object
     */
    private void loadPlayerPowerUps(Player player) {
        String sql = "SELECT p.*, up.quantity FROM powerups p " +
                    "JOIN user_powerups up ON p.powerup_id = up.powerup_id " +
                    "WHERE up.player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, player.getPlayerId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PowerUp powerUp = new PowerUp(
                        rs.getInt("powerup_id"),
                        rs.getString("name"),
                        rs.getString("effect"),
                        rs.getInt("value"),
                        rs.getString("description")
                    );
                    
                    // Add multiple copies based on quantity
                    int quantity = rs.getInt("quantity");
                    for (int i = 0; i < quantity; i++) {
                        player.addPowerUp(powerUp);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Load player power-ups error: " + e.getMessage());
        }
        
        // Give new players some starting power-ups if they have none
        if (player.getPowerUps().isEmpty()) {
            giveStartingPowerUps(player);
        }
    }
    
    /**
     * Gives starting power-ups to new players
     * @param player The player to give power-ups to
     */
    private void giveStartingPowerUps(Player player) {
        try {
            System.out.println("Giving starting power-ups to player: " + player.getUsername());
            
            // Give 2 Time Boost, 1 Health Potion, 1 Double Points
            savePowerUp(player.getPlayerId(), 1, 2); // Time Boost
            savePowerUp(player.getPlayerId(), 2, 1); // Health Potion  
            savePowerUp(player.getPlayerId(), 3, 1); // Double Points
            
            // Reload power-ups after giving them
            String sql = "SELECT p.*, up.quantity FROM powerups p " +
                        "JOIN user_powerups up ON p.powerup_id = up.powerup_id " +
                        "WHERE up.player_id = ?";
            
            try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
                stmt.setInt(1, player.getPlayerId());
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        PowerUp powerUp = new PowerUp(
                            rs.getInt("powerup_id"),
                            rs.getString("name"),
                            rs.getString("effect"),
                            rs.getInt("value"),
                            rs.getString("description")
                        );
                        
                        int quantity = rs.getInt("quantity");
                        for (int i = 0; i < quantity; i++) {
                            player.addPowerUp(powerUp);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error giving starting power-ups: " + e.getMessage());
        }
    }
    
    /**
     * Loads player's achievements
     * @param player The player object
     */
    private void loadPlayerAchievements(Player player) {
        String sql = "SELECT a.*, CASE WHEN ua.player_id IS NOT NULL THEN 1 ELSE 0 END as unlocked " +
                    "FROM achievements a " +
                    "LEFT JOIN user_achievements ua ON a.achievement_id = ua.achievement_id AND ua.player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, player.getPlayerId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Achievement achievement = new Achievement(
                        rs.getInt("achievement_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("points_required"),
                        rs.getInt("unlocked") == 1
                    );
                    player.getAchievements().add(achievement);
                }
            }
        } catch (SQLException e) {
            System.err.println("Load player achievements error: " + e.getMessage());
        }
    }
    
    /**
     * Loads player's inventory
     * @param player The player object
     */
    private void loadPlayerInventory(Player player) {
        String sql = "SELECT item_name, quantity FROM inventory WHERE player_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, player.getPlayerId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    player.addToInventory(
                        rs.getString("item_name"),
                        rs.getInt("quantity")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Load player inventory error: " + e.getMessage());
        }
    }
    
    /**
     * Hashes password using SHA-256
     * @param password The plain text password
     * @return Hashed password
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Password hashing error: " + e.getMessage());
            return password; // Fallback to plain text (not recommended for production)
        }
    }
    
    /**
     * Closes database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
