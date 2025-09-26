package models;

import java.util.*;

/**
 * Player class manages player state and game statistics
 * Handles health, points, timer, power-ups, inventory, and achievements
 */
public class Player {
    private int playerId;
    private String username;
    private int health;
    private int score;
    private int level;
    private int timer;
    private List<PowerUp> powerUps;
    private List<Achievement> achievements;
    private Map<String, Integer> inventory;
    
    /**
     * Default constructor for new players
     */
    public Player() {
        this.health = 100;
        this.score = 0;
        this.level = 1;
        this.timer = 60; // 60 seconds per question
        this.powerUps = new ArrayList<>();
        this.achievements = new ArrayList<>();
        this.inventory = new HashMap<>();
    }
    
    /**
     * Constructor for existing players
     * @param playerId The unique player identifier
     * @param username The player's username
     * @param health Current health points
     * @param score Current score
     * @param level Current level
     */
    public Player(int playerId, String username, int health, int score, int level) {
        this();
        this.playerId = playerId;
        this.username = username;
        this.health = health;
        this.score = score;
        this.level = level;
    }
    
    /**
     * Updates player score and checks for level up
     * @param points Points to add to current score
     */
    public void updateScore(int points) {
        if (points > 0) {
            this.score += points;
            checkLevelUp();
        }
    }
    
    /**
     * Checks if player should level up based on score
     */
    private void checkLevelUp() {
        int newLevel = (score / 1000) + 1;
        if (newLevel > this.level) {
            this.level = newLevel;
            // Level up bonus: restore some health
            healPlayer(20);
        }
    }
    
    /**
     * Reduces player health by specified damage
     * @param damage Amount of damage to take
     */
    public void takeDamage(int damage) {
        if (damage > 0) {
            this.health = Math.max(0, this.health - damage);
        }
    }
    
    /**
     * Restores player health by specified amount
     * @param amount Amount of health to restore
     */
    public void healPlayer(int amount) {
        if (amount > 0) {
            this.health = Math.min(100, this.health + amount);
        }
    }
    
    /**
     * Adds a power-up to player's collection
     * @param powerUp The power-up to add
     */
    public void addPowerUp(PowerUp powerUp) {
        if (powerUp != null) {
            this.powerUps.add(powerUp);
        }
    }
    
    /**
     * Uses a power-up if available
     * @param powerUpId The ID of the power-up to use
     * @return true if power-up was used successfully, false otherwise
     */
    public boolean usePowerUp(int powerUpId) {
        for (PowerUp powerUp : powerUps) {
            if (powerUp.getPowerUpId() == powerUpId) {
                powerUp.applyEffect(this);
                powerUps.remove(powerUp);
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks for newly unlocked achievements
     * @return List of newly unlocked achievements
     */
    public List<Achievement> checkAchievements() {
        List<Achievement> newAchievements = new ArrayList<>();
        for (Achievement achievement : achievements) {
            if (!achievement.isUnlocked() && achievement.checkUnlockCondition(this.score)) {
                achievement.setUnlocked(true);
                newAchievements.add(achievement);
            }
        }
        return newAchievements;
    }
    
    /**
     * Adds item to player inventory
     * @param itemName Name of the item
     * @param quantity Quantity to add
     */
    public void addToInventory(String itemName, int quantity) {
        if (itemName != null && quantity > 0) {
            inventory.put(itemName, inventory.getOrDefault(itemName, 0) + quantity);
        }
    }
    
    /**
     * Removes item from player inventory
     * @param itemName Name of the item
     * @param quantity Quantity to remove
     * @return true if item was removed successfully
     */
    public boolean removeFromInventory(String itemName, int quantity) {
        if (itemName != null && quantity > 0) {
            int currentQuantity = inventory.getOrDefault(itemName, 0);
            if (currentQuantity >= quantity) {
                inventory.put(itemName, currentQuantity - quantity);
                if (inventory.get(itemName) == 0) {
                    inventory.remove(itemName);
                }
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if player is alive
     * @return true if health > 0, false otherwise
     */
    public boolean isAlive() {
        return this.health > 0;
    }
    
    /**
     * Resets timer to default value
     */
    public void resetTimer() {
        this.timer = 60;
    }
    
    /**
     * Decrements timer by 1 second
     */
    public void decrementTimer() {
        if (this.timer > 0) {
            this.timer--;
        }
    }
    
    // Getters and Setters
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = Math.max(0, Math.min(100, health)); }
    
    public int getScore() { return score; }
    public void setScore(int score) { this.score = Math.max(0, score); }
    
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, level); }
    
    public int getTimer() { return timer; }
    public void setTimer(int timer) { this.timer = Math.max(0, timer); }
    
    public List<PowerUp> getPowerUps() { return new ArrayList<>(powerUps); }
    public void setPowerUps(List<PowerUp> powerUps) { this.powerUps = new ArrayList<>(powerUps); }
    
    public List<Achievement> getAchievements() { return new ArrayList<>(achievements); }
    public void setAchievements(List<Achievement> achievements) { this.achievements = new ArrayList<>(achievements); }
    
    public Map<String, Integer> getInventory() { return new HashMap<>(inventory); }
    public void setInventory(Map<String, Integer> inventory) { this.inventory = new HashMap<>(inventory); }
    
    @Override
    public String toString() {
        return "Player{" +
                "playerId=" + playerId +
                ", username='" + username + '\'' +
                ", health=" + health +
                ", score=" + score +
                ", level=" + level +
                ", timer=" + timer +
                '}';
    }
}
