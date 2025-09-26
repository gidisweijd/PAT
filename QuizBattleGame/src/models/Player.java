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
    private int currentBossLevel;
    private int bossesDefeated;
    
    /**
     * Default constructor for new players
     */
    public Player() {
        this.health = 100;
        this.score = 0;
        this.level = 1;
        this.timer = 15; // 15 seconds per question (boss battle mode)
        this.powerUps = new ArrayList<>();
        this.achievements = new ArrayList<>();
        this.inventory = new HashMap<>();
        this.currentBossLevel = 1;
        this.bossesDefeated = 0;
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
     * Resets timer to default value (boss battle mode)
     */
    public void resetTimer() {
        this.timer = 15;
    }
    
    /**
     * Defeats a boss and advances to next boss level
     */
    public void defeatBoss() {
        this.bossesDefeated++;
        this.currentBossLevel++;
    }
    
    /**
     * Gets the current boss the player is fighting
     * @return Boss object for current level
     */
    public Boss getCurrentBoss() {
        return createBossForLevel(this.currentBossLevel);
    }
    
    /**
     * Creates a boss for the specified level
     * @param level Boss level
     * @return Boss object
     */
    private Boss createBossForLevel(int level) {
        String[] bossNames = {
            "Shadow Goblin", "Ice Troll", "Fire Drake", "Storm Giant", 
            "Dark Wizard", "Bone Dragon", "Void Lord", "Ancient Demon",
            "Crystal Golem", "Lightning Phoenix", "Nightmare King", "Chaos Beast"
        };
        
        String[] difficulties = {"Easy", "Medium", "Hard"};
        
        String name = bossNames[Math.min(level - 1, bossNames.length - 1)];
        int maxHp = 100 + (25 * (level - 1)); // HP increases by 25 per level
        String difficulty = difficulties[Math.min((level - 1) / 4, 2)]; // Every 4 levels, difficulty increases
        String description = "A level " + level + " " + difficulty.toLowerCase() + " boss with " + maxHp + " HP";
        
        return new Boss(level, name, level, maxHp, difficulty, description);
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
    
    public int getCurrentBossLevel() { return currentBossLevel; }
    public void setCurrentBossLevel(int currentBossLevel) { this.currentBossLevel = Math.max(1, currentBossLevel); }
    
    public int getBossesDefeated() { return bossesDefeated; }
    public void setBossesDefeated(int bossesDefeated) { this.bossesDefeated = Math.max(0, bossesDefeated); }
    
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
