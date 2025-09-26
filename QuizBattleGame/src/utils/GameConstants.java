package utils;

/**
 * GameConstants class contains all game configuration constants
 * Centralizes magic numbers and configuration values
 */
public class GameConstants {
    
    // Database Configuration
    public static final String DB_URL = "jdbc:mysql://localhost:3306/quiz_battle_db";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = ""; // Set your MySQL password here
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // Game Configuration
    public static final int DEFAULT_HEALTH = 100;
    public static final int DEFAULT_TIMER = 15; // seconds per question (boss battle mode)
    public static final int DEFAULT_SCORE = 0;
    public static final int DEFAULT_LEVEL = 1;
    public static final int MAX_HEALTH = 100;
    public static final int MIN_HEALTH = 0;
    
    // Boss Battle Configuration
    public static final int BOSS_STARTING_HP = 100;
    public static final int BOSS_HP_INCREASE_PER_LEVEL = 25;
    public static final int BOSS_DAMAGE_PER_CORRECT_ANSWER = 20;
    public static final int BOSS_DAMAGE_TO_PLAYER = 15;
    public static final int BOSS_LEVEL_DAMAGE_REDUCTION = 2;
    public static final int BOSS_LEVEL_DAMAGE_INCREASE = 5;
    
    // Scoring System
    public static final int CORRECT_ANSWER_POINTS = 10;
    public static final int WRONG_ANSWER_PENALTY = 5;
    public static final int TIME_BONUS_MULTIPLIER = 2;
    public static final int LEVEL_UP_THRESHOLD = 1000; // points per level
    public static final int LEVEL_UP_HEALTH_BONUS = 20;
    
    // Timer Configuration
    public static final int TIMER_WARNING_THRESHOLD = 10; // seconds
    public static final int TIMER_CRITICAL_THRESHOLD = 5; // seconds
    public static final int TIMER_UPDATE_INTERVAL = 1000; // milliseconds
    
    // Power-up Effects
    public static final String POWERUP_ADD_TIME = "ADD_TIME";
    public static final String POWERUP_RESTORE_HEALTH = "RESTORE_HEALTH";
    public static final String POWERUP_DOUBLE_POINTS = "DOUBLE_POINTS";
    public static final String POWERUP_SKIP_QUESTION = "SKIP_QUESTION";
    public static final String POWERUP_EXTRA_LIFE = "EXTRA_LIFE";
    public static final String POWERUP_TIME_FREEZE = "TIME_FREEZE";
    
    // Power-up Values
    public static final int TIME_POWERUP_VALUE = 15; // seconds
    public static final int HEALTH_POWERUP_VALUE = 25; // health points
    public static final int DOUBLE_POINTS_USES = 3; // number of uses
    public static final int SKIP_QUESTION_USES = 1; // number of uses
    
    // Question Categories
    public static final String CATEGORY_GENERAL = "General Knowledge";
    public static final String CATEGORY_SCIENCE = "Science";
    public static final String CATEGORY_HISTORY = "History";
    public static final String CATEGORY_SPORTS = "Sports";
    public static final String CATEGORY_ENTERTAINMENT = "Entertainment";
    public static final String CATEGORY_GEOGRAPHY = "Geography";
    
    // Achievement Categories
    public static final String ACHIEVEMENT_SCORE = "SCORE";
    public static final String ACHIEVEMENT_LEVEL = "LEVEL";
    public static final String ACHIEVEMENT_QUESTIONS = "QUESTIONS";
    public static final String ACHIEVEMENT_STREAK = "STREAK";
    
    // UI Configuration
    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 600;
    public static final int MIN_WINDOW_WIDTH = 600;
    public static final int MIN_WINDOW_HEIGHT = 400;
    
    // Colors (for reference, actual colors will be set in GUI)
    public static final String COLOR_PRIMARY = "#2E86AB";
    public static final String COLOR_SECONDARY = "#A23B72";
    public static final String COLOR_SUCCESS = "#F18F01";
    public static final String COLOR_DANGER = "#C73E1D";
    public static final String COLOR_WARNING = "#FFD23F";
    public static final String COLOR_INFO = "#06FFA5";
    
    // Font Sizes
    public static final int FONT_SIZE_SMALL = 12;
    public static final int FONT_SIZE_MEDIUM = 14;
    public static final int FONT_SIZE_LARGE = 18;
    public static final int FONT_SIZE_TITLE = 24;
    
    // Validation Limits
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 50;
    public static final int MAX_QUESTION_TEXT_LENGTH = 500;
    public static final int MAX_OPTION_TEXT_LENGTH = 200;
    
    // Error Messages
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid username or password";
    public static final String ERROR_USERNAME_EXISTS = "Username already exists";
    public static final String ERROR_DATABASE_CONNECTION = "Unable to connect to database";
    public static final String ERROR_INVALID_INPUT = "Invalid input provided";
    public static final String ERROR_INSUFFICIENT_POWERUPS = "Insufficient power-ups";
    public static final String ERROR_GAME_OVER = "Game Over! Your health reached zero";
    
    // Success Messages
    public static final String SUCCESS_LOGIN = "Login successful!";
    public static final String SUCCESS_REGISTRATION = "Registration successful!";
    public static final String SUCCESS_CORRECT_ANSWER = "Correct! +%d points";
    public static final String SUCCESS_LEVEL_UP = "Level Up! You are now level %d";
    public static final String SUCCESS_ACHIEVEMENT_UNLOCKED = "Achievement Unlocked: %s";
    
    // File Paths
    public static final String RESOURCES_PATH = "resources/";
    public static final String DATABASE_SCHEMA_PATH = "resources/database/schema.sql";
    public static final String LOG_FILE_PATH = "quiz_battle.log";
    
    // Game States
    public static final String STATE_LOGIN = "LOGIN";
    public static final String STATE_GAME = "GAME";
    public static final String STATE_ACHIEVEMENTS = "ACHIEVEMENTS";
    public static final String STATE_GAME_OVER = "GAME_OVER";
    
    // Answer Options
    public static final char ANSWER_A = 'A';
    public static final char ANSWER_B = 'B';
    public static final char ANSWER_C = 'C';
    public static final char ANSWER_D = 'D';
    
    // Keyboard Shortcuts
    public static final int KEY_ENTER = 10;
    public static final int KEY_ESCAPE = 27;
    public static final int KEY_SPACE = 32;
    
    // Animation and Timing
    public static final int ANIMATION_DELAY = 100; // milliseconds
    public static final int NOTIFICATION_DISPLAY_TIME = 3000; // milliseconds
    public static final int ACHIEVEMENT_DISPLAY_TIME = 5000; // milliseconds
    
    // Private constructor to prevent instantiation
    private GameConstants() {
        throw new UnsupportedOperationException("GameConstants class cannot be instantiated");
    }
}
