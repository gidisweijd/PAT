package models;

/**
 * Question class stores question data from database
 * Contains question text, multiple choice options, and correct answer
 */
public class Question {
    private int questionId;
    private String category;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char correctAnswer;
    private int points;
    
    /**
     * Default constructor
     */
    public Question() {
        this.points = 10; // Default points
    }
    
    /**
     * Constructor with all parameters
     * @param questionId Unique question identifier
     * @param category Question category
     * @param questionText The question text
     * @param optionA First option
     * @param optionB Second option
     * @param optionC Third option
     * @param optionD Fourth option
     * @param correctAnswer Correct answer (A, B, C, or D)
     * @param points Points awarded for correct answer
     */
    public Question(int questionId, String category, String questionText, 
                   String optionA, String optionB, String optionC, String optionD, 
                   char correctAnswer, int points) {
        this.questionId = questionId;
        this.category = category;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = Character.toUpperCase(correctAnswer);
        this.points = points;
    }
    
    /**
     * Validates if the provided answer is correct
     * @param answer The answer to validate (A, B, C, or D)
     * @return true if answer is correct, false otherwise
     */
    public boolean validateAnswer(char answer) {
        if (answer == 'A' || answer == 'B' || answer == 'C' || answer == 'D') {
            return Character.toUpperCase(answer) == this.correctAnswer;
        }
        return false;
    }
    
    /**
     * Gets the correct answer option text
     * @return The text of the correct answer option
     */
    public String getCorrectAnswerText() {
        switch (Character.toUpperCase(correctAnswer)) {
            case 'A': return optionA;
            case 'B': return optionB;
            case 'C': return optionC;
            case 'D': return optionD;
            default: return "Invalid answer";
        }
    }
    
    /**
     * Gets option text by letter
     * @param option The option letter (A, B, C, or D)
     * @return The text of the specified option
     */
    public String getOptionText(char option) {
        switch (Character.toUpperCase(option)) {
            case 'A': return optionA;
            case 'B': return optionB;
            case 'C': return optionC;
            case 'D': return optionD;
            default: return "Invalid option";
        }
    }
    
    /**
     * Checks if the question has valid data
     * @return true if question is valid, false otherwise
     */
    public boolean isValid() {
        return questionText != null && !questionText.trim().isEmpty() &&
               optionA != null && !optionA.trim().isEmpty() &&
               optionB != null && !optionB.trim().isEmpty() &&
               optionC != null && !optionC.trim().isEmpty() &&
               optionD != null && !optionD.trim().isEmpty() &&
               (correctAnswer == 'A' || correctAnswer == 'B' || 
                correctAnswer == 'C' || correctAnswer == 'D') &&
               points > 0;
    }
    
    // Getters and Setters
    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    
    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    
    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    
    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    
    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    
    public char getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(char correctAnswer) { 
        this.correctAnswer = Character.toUpperCase(correctAnswer); 
    }
    
    public int getPoints() { return points; }
    public void setPoints(int points) { 
        this.points = Math.max(1, points); 
    }
    
    @Override
    public String toString() {
        return "Question{" +
                "questionId=" + questionId +
                ", category='" + category + '\'' +
                ", questionText='" + questionText + '\'' +
                ", correctAnswer=" + correctAnswer +
                ", points=" + points +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Question question = (Question) obj;
        return questionId == question.questionId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(questionId);
    }
}
