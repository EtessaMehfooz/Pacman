import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;

import javax.sound.sampled.*;

class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int boardWidth = 700;
    int boardHeight = 700;

    int birdX = boardWidth / 8;
    int birdY = boardHeight / 2;

    int birdWidth = 24;
    int birdHeight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 20;
    int pipeHeight = 410;

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;

        Pipe(Image img) {
            this.img = img;
        }
    }

    Bird bird;
    int velocityY = 0;
    int velocityX = -3;
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameLoop;
    Timer placePipesTimer;
    boolean gameOver = false;
    double score = 0;

    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    JButton startButton;
    JButton stopButton;
    JButton aboutButton;

    Clip backgroundMusic;

    FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        setLayout(null);
        addKeyListener(this);

        backgroundImg = new ImageIcon(getClass().getResource("./10.png")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./objectfor6.png")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("./top.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./bottom.png")).getImage();
        bird = new Bird(birdImg);
        pipes = new ArrayList<>();

        startButton = new JButton("Start");
        startButton.setFont(new Font("Arial", Font.BOLD, 24));
        startButton.setBounds(200, 260, 200, 50);
        startButton.setIcon(new ImageIcon(getClass().getResource("./start.png")));
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        add(startButton);

        stopButton = new JButton("RESTART");
        stopButton.setFont(new Font("Arial", Font.BOLD, 24));
        stopButton.setBounds(boardWidth / 2 + 90, 10, 200, 50);
        stopButton.setIcon(new ImageIcon(getClass().getResource("./resume.png")));
        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopGame();
            }
        });
        stopButton.setVisible(false);
        add(stopButton);

        aboutButton = new JButton("About");
        aboutButton.setFont(new Font("Arial", Font.BOLD, 24));
        aboutButton.setBounds(200, 200, 200, 50);
        //aboutButton.setIcon(new ImageIcon(getClass().getResource("./about.png")));
        aboutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(FlappyBird.this,
                        "<html>This is Flappy Bird.<br>Use the SPACE key to make the bird fly.<br>Avoid the pipes to score points.</html>",
                        "About Flappy Bird",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        add(aboutButton);

        try {
            backgroundMusic = AudioSystem.getClip();
            AudioInputStream ais = AudioSystem.getAudioInputStream(new File("D:/SecondSemester/OBJECT_ORIENTED/ENDSEM/FlappyBird/game-music-loop-6-144641.wav"));
            backgroundMusic.open(ais);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void startGame() {
        gameOver = false;
        score = 0;
        bird.y = birdY;
        velocityY = 0;
        pipes.clear();

        startButton.setVisible(false);
        stopButton.setVisible(true);
        aboutButton.setVisible(false);
        requestFocusInWindow();

        placePipesTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
        placePipesTimer.start();

        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();

        backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private void stopGame() {
        placePipesTimer.stop();
        gameLoop.stop();
        gameOver = true;
        stopButton.setVisible(false);
        startButton.setVisible(true);
        aboutButton.setVisible(true);

        backgroundMusic.stop();
    }

    public void placePipes() {
        int randomPipeY = (int) (pipeY - pipeHeight / 4 - Math.random() * (pipeHeight));
        int OpeningSpace = boardHeight / 4;

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + OpeningSpace;
        pipes.add(bottomPipe);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipeHeight, null);
        }
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if (gameOver) {
            g.drawString("GAME OVER : " + String.valueOf((int) score), 10, 35);
        } else {
            g.drawString(String.valueOf((int) score), 10, 35);
        }
    }

    public void move() {
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0);

        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

            if (collision(bird, pipe)) {
                gameOver = true;
            }
            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score += 0.5;
            }
        }
        if (bird.y > boardHeight) {
            gameOver = true;
        }
    }

    public boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width && a.x + a.width > b.x && a.y < b.y + b.height && a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            placePipesTimer.stop();
            gameLoop.stop();
            backgroundMusic.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -9;

            if (gameOver) {
                bird.y = birdY;
                velocityY = 0;
                pipes.clear();
                score = 0;
                gameOver = false;
                gameLoop.start();
                placePipesTimer.start();
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}



class MazeGame extends JPanel {
    private final int WIDTH = 600;
    private final int HEIGHT = 600;
    private int level = 1;

    private int MAZE_SIZE = 5;
    private int CELL_SIZE = WIDTH / MAZE_SIZE;

    private int playerX = 0;
    private int playerY = 0;

    private int destinationX = MAZE_SIZE - 1;
    private int destinationY = MAZE_SIZE - 1;

    private boolean[][] maze;

    private BufferedImage backgroundImg;
    private BufferedImage playerImg;
    private BufferedImage destinationImg;

    private JButton startButton;
    private JButton stopButton;
    private JButton aboutButton;

    private boolean gameRunning = false;
    private Clip backgroundMusic;

    public MazeGame() {
        setLayout(null);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        loadImages();
        generateMaze();

        startButton = new JButton("Start");
        startButton.setFont(new Font("Arial", Font.BOLD, 24));
        startButton.setBounds(200 , 260 , 200, 50);
        startButton.setIcon(new ImageIcon(getClass().getResource("./start.png")));
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        add(startButton);

        stopButton = new JButton("STOP");
        stopButton.setFont(new Font("Arial", Font.BOLD, 24));
        stopButton.setBounds(WIDTH / 2 + 130, 0, 200, 50);
        stopButton.setIcon(new ImageIcon(getClass().getResource("./stop.png")));
        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopGame();
            }
        });
        stopButton.setVisible(false);
        add(stopButton);

        aboutButton = new JButton("About");
        aboutButton.setFont(new Font("Arial", Font.BOLD, 24));
        aboutButton.setBounds(200, 200, 200, 50);
        aboutButton.setIcon(new ImageIcon(getClass().getResource("./about.png")));
        aboutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(MazeGame.this,
                        "<html>This is Maze Game.<br>Use the ARROW keys to move the player.<br>Reach the destination to level up.</html>",
                        "About Maze Game",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        add(aboutButton);

        addKeyListener(new MyKeyListener());
        setFocusable(true);

        try {
            backgroundMusic = AudioSystem.getClip();
            AudioInputStream ais = AudioSystem.getAudioInputStream(new File("D:/SecondSemester/OBJECT_ORIENTED/ENDSEM/FlappyBird/wrong-place-129242.wav"));
            backgroundMusic.open(ais);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadImages() {
        try {
            backgroundImg = ImageIO.read(new File("D:/SecondSemester/OBJECT_ORIENTED/ENDSEM/FlappyBird/5.png"));
            playerImg = ImageIO.read(new File("D:/SecondSemester/OBJECT_ORIENTED/ENDSEM/FlappyBird/Hurt.png"));
            destinationImg = ImageIO.read(new File("D:/SecondSemester/OBJECT_ORIENTED/ENDSEM/FlappyBird/Flame.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void generateMaze() {
        switch (level) {
            case 1:
                MAZE_SIZE = 5;
                break;
            case 2:
                MAZE_SIZE = 8;
                break;
            case 3:
                MAZE_SIZE = 10;
                break;
            case 4:
                MAZE_SIZE = 12;
                break;
            case 5:
                MAZE_SIZE = 15;
                break;
            case 6:
                MAZE_SIZE = 18;
                break;
            default:
                return; // No more levels
        }
        CELL_SIZE = WIDTH / MAZE_SIZE;
        maze = new boolean[MAZE_SIZE][MAZE_SIZE];

        // Generate maze with random obstacles
        for (int i = 0; i < MAZE_SIZE; i++) {
            for (int j = 0; j < MAZE_SIZE; j++) {
                maze[i][j] = Math.random() < 0.7; // 70% chance of a cell being open
            }
        }

        // Ensure entrance and exit are open
        maze[0][0] = true;
        destinationX = MAZE_SIZE - 1;
        destinationY = MAZE_SIZE - 1;
        maze[destinationY][destinationX] = true;

        // Clear a small area around the starting position
        int clearRadius = 1; // Adjust this radius as needed
        for (int i = Math.max(0, 0 - clearRadius); i <= Math.min(MAZE_SIZE - 1, 0 + clearRadius); i++) {
            for (int j = Math.max(0, 0 - clearRadius); j <= Math.min(MAZE_SIZE - 1, 0 + clearRadius); j++) {
                maze[i][j] = true;
            }
        }

        // Reset player position to starting position
        playerX = 0;
        playerY = 0;
    }

    private void startGame() {
        gameRunning = true;
        startButton.setVisible(false);
        stopButton.setVisible(true);
        aboutButton.setVisible(false);
        requestFocusInWindow();
        repaint();

        backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private void stopGame() {
        gameRunning = false;
        stopButton.setVisible(false);
        startButton.setVisible(true);
        aboutButton.setVisible(true);

        backgroundMusic.stop();
    }

    private class MyKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (!gameRunning) return;

            int keyCode = e.getKeyCode();
            switch (keyCode) {
                case KeyEvent.VK_UP:
                    if (playerY > 0 && maze[playerY - 1][playerX]) {
                        playerY--;
                    } else {
                        // Wrap around to the bottom side
                        playerY = MAZE_SIZE - 1;
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (playerY < MAZE_SIZE - 1 && maze[playerY + 1][playerX]) {
                        playerY++;
                    } else {
                        // Wrap around to the top side
                        playerY = 0;
                    }
                    break;
                case KeyEvent.VK_LEFT:
                    if (playerX > 0 && maze[playerY][playerX - 1]) {
                        playerX--;
                    } else {
                        // Wrap around to the right side
                        playerX = MAZE_SIZE - 1;
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (playerX < MAZE_SIZE - 1 && maze[playerY][playerX + 1]) {
                        playerX++;
                    } else {
                        // Wrap around to the left side
                        playerX = 0;
                    }
                    break;
            }

            if (playerX == destinationX && playerY == destinationY) {
                if (level < 6) {
                    JOptionPane.showMessageDialog(MazeGame.this, "Congratulations! You reached the destination!");
                    level++;
                    generateMaze();
                } else {
                    JOptionPane.showMessageDialog(MazeGame.this, "Congratulations! You completed all levels!");
                    System.exit(0);
                }
            }

            repaint(); // Update the screen
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw background image
        g.drawImage(backgroundImg, 0, 0, WIDTH, HEIGHT, null);

        // Draw maze
        for (int i = 0; i < MAZE_SIZE; i++) {
            for (int j = 0; j < MAZE_SIZE; j++) {
                if (!maze[i][j]) {
                    g.setColor(Color.getHSBColor(0.6f, 0.8f, 0.8f));
                    g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // Draw destination
        g.drawImage(destinationImg, destinationX * CELL_SIZE, destinationY * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);

        // Draw player
        g.drawImage(playerImg, playerX * CELL_SIZE, playerY * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);
    }
}

public class App extends JFrame {
    public App() {
        setTitle("Game Collection");
        setSize(620, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        FlappyBird flappyBirdGame = new FlappyBird();
        MazeGame mazeGame = new MazeGame();

        tabbedPane.addTab("Flappy Bird", flappyBirdGame);
        tabbedPane.addTab("Maze Game", mazeGame);

        add(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new App().setVisible(true);
            }
        });
    }
}
