package gui;

import models.Player;
import database.DatabaseHelper;
import utils.GameConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * LoginScreen provides authentication interface
 * Includes login and registration functionality
 */
public class LoginScreen extends JPanel implements ActionListener, KeyListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel titleLabel;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel statusLabel;
    private JCheckBox showPasswordCheckBox;
    
    private DatabaseHelper dbHelper;
    private LoginCallback loginCallback;
    
    /**
     * Interface for login callback
     */
    public interface LoginCallback {
        void onLoginSuccess(Player player);
        void onLoginError(String message);
    }
    
    /**
     * Constructor
     * @param callback Login callback interface
     */
    public LoginScreen(LoginCallback callback) {
        this.loginCallback = callback;
        this.dbHelper = DatabaseHelper.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupStyling();
    }
    
    /**
     * Initializes all GUI components
     */
    private void initializeComponents() {
        // Title
        titleLabel = new JLabel("Quiz Battle Game");
        titleLabel.setFont(new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_TITLE));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Username components
        usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(20);
        usernameField.setToolTipText("Enter your username (3-20 characters)");
        
        // Password components
        passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(20);
        passwordField.setToolTipText("Enter your password (6-50 characters)");
        
        // Show password checkbox
        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.setFont(new Font("Arial", Font.PLAIN, GameConstants.FONT_SIZE_SMALL));
        
        // Buttons
        loginButton = new JButton("Login");
        loginButton.setToolTipText("Login to your account (Enter)");
        loginButton.setPreferredSize(new Dimension(100, 30));
        
        registerButton = new JButton("Register");
        registerButton.setToolTipText("Create a new account");
        registerButton.setPreferredSize(new Dimension(100, 30));
        
        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, GameConstants.FONT_SIZE_SMALL));
    }
    
    /**
     * Sets up the layout using GridBagLayout
     */
    private void setupLayout() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);
        
        // Username
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(usernameLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(passwordLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        add(passwordField, gbc);
        
        // Show password checkbox
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        add(showPasswordCheckBox, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        add(loginButton, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        add(registerButton, gbc);
        
        // Status label
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(statusLabel, gbc);
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        showPasswordCheckBox.addActionListener(this);
        
        usernameField.addKeyListener(this);
        passwordField.addKeyListener(this);
        
        // Set default button (will be set when component is added to window)
        // getRootPane().setDefaultButton(loginButton);
    }
    
    /**
     * Sets up component styling
     */
    private void setupStyling() {
        // Set button colors
        loginButton.setBackground(new Color(46, 134, 171)); // Primary color
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        
        registerButton.setBackground(new Color(162, 59, 114)); // Secondary color
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        
        // Set field borders
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Set fonts
        Font fieldFont = new Font("Arial", Font.PLAIN, GameConstants.FONT_SIZE_MEDIUM);
        usernameField.setFont(fieldFont);
        passwordField.setFont(fieldFont);
        
        Font labelFont = new Font("Arial", Font.BOLD, GameConstants.FONT_SIZE_MEDIUM);
        usernameLabel.setFont(labelFont);
        passwordLabel.setFont(labelFont);
    }
    
    /**
     * Handles action events
     * @param e Action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            handleLogin();
        } else if (e.getSource() == registerButton) {
            handleRegister();
        } else if (e.getSource() == showPasswordCheckBox) {
            togglePasswordVisibility();
        }
    }
    
    /**
     * Handles key events
     * @param e Key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            handleLogin();
        } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            clearFields();
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    /**
     * Handles login process
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (!validateCredentials(username, password)) {
            return;
        }
        
        // Disable buttons during authentication
        setButtonsEnabled(false);
        showStatus("Logging in...", Color.BLUE);
        
        // Perform authentication in a separate thread to prevent UI freezing
        SwingWorker<Player, Void> worker = new SwingWorker<Player, Void>() {
            @Override
            protected Player doInBackground() throws Exception {
                System.out.println("Attempting login for user: " + username);
                Player player = dbHelper.authenticate(username, password);
                System.out.println("Login result: " + (player != null ? "SUCCESS" : "FAILED"));
                return player;
            }
            
            @Override
            protected void done() {
                try {
                    Player player = get();
                    if (player != null) {
                        System.out.println("Login successful, calling callback...");
                        showStatus(GameConstants.SUCCESS_LOGIN, Color.GREEN);
                        if (loginCallback != null) {
                            System.out.println("Calling onLoginSuccess callback");
                            loginCallback.onLoginSuccess(player);
                        } else {
                            System.out.println("ERROR: loginCallback is null!");
                        }
                    } else {
                        showStatus(GameConstants.ERROR_INVALID_CREDENTIALS, Color.RED);
                        if (loginCallback != null) {
                            loginCallback.onLoginError(GameConstants.ERROR_INVALID_CREDENTIALS);
                        }
                    }
                } catch (Exception e) {
                    showStatus(GameConstants.ERROR_DATABASE_CONNECTION, Color.RED);
                    if (loginCallback != null) {
                        loginCallback.onLoginError(GameConstants.ERROR_DATABASE_CONNECTION);
                    }
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Handles registration process
     */
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (!validateCredentials(username, password)) {
            return;
        }
        
        // Disable buttons during registration
        setButtonsEnabled(false);
        showStatus("Registering...", Color.BLUE);
        
        // Perform registration in a separate thread
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return dbHelper.registerUser(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        showStatus(GameConstants.SUCCESS_REGISTRATION, Color.GREEN);
                        clearFields();
                    } else {
                        showStatus(GameConstants.ERROR_USERNAME_EXISTS, Color.RED);
                    }
                } catch (Exception e) {
                    showStatus(GameConstants.ERROR_DATABASE_CONNECTION, Color.RED);
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Toggles password visibility
     */
    private void togglePasswordVisibility() {
        if (showPasswordCheckBox.isSelected()) {
            passwordField.setEchoChar((char) 0); // Show password
        } else {
            passwordField.setEchoChar('*'); // Hide password
        }
    }
    
    /**
     * Validates user credentials
     * @param username The username
     * @param password The password
     * @return true if credentials are valid
     */
    private boolean validateCredentials(String username, String password) {
        if (username.isEmpty()) {
            showStatus("Please enter a username", Color.RED);
            usernameField.requestFocus();
            return false;
        }
        
        if (username.length() < GameConstants.MIN_USERNAME_LENGTH || 
            username.length() > GameConstants.MAX_USERNAME_LENGTH) {
            showStatus("Username must be between " + GameConstants.MIN_USERNAME_LENGTH + 
                      " and " + GameConstants.MAX_USERNAME_LENGTH + " characters", Color.RED);
            usernameField.requestFocus();
            return false;
        }
        
        if (password.isEmpty()) {
            showStatus("Please enter a password", Color.RED);
            passwordField.requestFocus();
            return false;
        }
        
        if (password.length() < GameConstants.MIN_PASSWORD_LENGTH || 
            password.length() > GameConstants.MAX_PASSWORD_LENGTH) {
            showStatus("Password must be between " + GameConstants.MIN_PASSWORD_LENGTH + 
                      " and " + GameConstants.MAX_PASSWORD_LENGTH + " characters", Color.RED);
            passwordField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Shows status message
     * @param message The message to show
     * @param color The color of the message
     */
    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
        
        // Clear status after 3 seconds
        Timer timer = new Timer(3000, e -> statusLabel.setText(" "));
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Shows error message
     * @param message The error message
     */
    public void showErrorMessage(String message) {
        showStatus(message, Color.RED);
    }
    
    /**
     * Enables or disables buttons
     * @param enabled Whether buttons should be enabled
     */
    private void setButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
    }
    
    /**
     * Clears all input fields
     */
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        showPasswordCheckBox.setSelected(false);
        passwordField.setEchoChar('*');
        usernameField.requestFocus();
    }
    
    /**
     * Sets focus to username field
     */
    public void focusUsernameField() {
        usernameField.requestFocus();
    }
}
