-- Quiz Battle Game Database Schema
-- MySQL Database: quiz_battle_db

-- Create database (run this first)
-- CREATE DATABASE quiz_battle_db;
-- USE quiz_battle_db;

-- Users table - stores player information
CREATE TABLE users (
    player_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    score INT DEFAULT 0,
    level INT DEFAULT 1,
    health INT DEFAULT 100,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Questions table - stores quiz questions
CREATE TABLE questions (
    question_id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_answer CHAR(1) NOT NULL CHECK (correct_answer IN ('A', 'B', 'C', 'D')),
    points INT DEFAULT 10,
    difficulty ENUM('Easy', 'Medium', 'Hard') DEFAULT 'Medium',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Power-ups table - defines available power-ups
CREATE TABLE powerups (
    powerup_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    effect VARCHAR(100) NOT NULL,
    value INT NOT NULL DEFAULT 1,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User power-ups table - tracks player's power-ups
CREATE TABLE user_powerups (
    id INT PRIMARY KEY AUTO_INCREMENT,
    player_id INT NOT NULL,
    powerup_id INT NOT NULL,
    quantity INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES users(player_id) ON DELETE CASCADE,
    FOREIGN KEY (powerup_id) REFERENCES powerups(powerup_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_powerup (player_id, powerup_id)
);

-- Achievements table - defines available achievements
CREATE TABLE achievements (
    achievement_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    points_required INT NOT NULL DEFAULT 0,
    category VARCHAR(50) DEFAULT 'SCORE',
    icon VARCHAR(10) DEFAULT '🏆',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User achievements table - tracks unlocked achievements
CREATE TABLE user_achievements (
    id INT PRIMARY KEY AUTO_INCREMENT,
    player_id INT NOT NULL,
    achievement_id INT NOT NULL,
    unlocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES users(player_id) ON DELETE CASCADE,
    FOREIGN KEY (achievement_id) REFERENCES achievements(achievement_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_achievement (player_id, achievement_id)
);

-- Inventory table - tracks player's items
CREATE TABLE inventory (
    inventory_id INT PRIMARY KEY AUTO_INCREMENT,
    player_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES users(player_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_item (player_id, item_name)
);

-- Game sessions table - tracks game sessions
CREATE TABLE game_sessions (
    session_id INT PRIMARY KEY AUTO_INCREMENT,
    player_id INT NOT NULL,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    final_score INT DEFAULT 0,
    questions_answered INT DEFAULT 0,
    correct_answers INT DEFAULT 0,
    FOREIGN KEY (player_id) REFERENCES users(player_id) ON DELETE CASCADE
);

-- Question statistics table - tracks question performance
CREATE TABLE question_stats (
    stat_id INT PRIMARY KEY AUTO_INCREMENT,
    question_id INT NOT NULL,
    player_id INT NOT NULL,
    answered_correctly BOOLEAN NOT NULL,
    time_taken INT DEFAULT 0, -- in seconds
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(question_id) ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES users(player_id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_score ON users(score DESC);
CREATE INDEX idx_questions_category ON questions(category);
CREATE INDEX idx_questions_difficulty ON questions(difficulty);
CREATE INDEX idx_user_powerups_player ON user_powerups(player_id);
CREATE INDEX idx_user_achievements_player ON user_achievements(player_id);
CREATE INDEX idx_inventory_player ON inventory(player_id);
CREATE INDEX idx_game_sessions_player ON game_sessions(player_id);
CREATE INDEX idx_question_stats_question ON question_stats(question_id);
CREATE INDEX idx_question_stats_player ON question_stats(player_id);

-- Insert sample power-ups
INSERT INTO powerups (name, effect, value, description) VALUES
('Time Boost', 'ADD_TIME', 15, 'Adds 15 seconds to the current question timer'),
('Health Potion', 'RESTORE_HEALTH', 25, 'Restores 25 health points'),
('Double Points', 'DOUBLE_POINTS', 3, 'Next 3 correct answers give double points'),
('Skip Question', 'SKIP_QUESTION', 1, 'Skip the current question'),
('Extra Life', 'EXTRA_LIFE', 1, 'Restores 50 health points'),
('Time Freeze', 'TIME_FREEZE', 1, 'Freezes timer for current question');

-- Insert sample achievements
INSERT INTO achievements (name, description, points_required, category, icon) VALUES
('First Steps', 'Score your first 100 points', 100, 'SCORE', '🥉'),
('Getting Started', 'Reach 500 points', 500, 'SCORE', '🥈'),
('On Fire', 'Reach 1,000 points', 1000, 'SCORE', '🥇'),
('Knowledge Seeker', 'Reach 2,500 points', 2500, 'SCORE', '⭐'),
('Quiz Master', 'Reach 5,000 points', 5000, 'SCORE', '💎'),
('Legendary Player', 'Reach 10,000 points', 10000, 'SCORE', '👑'),
('Level Up', 'Reach level 5', 5, 'LEVEL', '📈'),
('High Achiever', 'Reach level 10', 10, 'LEVEL', '🏆'),
('Perfect Score', 'Answer 10 questions correctly in a row', 10, 'STREAK', '🎯'),
('Speed Demon', 'Answer a question in under 10 seconds', 0, 'SPEED', '⚡');

-- Insert sample questions - General Knowledge
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('General Knowledge', 'What is the capital of France?', 'London', 'Berlin', 'Paris', 'Madrid', 'C', 10, 'Easy'),
('General Knowledge', 'Which planet is known as the Red Planet?', 'Venus', 'Mars', 'Jupiter', 'Saturn', 'B', 10, 'Easy'),
('General Knowledge', 'What is the largest mammal in the world?', 'Elephant', 'Blue whale', 'Giraffe', 'Hippopotamus', 'B', 10, 'Easy'),
('General Knowledge', 'Who painted the Mona Lisa?', 'Vincent van Gogh', 'Pablo Picasso', 'Leonardo da Vinci', 'Michelangelo', 'C', 15, 'Medium'),
('General Knowledge', 'What is the chemical symbol for gold?', 'Go', 'Gd', 'Au', 'Ag', 'C', 15, 'Medium'),
('General Knowledge', 'Which country is known as the Land of the Rising Sun?', 'China', 'South Korea', 'Japan', 'Thailand', 'C', 10, 'Easy'),
('General Knowledge', 'What is the smallest country in the world?', 'Monaco', 'Vatican City', 'San Marino', 'Liechtenstein', 'B', 15, 'Medium'),
('General Knowledge', 'Who wrote "Romeo and Juliet"?', 'Charles Dickens', 'William Shakespeare', 'Mark Twain', 'Jane Austen', 'B', 10, 'Easy'),
('General Knowledge', 'What is the currency of Japan?', 'Won', 'Yuan', 'Yen', 'Baht', 'C', 10, 'Easy'),
('General Knowledge', 'Which ocean is the largest?', 'Atlantic', 'Indian', 'Arctic', 'Pacific', 'D', 10, 'Easy');

-- Insert sample questions - Science
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('Science', 'What is the chemical symbol for water?', 'H2O', 'CO2', 'NaCl', 'O2', 'A', 10, 'Easy'),
('Science', 'What is the speed of light?', '300,000 km/s', '150,000 km/s', '450,000 km/s', '600,000 km/s', 'A', 20, 'Hard'),
('Science', 'Which gas makes up most of Earth\'s atmosphere?', 'Oxygen', 'Carbon dioxide', 'Nitrogen', 'Hydrogen', 'C', 15, 'Medium'),
('Science', 'What is the hardest natural substance?', 'Gold', 'Iron', 'Diamond', 'Quartz', 'C', 15, 'Medium'),
('Science', 'What is the process by which plants make food?', 'Respiration', 'Photosynthesis', 'Digestion', 'Fermentation', 'B', 10, 'Easy'),
('Science', 'What is the atomic number of carbon?', '6', '12', '14', '8', 'A', 20, 'Hard'),
('Science', 'Which planet is closest to the Sun?', 'Venus', 'Earth', 'Mercury', 'Mars', 'C', 10, 'Easy'),
('Science', 'What is the unit of electric current?', 'Volt', 'Watt', 'Ampere', 'Ohm', 'C', 15, 'Medium'),
('Science', 'What is the chemical formula for table salt?', 'NaCl', 'KCl', 'CaCl2', 'MgCl2', 'A', 10, 'Easy'),
('Science', 'Which element has the symbol Fe?', 'Fluorine', 'Iron', 'Francium', 'Fermium', 'B', 15, 'Medium');

-- Insert sample questions - History
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('History', 'In which year did World War II end?', '1944', '1945', '1946', '1947', 'B', 15, 'Medium'),
('History', 'Who was the first President of the United States?', 'Thomas Jefferson', 'John Adams', 'George Washington', 'Benjamin Franklin', 'C', 10, 'Easy'),
('History', 'Which ancient wonder was located in Egypt?', 'Hanging Gardens', 'Colossus of Rhodes', 'Great Pyramid', 'Lighthouse of Alexandria', 'C', 15, 'Medium'),
('History', 'In which year did the Berlin Wall fall?', '1987', '1988', '1989', '1990', 'C', 15, 'Medium'),
('History', 'Who painted the ceiling of the Sistine Chapel?', 'Leonardo da Vinci', 'Michelangelo', 'Raphael', 'Donatello', 'B', 20, 'Hard'),
('History', 'Which empire was ruled by Julius Caesar?', 'Greek Empire', 'Roman Empire', 'Byzantine Empire', 'Ottoman Empire', 'B', 15, 'Medium'),
('History', 'In which century did the Renaissance begin?', '13th century', '14th century', '15th century', '16th century', 'B', 20, 'Hard'),
('History', 'Who was known as the Iron Lady?', 'Margaret Thatcher', 'Indira Gandhi', 'Golda Meir', 'Angela Merkel', 'A', 15, 'Medium'),
('History', 'Which war was fought between 1950-1953?', 'Vietnam War', 'Korean War', 'Cold War', 'Gulf War', 'B', 15, 'Medium'),
('History', 'Who was the last Tsar of Russia?', 'Nicholas I', 'Nicholas II', 'Alexander II', 'Alexander III', 'B', 20, 'Hard');

-- Insert sample questions - Sports
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('Sports', 'How many players are on a basketball team?', '4', '5', '6', '7', 'B', 10, 'Easy'),
('Sports', 'Which sport is played at Wimbledon?', 'Tennis', 'Golf', 'Cricket', 'Rugby', 'A', 10, 'Easy'),
('Sports', 'In which sport would you perform a slam dunk?', 'Volleyball', 'Basketball', 'Tennis', 'Badminton', 'B', 10, 'Easy'),
('Sports', 'How many holes are in a standard golf course?', '16', '17', '18', '19', 'C', 15, 'Medium'),
('Sports', 'Which country won the FIFA World Cup in 2018?', 'Germany', 'Brazil', 'France', 'Spain', 'C', 15, 'Medium'),
('Sports', 'In which sport do you score a touchdown?', 'Soccer', 'Rugby', 'American Football', 'Basketball', 'C', 15, 'Medium'),
('Sports', 'Which sport uses a shuttlecock?', 'Tennis', 'Badminton', 'Volleyball', 'Squash', 'B', 10, 'Easy'),
('Sports', 'How many players are on a soccer team?', '10', '11', '12', '13', 'B', 10, 'Easy'),
('Sports', 'Which sport is known as the "king of sports"?', 'Soccer', 'Basketball', 'Tennis', 'Golf', 'A', 15, 'Medium'),
('Sports', 'In which sport would you use a puck?', 'Soccer', 'Hockey', 'Basketball', 'Tennis', 'B', 10, 'Easy');

-- Insert sample questions - Entertainment
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('Entertainment', 'Which movie won the Academy Award for Best Picture in 2020?', 'Joker', '1917', 'Parasite', 'Once Upon a Time in Hollywood', 'C', 20, 'Hard'),
('Entertainment', 'Who played Jack in Titanic?', 'Brad Pitt', 'Tom Cruise', 'Leonardo DiCaprio', 'Matt Damon', 'C', 15, 'Medium'),
('Entertainment', 'Which band sang "Bohemian Rhapsody"?', 'The Beatles', 'Queen', 'Led Zeppelin', 'Pink Floyd', 'B', 15, 'Medium'),
('Entertainment', 'What is the highest-grossing film of all time?', 'Avatar', 'Avengers: Endgame', 'Titanic', 'Star Wars: The Force Awakens', 'B', 20, 'Hard'),
('Entertainment', 'Which streaming service created "Stranger Things"?', 'Netflix', 'Hulu', 'Amazon Prime', 'Disney+', 'A', 15, 'Medium'),
('Entertainment', 'Who directed "Pulp Fiction"?', 'Martin Scorsese', 'Quentin Tarantino', 'Steven Spielberg', 'Christopher Nolan', 'B', 20, 'Hard'),
('Entertainment', 'Which TV show is set in Westeros?', 'The Walking Dead', 'Game of Thrones', 'Breaking Bad', 'The Sopranos', 'B', 15, 'Medium'),
('Entertainment', 'Who played the Joker in "The Dark Knight"?', 'Jack Nicholson', 'Heath Ledger', 'Joaquin Phoenix', 'Jared Leto', 'B', 15, 'Medium'),
('Entertainment', 'Which movie features the song "Let It Go"?', 'Moana', 'Frozen', 'Tangled', 'Encanto', 'B', 10, 'Easy'),
('Entertainment', 'Who is known as the "King of Pop"?', 'Elvis Presley', 'Michael Jackson', 'Prince', 'Madonna', 'B', 10, 'Easy');

-- Insert sample questions - Geography
INSERT INTO questions (category, question_text, option_a, option_b, option_c, option_d, correct_answer, points, difficulty) VALUES
('Geography', 'Which is the longest river in the world?', 'Amazon', 'Nile', 'Mississippi', 'Yangtze', 'B', 15, 'Medium'),
('Geography', 'Which continent is the largest?', 'Africa', 'North America', 'Asia', 'Europe', 'C', 10, 'Easy'),
('Geography', 'What is the smallest continent?', 'Antarctica', 'Australia', 'Europe', 'South America', 'B', 15, 'Medium'),
('Geography', 'Which country has the most natural lakes?', 'Russia', 'Canada', 'United States', 'Finland', 'B', 20, 'Hard'),
('Geography', 'What is the highest mountain in the world?', 'K2', 'Mount Everest', 'Kangchenjunga', 'Lhotse', 'B', 10, 'Easy'),
('Geography', 'Which desert is the largest in the world?', 'Gobi', 'Sahara', 'Arabian', 'Kalahari', 'B', 15, 'Medium'),
('Geography', 'Which country is known as the "Land of a Thousand Lakes"?', 'Norway', 'Sweden', 'Finland', 'Iceland', 'C', 15, 'Medium'),
('Geography', 'What is the capital of Australia?', 'Sydney', 'Melbourne', 'Canberra', 'Perth', 'C', 15, 'Medium'),
('Geography', 'Which ocean is the smallest?', 'Atlantic', 'Indian', 'Arctic', 'Pacific', 'C', 10, 'Easy'),
('Geography', 'What is the longest mountain range in the world?', 'Himalayas', 'Andes', 'Rockies', 'Alps', 'B', 20, 'Hard');

-- Insert test user accounts
INSERT INTO users (username, password, score, level, health) VALUES
('testuser1', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 0, 1, 100), -- password: test123
('testuser2', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 0, 1, 100), -- password: test123
('admin', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 0, 1, 100); -- password: test123

-- Grant permissions (adjust as needed for your MySQL setup)
-- GRANT ALL PRIVILEGES ON quiz_battle_db.* TO 'root'@'localhost';
-- FLUSH PRIVILEGES;
