package models;

/**
 * Boss class represents a boss enemy that players fight by answering questions
 * Each boss has HP, name, level, and determines question difficulty
 */
public class Boss {
    private int bossId;
    private String name;
    private int level;
    private int maxHp;
    private int currentHp;
    private String difficulty; // Easy, Medium, Hard
    private String description;
    private String imageUrl; // For future boss images
    
    /**
     * Default constructor
     */
    public Boss() {
        this.level = 1;
        this.maxHp = 100;
        this.currentHp = 100;
        this.difficulty = "Easy";
    }
    
    /**
     * Constructor with all parameters
     * @param bossId Unique boss identifier
     * @param name Boss name
     * @param level Boss level
     * @param maxHp Maximum HP
     * @param difficulty Question difficulty for this boss
     * @param description Boss description
     */
    public Boss(int bossId, String name, int level, int maxHp, String difficulty, String description) {
        this.bossId = bossId;
        this.name = name;
        this.level = level;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.difficulty = difficulty;
        this.description = description;
    }
    
    /**
     * Takes damage from correct answers
     * @param damage Amount of damage to take
     */
    public void takeDamage(int damage) {
        if (damage > 0) {
            this.currentHp = Math.max(0, this.currentHp - damage);
        }
    }
    
    /**
     * Heals the boss (for special boss abilities)
     * @param amount Amount of healing
     */
    public void heal(int amount) {
        if (amount > 0) {
            this.currentHp = Math.min(maxHp, this.currentHp + amount);
        }
    }
    
    /**
     * Checks if boss is defeated
     * @return true if HP is 0 or below
     */
    public boolean isDefeated() {
        return this.currentHp <= 0;
    }
    
    /**
     * Gets HP percentage for progress bars
     * @return HP percentage (0.0 to 1.0)
     */
    public double getHpPercentage() {
        if (maxHp == 0) return 0.0;
        return (double) currentHp / maxHp;
    }
    
    /**
     * Gets damage amount based on boss level
     * @return Damage amount for correct answers
     */
    public int getDamagePerCorrectAnswer() {
        // Higher level bosses take less damage per correct answer
        int baseDamage = 20;
        int levelReduction = (level - 1) * 2; // Each level reduces damage by 2
        return Math.max(5, baseDamage - levelReduction); // Minimum 5 damage
    }
    
    /**
     * Gets the damage this boss deals to player for wrong answers
     * @return Damage amount for incorrect answers
     */
    public int getDamageToPlayer() {
        // Higher level bosses deal more damage
        int baseDamage = 15;
        int levelBonus = (level - 1) * 5; // Each level adds 5 damage
        return baseDamage + levelBonus;
    }
    
    /**
     * Resets boss to full HP (for retrying the same boss)
     */
    public void resetToFullHp() {
        this.currentHp = this.maxHp;
    }
    
    /**
     * Creates the next boss in progression
     * @return Next boss with higher level and HP
     */
    public Boss createNextBoss() {
        String[] bossNames = {
            "Shadow Goblin", "Ice Troll", "Fire Drake", "Storm Giant", 
            "Dark Wizard", "Bone Dragon", "Void Lord", "Ancient Demon",
            "Crystal Golem", "Lightning Phoenix", "Nightmare King", "Chaos Beast"
        };
        
        String[] difficulties = {"Easy", "Medium", "Hard"};
        
        int nextLevel = this.level + 1;
        String nextName = bossNames[Math.min(nextLevel - 1, bossNames.length - 1)];
        int nextMaxHp = this.maxHp + (25 * nextLevel); // HP increases by 25 per level
        String nextDifficulty = difficulties[Math.min((nextLevel - 1) / 4, 2)]; // Every 4 levels, difficulty increases
        String nextDescription = "A level " + nextLevel + " " + nextDifficulty.toLowerCase() + " boss with " + nextMaxHp + " HP";
        
        return new Boss(this.bossId + 1, nextName, nextLevel, nextMaxHp, nextDifficulty, nextDescription);
    }
    
    /**
     * Gets boss status for display
     * @return Formatted status string
     */
    public String getStatusString() {
        return String.format("Level %d %s - HP: %d/%d (%.1f%%)", 
            level, name, currentHp, maxHp, getHpPercentage() * 100);
    }
    
    /**
     * Gets boss battle cry or taunt
     * @return Random battle message
     */
    public String getBattleCry() {
        String[] battleCries = {
            "You dare challenge me?",
            "Your knowledge is weak!",
            "I will crush your mind!",
            "Answer correctly... if you can!",
            "Face my intellectual might!",
            "Your answers cannot save you!"
        };
        
        int randomIndex = (int) (Math.random() * battleCries.length);
        return battleCries[randomIndex];
    }
    
    // Getters and Setters
    public int getBossId() { return bossId; }
    public void setBossId(int bossId) { this.bossId = bossId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, level); }
    
    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { 
        this.maxHp = Math.max(1, maxHp);
        // Adjust current HP if it exceeds new max
        this.currentHp = Math.min(this.currentHp, this.maxHp);
    }
    
    public int getCurrentHp() { return currentHp; }
    public void setCurrentHp(int currentHp) { 
        this.currentHp = Math.max(0, Math.min(maxHp, currentHp)); 
    }
    
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    @Override
    public String toString() {
        return "Boss{" +
                "bossId=" + bossId +
                ", name='" + name + '\'' +
                ", level=" + level +
                ", currentHp=" + currentHp +
                ", maxHp=" + maxHp +
                ", difficulty='" + difficulty + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Boss boss = (Boss) obj;
        return bossId == boss.bossId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(bossId);
    }
}
