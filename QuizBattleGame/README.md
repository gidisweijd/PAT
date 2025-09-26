# Quiz Battle Game

A Java Swing desktop application for quiz battles with MySQL database integration.

## Features

- **User Authentication**: Login and registration system with password hashing
- **Quiz Gameplay**: Multiple choice questions across various categories
- **Power-ups**: Special items to help during gameplay
- **Achievements**: Unlockable milestones and progress tracking
- **Real-time Stats**: Health, score, level, and timer tracking
- **Database Integration**: Persistent data storage with MySQL

## Categories

- General Knowledge
- Science
- History
- Sports
- Entertainment
- Geography

## Power-ups

- **Time Boost**: Adds extra seconds to the timer
- **Health Potion**: Restores health points
- **Double Points**: Next correct answers worth double points
- **Skip Question**: Skip difficult questions
- **Extra Life**: Significant health restoration
- **Time Freeze**: Freezes timer for current question

## Requirements

- Java 8 or higher
- MySQL 5.7 or higher
- MySQL Connector/J 8.0.33

## Setup Instructions

### 1. Database Setup

1. Install MySQL on your system
2. Create a new database:
   ```sql
   CREATE DATABASE quiz_battle_db;
   ```

3. Run the schema file to create tables and insert sample data:
   ```bash
   mysql -u root -p quiz_battle_db < resources/database/schema.sql
   ```

4. Update database credentials in `src/utils/GameConstants.java`:
   ```java
   public static final String DB_PASSWORD = "your_mysql_password";
   ```

### 2. MySQL Connector Setup

1. Download MySQL Connector/J 8.0.33 from [MySQL Downloads](https://dev.mysql.com/downloads/connector/j/)
2. Place the JAR file in the `lib/` directory
3. Add the JAR to your classpath when compiling and running

### 3. Compilation and Execution

#### Using Command Line:

1. Compile all Java files:
   ```bash
   javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/models/*.java src/database/*.java src/gui/*.java src/utils/*.java
   ```

2. Run the application:
   ```bash
   java -cp "bin:lib/mysql-connector-java-8.0.33.jar" gui.MainGameGUI
   ```

#### Using IDE:

1. Import the project into your IDE (Eclipse, IntelliJ IDEA, etc.)
2. Add the MySQL Connector JAR to your project's build path
3. Run the `MainGameGUI` class

## Default Test Accounts

- **Username**: testuser1, **Password**: test123
- **Username**: testuser2, **Password**: test123
- **Username**: admin, **Password**: test123

## Game Controls

- **A, B, C, D**: Select answer options
- **Enter**: Submit answer (when focused on login)
- **Escape**: Go back/pause game
- **F1**: Show instructions
- **F2**: Show achievements
- **F5**: Start new game

## Project Structure

```
QuizBattleGame/
├── src/
│   ├── models/           # Data models
│   │   ├── Player.java
│   │   ├── Question.java
│   │   ├── PowerUp.java
│   │   └── Achievement.java
│   ├── database/         # Database layer
│   │   └── DatabaseHelper.java
│   ├── gui/             # User interface
│   │   ├── LoginScreen.java
│   │   ├── GamePanel.java
│   │   ├── AchievementScreen.java
│   │   └── MainGameGUI.java
│   └── utils/           # Utilities
│       └── GameConstants.java
├── resources/
│   └── database/
│       └── schema.sql    # Database schema and sample data
└── lib/
    └── mysql-connector-java-8.0.33.jar
```

## Database Schema

The application uses the following main tables:

- **users**: Player accounts and statistics
- **questions**: Quiz questions with multiple choice answers
- **powerups**: Available power-up definitions
- **achievements**: Achievement definitions and requirements
- **user_powerups**: Player's power-up inventory
- **user_achievements**: Unlocked achievements per player
- **inventory**: General player inventory items

## Scoring System

- **Correct Answer**: +10 points (default)
- **Wrong Answer**: -10 health points
- **Time Bonus**: Points multiplied by remaining time
- **Level Up**: Every 1000 points (restores 20 health)
- **Power-ups**: Various effects to aid gameplay

## Achievement System

Achievements are unlocked based on:
- **Score milestones**: Reach certain point totals
- **Level milestones**: Reach certain levels
- **Streak achievements**: Answer multiple questions correctly
- **Speed achievements**: Answer questions quickly

## Error Handling

The application includes comprehensive error handling for:
- Database connection issues
- Invalid user input
- Authentication failures
- Game state management
- UI responsiveness

## Future Enhancements

- Sound effects and music
- Multiplayer support
- Question difficulty scaling
- Custom question creation
- Statistics and analytics
- Mobile app version

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running
- Check database credentials in GameConstants.java
- Ensure database exists and schema is loaded
- Verify MySQL Connector JAR is in classpath

### Compilation Issues
- Ensure Java 8+ is installed
- Check all dependencies are in classpath
- Verify file paths and package structure

### Runtime Issues
- Check database connection
- Verify all required tables exist
- Check console for error messages

## License

This project is created for educational purposes as part of a school assignment.

## Contact

For questions or issues, please contact the development team.
