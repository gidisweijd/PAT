package models;

/**
 * PowerUp class defines power-up properties and effects
 * Each power-up has name, effect type, and value
 */
public class PowerUp {
    private int powerUpId;
    private String name;
    private String effect; // "ADD_TIME", "RESTORE_HEALTH", "DOUBLE_POINTS", "SKIP_QUESTION"
    private int value;
    private String description;
    
    /**
     * Default constructor
     */
    public PowerUp() {
        this.value = 1;
    }
    
    /**
     * Constructor with all parameters
     * @param powerUpId Unique power-up identifier
     * @param name Power-up name
     * @param effect Effect type
     * @param value Effect value
     * @param description Power-up description
     */
    public PowerUp(int powerUpId, String name, String effect, int value, String description) {
        this.powerUpId = powerUpId;
        this.name = name;
        this.effect = effect;
        this.value = value;
        this.description = description;
    }
    
    /**
     * Applies the power-up effect to the player
     * @param player The player to apply the effect to
     */
    public void applyEffect(Player player) {
        if (player == null) return;
        
        switch (effect.toUpperCase()) {
            case "ADD_TIME":
                player.setTimer(player.getTimer() + value);
                break;
            case "RESTORE_HEALTH":
                player.healPlayer(value);
                break;
            case "DOUBLE_POINTS":
                // This effect would be applied during scoring
                player.addToInventory("DOUBLE_POINTS", value);
                break;
            case "SKIP_QUESTION":
                player.addToInventory("SKIP_QUESTION", value);
                break;
            case "EXTRA_LIFE":
                player.healPlayer(50); // Restore significant health
                break;
            case "TIME_FREEZE":
                player.addToInventory("TIME_FREEZE", value);
                break;
            default:
                System.out.println("Unknown power-up effect: " + effect);
        }
    }
    
    /**
     * Checks if the power-up is valid
     * @return true if power-up has valid data
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               effect != null && !effect.trim().isEmpty() &&
               value > 0 &&
               description != null && !description.trim().isEmpty();
    }
    
    /**
     * Gets the effect type as an enum-like string
     * @return The effect type
     */
    public String getEffectType() {
        return effect != null ? effect.toUpperCase() : "";
    }
    
    /**
     * Checks if this power-up can be used multiple times
     * @return true if it's a consumable power-up
     */
    public boolean isConsumable() {
        return !effect.equalsIgnoreCase("PERMANENT_BONUS");
    }
    
    /**
     * Gets a formatted description of the power-up effect
     * @return Formatted effect description
     */
    public String getEffectDescription() {
        switch (effect.toUpperCase()) {
            case "ADD_TIME":
                return "Adds " + value + " seconds to timer";
            case "RESTORE_HEALTH":
                return "Restores " + value + " health points";
            case "DOUBLE_POINTS":
                return "Next " + value + " correct answers give double points";
            case "SKIP_QUESTION":
                return "Skip " + value + " question(s)";
            case "EXTRA_LIFE":
                return "Restores 50 health points";
            case "TIME_FREEZE":
                return "Freezes timer for " + value + " question(s)";
            default:
                return "Unknown effect";
        }
    }
    
    // Getters and Setters
    public int getPowerUpId() { return powerUpId; }
    public void setPowerUpId(int powerUpId) { this.powerUpId = powerUpId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEffect() { return effect; }
    public void setEffect(String effect) { this.effect = effect; }
    
    public int getValue() { return value; }
    public void setValue(int value) { this.value = Math.max(1, value); }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    @Override
    public String toString() {
        return "PowerUp{" +
                "powerUpId=" + powerUpId +
                ", name='" + name + '\'' +
                ", effect='" + effect + '\'' +
                ", value=" + value +
                ", description='" + description + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PowerUp powerUp = (PowerUp) obj;
        return powerUpId == powerUp.powerUpId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(powerUpId);
    }
}
