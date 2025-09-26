package models;

/**
 * Achievement class stores achievement milestones
 * Tracks name, description, and unlock conditions
 */
public class Achievement {
    private int achievementId;
    private String name;
    private String description;
    private int pointsRequired;
    private boolean unlocked;
    private String category; // Optional category for grouping achievements
    
    /**
     * Default constructor
     */
    public Achievement() {
        this.unlocked = false;
        this.pointsRequired = 0;
    }
    
    /**
     * Constructor with all parameters
     * @param achievementId Unique achievement identifier
     * @param name Achievement name
     * @param description Achievement description
     * @param pointsRequired Points required to unlock
     * @param unlocked Whether achievement is unlocked
     */
    public Achievement(int achievementId, String name, String description, 
                      int pointsRequired, boolean unlocked) {
        this.achievementId = achievementId;
        this.name = name;
        this.description = description;
        this.pointsRequired = pointsRequired;
        this.unlocked = unlocked;
    }
    
    /**
     * Checks if the achievement should be unlocked based on player score
     * @param playerScore Current player score
     * @return true if achievement should be unlocked
     */
    public boolean checkUnlockCondition(int playerScore) {
        return !unlocked && playerScore >= pointsRequired;
    }
    
    /**
     * Checks if achievement is unlocked based on multiple conditions
     * @param playerScore Current player score
     * @param playerLevel Current player level
     * @param questionsAnswered Number of questions answered correctly
     * @return true if achievement should be unlocked
     */
    public boolean checkUnlockCondition(int playerScore, int playerLevel, int questionsAnswered) {
        if (unlocked) return false;
        
        // Score-based achievements
        if (pointsRequired > 0 && playerScore >= pointsRequired) {
            return true;
        }
        
        // Level-based achievements (if category indicates it)
        if ("LEVEL".equalsIgnoreCase(category) && playerLevel >= pointsRequired) {
            return true;
        }
        
        // Questions-based achievements
        if ("QUESTIONS".equalsIgnoreCase(category) && questionsAnswered >= pointsRequired) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Unlocks the achievement
     */
    public void unlock() {
        this.unlocked = true;
    }
    
    /**
     * Checks if the achievement is valid
     * @return true if achievement has valid data
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               description != null && !description.trim().isEmpty() &&
               pointsRequired >= 0;
    }
    
    /**
     * Gets the achievement rarity based on points required
     * @return String indicating rarity level
     */
    public String getRarity() {
        if (pointsRequired >= 10000) return "Legendary";
        if (pointsRequired >= 5000) return "Epic";
        if (pointsRequired >= 2000) return "Rare";
        if (pointsRequired >= 1000) return "Uncommon";
        return "Common";
    }
    
    /**
     * Gets a formatted progress string
     * @param currentScore Current player score
     * @return Progress description
     */
    public String getProgressDescription(int currentScore) {
        if (unlocked) {
            return "✓ Unlocked";
        }
        
        if (pointsRequired > 0) {
            int remaining = pointsRequired - currentScore;
            if (remaining <= 0) {
                return "Ready to unlock!";
            }
            return remaining + " points to go";
        }
        
        return "In progress...";
    }
    
    /**
     * Gets the achievement icon based on category and rarity
     * @return Icon character or emoji
     */
    public String getIcon() {
        if (unlocked) {
            return "🏆";
        }
        
        String rarity = getRarity();
        switch (rarity) {
            case "Legendary": return "👑";
            case "Epic": return "💎";
            case "Rare": return "⭐";
            case "Uncommon": return "🥈";
            default: return "🥉";
        }
    }
    
    // Getters and Setters
    public int getAchievementId() { return achievementId; }
    public void setAchievementId(int achievementId) { this.achievementId = achievementId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getPointsRequired() { return pointsRequired; }
    public void setPointsRequired(int pointsRequired) { 
        this.pointsRequired = Math.max(0, pointsRequired); 
    }
    
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    @Override
    public String toString() {
        return "Achievement{" +
                "achievementId=" + achievementId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", pointsRequired=" + pointsRequired +
                ", unlocked=" + unlocked +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Achievement that = (Achievement) obj;
        return achievementId == that.achievementId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(achievementId);
    }
}
