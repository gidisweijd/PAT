# Quiz Battle Game - Troubleshooting Guide

## ✅ **Current Status: WORKING**

The database connection issue has been resolved! The game should now work perfectly.

## 🔑 **Login Credentials**

Use these credentials to log in:

| Username | Password | Status |
|----------|----------|--------|
| `testuser1` | `test123` | ✅ Working |
| `testuser2` | `test123` | ✅ Working |
| `admin` | `test123` | ✅ Working |

## 🚀 **How to Run the Game**

1. **Make sure you're in the correct directory:**
   ```bash
   cd /Users/gideonsweijd/Desktop/repos/PAT/QuizBattleGame
   ```

2. **Run the game:**
   ```bash
   ./build.sh
   ```
   
   OR
   
   ```bash
   java -cp "bin:lib/mysql-connector-java-8.0.33.jar" gui.MainGameGUI
   ```

## 🔧 **What Was Fixed**

The "Unable to connect to database" error was caused by:
1. **Connection Management**: The database connection was being closed prematurely
2. **Resource Handling**: Try-with-resources was closing the connection too early
3. **Connection Validation**: Added proper connection testing and reconnection logic

## 🎮 **Game Features**

Once logged in, you can:
- Answer quiz questions across 6 categories
- Earn points and level up
- Use power-ups to help during gameplay
- Unlock achievements
- View your progress and statistics

## 📊 **Database Status**

- ✅ MySQL is running
- ✅ Database `quiz_battle_db` exists
- ✅ All tables created with sample data
- ✅ 60 questions across 6 categories
- ✅ 6 power-ups available
- ✅ 10 achievements to unlock
- ✅ 3 test user accounts ready

## 🆘 **If You Still Have Issues**

1. **Check MySQL is running:**
   ```bash
   brew services list | grep mysql
   ```

2. **Test database connection:**
   ```bash
   mysql -u root -e "SELECT 1;"
   ```

3. **Test login programmatically:**
   ```bash
   java -cp ".:bin:lib/mysql-connector-java-8.0.33.jar" LoginTest
   ```

4. **Restart MySQL if needed:**
   ```bash
   brew services restart mysql
   ```

## 🎯 **Quick Start**

1. Run: `./build.sh`
2. Login with: `testuser1` / `test123`
3. Start answering questions!
4. Have fun! 🎉

The game is now fully functional and ready to play!
