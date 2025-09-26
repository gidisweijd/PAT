import database.DatabaseHelper;
import models.Player;

public class LoginTest {
    public static void main(String[] args) {
        DatabaseHelper dbHelper = DatabaseHelper.getInstance();
        
        System.out.println("Testing login with testuser1/test123...");
        Player player = dbHelper.authenticate("testuser1", "test123");
        
        if (player != null) {
            System.out.println("Login successful!");
            System.out.println("Player: " + player.getUsername());
            System.out.println("Score: " + player.getScore());
            System.out.println("Level: " + player.getLevel());
            System.out.println("Health: " + player.getHealth());
        } else {
            System.out.println("Login failed!");
        }
        
        System.out.println("\nTesting login with wrong password...");
        Player player2 = dbHelper.authenticate("testuser1", "wrongpassword");
        
        if (player2 != null) {
            System.out.println("Login successful (unexpected)!");
        } else {
            System.out.println("Login failed (expected)!");
        }
    }
}
