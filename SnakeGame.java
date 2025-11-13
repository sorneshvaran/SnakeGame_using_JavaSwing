import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * Main class to start the game.
 * This class simply creates the game window (GameFrame).
 */
public class SnakeGame {

    public static void main(String[] args) {
        // This ensures that the Swing components are created and updated
        // on the Event Dispatch Thread (EDT), which is the standard
        // and safe way to run a Swing application.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameFrame();
            }
        });
    }
}

class GameFrame extends JFrame {

    GameFrame() {
        GamePanel gamePanel = new GamePanel();
        
        this.add(gamePanel);
        
        this.setTitle("Nokia Snake");
        
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        this.setResizable(false);
        
        this.pack();
        
        this.setVisible(true);
        
        this.setLocationRelativeTo(null);
    }
}

/**
 * The GamePanel class is where all the game logic and drawing happens.
 * It extends JPanel and implements ActionListener to respond to the game timer.
 */
class GamePanel extends JPanel implements ActionListener {

    // --- Game Constants ---
    
    // Set the dimensions of the game window
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    
    // Set the size of each grid unit (snake body part, apple)
    static final int UNIT_SIZE = 25;
    
    // Calculate the total number of units on the game board
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    
    // Set the game speed (delay in milliseconds between game ticks)
    // Lower number = faster game
    static final int DELAY = 100;
    
    // --- Game State Variables ---

    // Arrays to hold the x and y coordinates of all snake body parts
    // We set the max size to GAME_UNITS, as the snake can't be bigger than the screen
    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];
    
    // Initial number of snake body parts
    int bodyParts = 6;
    
    // Number of apples eaten (the score)
    int applesEaten;
    
    // Coordinates for the apple
    int appleX;
    int appleY;
    
    // Current direction of the snake (R=Right, L=Left, U=Up, D=Down)
    char direction = 'R'; // Starts by moving to the right
    
    // Boolean to check if the game is currently running
    boolean running = false;
    
    // Timer to fire game ticks (triggers actionPerformed)
    Timer timer;
    
    // Random object to place apples
    Random random;
    
    // "Nokia" style colors
    final Color BG_COLOR = new Color(143, 170, 155); // A pale green
    final Color SNAKE_COLOR = new Color(48, 56, 49); // Dark grey/green
    final Color APPLE_COLOR = new Color(48, 56, 49); // Same as snake for that classic feel
    final Color GAME_OVER_COLOR = new Color(97, 18, 18); // A dark red
    final Color GRID_COLOR = new Color(133, 160, 145); // Slightly darker green for grid

    /**
     * Constructor for the GamePanel.
     * This is where we set up the panel and start the game.
     */
    GamePanel() {
        random = new Random();
        
        // Set the preferred size of the panel
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        
        // Set the background color
        this.setBackground(BG_COLOR);
        
        // Make the panel "focusable" so it can receive key inputs
        this.setFocusable(true);
        
        // Add our custom KeyAdapter to handle user input
        this.addKeyListener(new MyKeyAdapter());
        
        // Start the game!
        startGame();
    }

    /**
     * Initializes the game state.
     */
    public void startGame() {
        // Stop any existing timer (if we are restarting)
        if (timer != null) {
            timer.stop();
        }
        
        // Reset game variables
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        
        // Reset snake position (e.g., center it)
        int startX = (SCREEN_WIDTH / 2) - (bodyParts / 2) * UNIT_SIZE;
        int startY = SCREEN_HEIGHT / 2;
        for(int i = 0; i < bodyParts; i++) {
            x[i] = startX - (i * UNIT_SIZE);
            y[i] = startY;
        }

        // Place the first apple
        newApple();
        
        // Set the game to running
        running = true;
        
        // Create and start the game loop timer
        timer = new Timer(DELAY, this);
        timer.start();
    }

    /**
     * This method is called by Swing to draw the component.
     * We override it to draw our custom game graphics.
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g); // Calls the parent's paint method (clears the screen)
        draw(g); // Calls our main drawing method
    }

    /**
     * Main drawing method.
     */
    public void draw(Graphics g) {
        if (running) {
            // --- Draw the Grid (for that classic Nokia feel) ---
            g.setColor(GRID_COLOR);
            for (int i = 0; i < SCREEN_WIDTH / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
            }
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }

            // --- Draw the Apple ---
            g.setColor(APPLE_COLOR);
            // Use fillRect for the blocky "Nokia" style
            g.fillRect(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            
            // --- Draw the Snake ---
            g.setColor(SNAKE_COLOR);
            for (int i = 0; i < bodyParts; i++) {
                // The head and body are the same color in the classic game
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }
            
            // --- Draw the Score ---
            g.setColor(SNAKE_COLOR);
            g.setFont(new Font("Monospaced", Font.BOLD, 20));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, 10, g.getFont().getSize() + 5);

        } else {
            // If the game is not running, show the Game Over screen
            gameOver(g);
        }
    }

    /**
     * Generates a new apple at a random position.
     * Ensures the apple does not spawn on the snake.
     */
    public void newApple() {
        boolean appleOnSnake = true;
        while(appleOnSnake) {
            appleOnSnake = false;
            // Get random coordinates within the grid
            appleX = random.nextInt((int) (SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
            appleY = random.nextInt((int) (SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
            
            // Check if the new apple position is on the snake
            for (int i = 0; i < bodyParts; i++) {
                if ((x[i] == appleX) && (y[i] == appleY)) {
                    appleOnSnake = true;
                    break;
                }
            }
        }
    }

    /**
     * Moves the snake one unit in the current direction.
     */
    public void move() {
        // --- Move the body ---
        // Iterate backwards from the tail, moving each part
        // to the position of the part in front of it.
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        // --- Move the head ---
        // Move the head (at index 0) one unit in the current direction.
        switch (direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }

    /**
     * Checks if the snake's head has collided with an apple.
     */
    public void checkApple() {
        // If head x/y is the same as apple x/y
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++; // Increase snake length
            applesEaten++; // Increase score
            newApple(); // Spawn a new apple
        }
    }

    /**
     * Checks for all game-ending collisions.
     */
    public void checkCollisions() {
        // --- Check if head collides with body ---
        // Start loop from 1 (index 0 is the head)
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false; // Game over
            }
        }

        // --- Check if head touches left border ---
        if (x[0] < 0) {
            running = false;
        }
        
        // --- Check if head touches right border ---
        if (x[0] >= SCREEN_WIDTH) {
            running = false;
        }
        
        // --- Check if head touches top border ---
        if (y[0] < 0) {
            running = false;
        }
        
        // --- Check if head touches bottom border ---
        if (y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        // --- If not running, stop the timer ---
        if (!running) {
            timer.stop();
        }
    }

    /**
     * Displays the "Game Over" message.
     */
    public void gameOver(Graphics g) {
        // --- Game Over text ---
        g.setColor(GAME_OVER_COLOR);
        g.setFont(new Font("Monospaced", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        // Center the text
        g.drawString("Game Over", (SCREEN_WIDTH - metrics1.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);

        // --- Final Score text ---
        g.setColor(SNAKE_COLOR);
        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics2.stringWidth("Score: " + applesEaten)) / 2, (SCREEN_HEIGHT / 2) + metrics1.getHeight());
    
        // --- Restart text ---
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Press R to Restart", (SCREEN_WIDTH - metrics3.stringWidth("Press R to Restart")) / 2, (SCREEN_HEIGHT / 2) + metrics1.getHeight() + metrics2.getHeight() + 20);
    }

    /**
     * This method is called by the Timer every 'DELAY' milliseconds.
     * It's the main "game loop".
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        // Repaint the panel after every tick, whether running or not
        // This ensures the "Game Over" screen is drawn
        repaint();
    }

    /**
     * Inner class to handle keyboard input.
     * Extends KeyAdapter for a cleaner implementation.
     */
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            // Handle game controls
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    // Don't allow 180-degree turns
                    if (direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_R:
                    // Handle restart
                    if(!running) {
                        startGame();
                    }
                    break;
            }
        }
    }
}
