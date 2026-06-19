import java.io.*;
import java.util.*;

public class TreasureHunt3 {
    private static final int GRID_SIZE = 7;
    private static char[][] grid = new char[GRID_SIZE][GRID_SIZE];
    private static char[][] visibleGrid = new char[GRID_SIZE][GRID_SIZE];
    private static int playerX = 0, playerY = 0;
    private static boolean gameWon = false;
    private static int score = 0;
    private static int hintCounter = 0;
    private static int invalidMoveCounter = 0;
    private static List<int[]> obstacles = new ArrayList<>();

    public static void main(String[] args) {
        initializeGrid();
        createQuestionsFile();
        try {
            System.out.println("\n\033[1m      ====================================      \033[0m");
            System.out.println("\033[1m        WELCOME TO THE TREASURE HUNT GAME!        \033[0m");
            System.out.println("\033[1m       =====================================        \033[0m\n");

            System.out.println("\033[1m\nGAME RULES:\033[0m");
            System.out.println("------------------------------------");
            System.out.println("1. Navigate the enchanted grid using W (up), A (left), S (down), and D (right).");
            System.out.println("2. Avoid traps (obstacles) marked on the grid.");
            System.out.println("3. Answer questions correctly to earn hints for treasure location.");
            System.out.println("4. Type 'Q' to quit the game at any time.");
            System.out.println("5. 3 consecutive invalid moves will require you to solve questions to continue.");
            System.out.println("------------------------------------\n");

            Scanner sc = new Scanner(System.in);
            while (true) {
                printVisibleGrid();
                System.out.println("\033[1mMove using W (up), A (left), S (down), D (right) or type 'Q' to quit:\033[0m");
                String input = sc.nextLine().trim().toUpperCase();

                if (input.isEmpty()) {
                    System.out.println("\033[1mInvalid input. Please enter a command.\033[0m");
                    continue;
                }

                char move = input.charAt(0);

                if (move == 'Q') {
                    System.out.println("\033[1mThanks for playing! Your final score: " + score + "\033[0m");
                    break;
                }

                if (move == 'H') {
                    if (hintCounter < 3) {
                        System.out.println("\033[1mYou need to answer 3 questions correctly to get a hint.\033[0m");
                        if (!solveThreeQuestions()) {
                            System.out.println("\033[1mGame Over. You failed to answer correctly.\033[0m");
                            break;
                        }
                        hintCounter = 0;
                    } else {
                        System.out.println("\033[1mHere's a hint: The treasure is near " + getHint() + "\033[0m");
                        hintCounter = 0;
                    }
                    continue; // Skip directly to the next iteration after hint processing
                }

                if (makeMove(move)) {
                    invalidMoveCounter = 0; // Reset invalid move counter on valid move
                    System.out.println("\033[1mYou moved successfully.\033[0m");
                    if (grid[playerX][playerY] == 'T') {
                        System.out.println("\033[1mCongratulations! You found the treasure! 🎉 🏆\033[0m");
                        gameWon = true;
                        break;
                    } else if (grid[playerX][playerY] == 'O') {
                        System.out.println("\033[1mOh no! You hit an obstacle! Back to start.\033[0m");
                        resetPlayerPosition();
                    } else {
                        System.out.println("\033[1mKeep moving!\033[0m");
                    }
                } else {
                    invalidMoveCounter++;
                    System.out.println("\033[1mInvalid move. Try again.\033[0m");

                    if (invalidMoveCounter == 3) {
                        System.out.println("\033[1mYou have made 3 invalid moves consecutively. Solve 3 questions to continue.\033[0m");
                        if (!solveThreeQuestions()) {
                            System.out.println("\033[1mGame Over. You failed to answer correctly.\033[0m");
                            break;
                        }
                        invalidMoveCounter = 0; // Reset after solving questions
                    }
                }
            }
            System.out.println("\033[1mGame Over. Your final score: " + score + "\033[0m");
        } catch (Exception e) {
            System.out.println("\033[1mAn error occurred: \033[0m" + e.getMessage());
        }
    }

    private static void initializeGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            Arrays.fill(grid[i], '-');
            Arrays.fill(visibleGrid[i], '-');
        }
        grid[0][0] = 'P';
        visibleGrid[0][0] = 'P';
        grid[GRID_SIZE - 1][GRID_SIZE - 1] = 'T';
        addObstacles();
    }

    private static void addObstacles() {
        Random rand = new Random();
        for (int i = 0; i < GRID_SIZE; i++) {
            int x = rand.nextInt(GRID_SIZE);
            int y = rand.nextInt(GRID_SIZE);
            if ((x == 0 && y == 0) || (x == GRID_SIZE - 1 && y == GRID_SIZE - 1)) {
                continue;
            }
            grid[x][y] = 'O';
            obstacles.add(new int[]{x, y});
        }
    }

    private static void printVisibleGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (visibleGrid[i][j] == 'P') {
                    System.out.print("\uD83D\uDEB6 "); // Player emoji
                } else if (visibleGrid[i][j] == 'T' && gameWon) {
                    System.out.print("\uD83C\uDF1F\uD83C\uDF20\uD83C\uDF1F "); // Treasure with stars emoji
                } else if (visibleGrid[i][j] == 'T') {
                    System.out.print("\uD83C\uDF20 "); // Hidden treasure hint emoji
                } else {
                    System.out.print(visibleGrid[i][j] + " ");
                }
            }
            System.out.println();
        }
    }

    private static boolean makeMove(char move) {
        int newX = playerX, newY = playerY;
        switch (move) {
            case 'W': newX--; break;
            case 'A': newY--; break;
            case 'S': newX++; break;
            case 'D': newY++; break;
            default: return false;
        }
        if (isValidMove(newX, newY)) {
            visibleGrid[playerX][playerY] = '-';
            grid[playerX][playerY] = '-';
            playerX = newX;
            playerY = newY;
            visibleGrid[playerX][playerY] = 'P';

            if (grid[playerX][playerY] == 'O') {
                visibleGrid[playerX][playerY] = 'O';
            }

            if (grid[playerX][playerY] == 'T') {
                visibleGrid[playerX][playerY] = 'T';
                printVisibleGrid(); // Show the grid with the treasure emoji
                System.out.println("\033[1mCongratulations! You found the treasure! 🎉 🏆\033[0m");
                gameWon = true;
                return true; // Game ends after finding the treasure
            }

            return true;
        }
        return false;
    }

    private static boolean isValidMove(int x, int y) {
        return x >= 0 && x < GRID_SIZE && y >= 0 && y < GRID_SIZE;
    }


    private static boolean solveThreeQuestions() throws IOException {
        List<String[]> questions = loadQuestions();
        Random rand = new Random();
        int correctAnswers = 0;
        for (int i = 0; i < 3; i++) {
            String[] selectedQuestion = questions.get(rand.nextInt(questions.size()));
            System.out.println("\033[1mQuestion: \033[0m" + selectedQuestion[0]);
            System.out.println("\033[1mOptions: \033[0m" + selectedQuestion[1]);
            System.out.print("\033[1mYour answer: \033[0m");

            Scanner sc = new Scanner(System.in);
            String answer = sc.nextLine().trim();
            if (answer.equalsIgnoreCase(selectedQuestion[2])) {
                System.out.println("\033[1mCorrect!\033[0m");
                correctAnswers++;
                score += 10;
            } else {
                System.out.println("\033[1mWrong answer!\033[0m");
                score -= 5;
            }
        }
        return correctAnswers == 3;
    }

    private static List<String[]> loadQuestions() throws IOException {
        List<String[]> questions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("questions.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    questions.add(parts);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("\033[1mQuestions file not found! Ensure 'questions.txt' exists in the same directory.\033[0m");
            throw e;
        }
        return questions;
    }

    private static String getHint() {
        if (playerX < GRID_SIZE / 2 && playerY < GRID_SIZE / 2) return "top-left";
        if (playerX < GRID_SIZE / 2 && playerY >= GRID_SIZE / 2) return "top-right";
        if (playerX >= GRID_SIZE / 2 && playerY < GRID_SIZE / 2) return "bottom-left";
        return "bottom-right";
    }

    private static void resetPlayerPosition() {
        visibleGrid[playerX][playerY] = '-';
        grid[playerX][playerY] = '-';
        playerX = 0;
        playerY = 0;
        visibleGrid[playerX][playerY] = 'P';
        grid[playerX][playerY] = 'P';
    }

    private static void createQuestionsFile() {
        String[] questions = {
                "What is the size of int in Java?|a) 2 bytes b) 4 bytes c) 8 bytes d) 1 byte|b",
                "What is JVM?|a) Java Virtual Machine b) Java Visual Machine c) Java Variable Model d) Java Virtual Method|a",
                "Which company developed Java?|a) Microsoft b) Apple c) Sun Microsystems d) Google|c",
                "What is the default value of a boolean in Java?|a) true b) false c) 0 d) null|b",
                "What is the size of int in Java?|a) 2 bytes b) 4 bytes c) 8 bytes d) 1 byte|b",
                "What is JVM?|a) Java Virtual Machine b) Java Visual Machine c) Java Variable Model d) Java Virtual Method|a",
                "Which company developed Java?|a) Microsoft b) Apple c) Sun Microsystems d) Google|c",
                "What is the default value of a boolean in Java?|a) true b) false c) 0 d) null|b",
                "What is inheritance in Java?|a) Reusing existing classes b) Creating new classes c) Overloading methods d) Writing functions|a",
                "Which keyword is used to create a subclass?|a) sub b) extends c) implements d) inherit|b",
                "What is polymorphism in Java?|a) One interface many methods b) One class many methods c) Inheritance d) Overloading|a",
                "Which method is called when an object is created?|a) finalize b) constructor c) main d) static|b",
                "What is encapsulation?|a) Binding data and methods b) Hiding implementation details c) Both a and b d) None|c",
                "Which package contains the Random class?|a) java.util b) java.io c) java.lang d) java.net|a",
                "What is the default value of a local variable?|a) null b) 0 c) undefined d) Compiler Error|d",
                "Which of these is a checked exception?|a) IOException b) NullPointerException c) ArrayIndexOutOfBoundsException d) ArithmeticException|a",
                "What is the size of long in Java?|a) 4 bytes b) 8 bytes c) 16 bytes d) 2 bytes|b",
                "Which keyword is used to import a package in Java?|a) package b) import c) include d) use|b",
                "Which interface provides ability to store objects as key-value pairs?|a) List b) Set c) Map d) Collection|c",
                "What does the hashCode() method do?|a) Returns the hash value b) Compares objects c) Sorts objects d) None of the above|a",
                "What is the superclass of all classes?|a) Object b) Class c) Super d) Base|a",
                "Which operator is used to test for nullity?|a) == b) != c) instanceof d) None of the above|a",
                "What is the use of the keyword 'super' in Java?|a) To call parent class constructor b) To access parent class members c) Both a and b d) None|c",
                "Which method is used to start a thread in Java?|a) run() b) start() c) execute() d) begin()|b",
                "What does the 'final' keyword mean when applied to a variable?|a) Variable cannot be changed b) Variable can be changed c) Variable must be static d) None|a",
                "Which loop is guaranteed to execute at least once?|a) for b) while c) do-while d) None|c",
                "What is the keyword used to define an abstract class?|a) abstract b) final c) static d) interface|a",
                "Which exception is thrown when dividing by zero?|a) IOException b) ArithmeticException c) NullPointerException d) IllegalArgumentException|b",
                "What is method overloading?|a) Same method name different parameters b) Same method name same parameters c) Different method name different parameters d) None|a",
                "Which keyword is used to break a loop in Java?|a) break b) stop c) exit d) terminate|a",
                "What is the output of 3 + 2 * 2?|a) 7 b) 10 c) 8 d) None|a",
                "Which collection does not allow duplicate elements?|a) List b) Set c) Map d) Queue|b",
                "What is garbage collection in Java?|a) Reclaiming unused memory b) Collecting data c) Removing exceptions d) None|a",
                "What is inheritance in Java?|a) Reusing existing classes b) Creating new classes c) Overloading methods d) Writing functions|a"
        };

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("questions.txt"))) {
            for (String question : questions) {
                bw.write(question);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("\033[1mFailed to create questions file: \033[0m" + e.getMessage());
        }
    }
}
