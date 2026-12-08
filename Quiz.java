/*
The name of the source file: Quiz.java
Student Name: Chan Yat Lok
Course: ITP4713
Class: GSD1A
Student Number: 250589406
*/

import java.io.*;
import java.util.*;
import java.util.regex.*;

// Main class to run the quiz
public class Quiz {
    private static ArrayList<Question> allQuestions = new ArrayList<>();
    // ArrayList is flexible and inside <> is type
    private static Scanner scanner = new Scanner(System.in);
    /* Private static only for other classes won't accidentally call scanner.close() static beacause of before static main()
    static method can only access static variables
    */

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java Quiz <filename>");
            System.exit(1);//catch all failures and exit
        }//user needs to type the wanted txt file name

        String filename = args[0];

        // Load MC questions from file
        if (!loadMCQuestions(filename)) {
            System.out.println("Failed to load questions from " + filename);
            System.exit(1);
        }

        System.out.println(allQuestions.size() + " M.C. Questions successfully loaded :-)");

        boolean playing = true;

        while (playing) {
            // Ask user what kind of quiz they want
            int quizType = getValidatedInput(
                "What kind of Quiz you want to play (1: Math, 2: M.C.)? ",
                1, 2
            );

            ArrayList<Question> quizQuestions;

            if (quizType == 1) {
                // Math quiz
                int numQuestions = getValidatedInput(
                    "How many question you want to answer (1 - 100)? ",
                    1, 100
                );
                quizQuestions = generateMathQuestions(numQuestions);
            } else {
                // MC quiz - use all loaded questions
                quizQuestions = new ArrayList<>(allQuestions);
            }

            // Play the quiz
            playQuiz(quizQuestions);

            // Ask if user wants to re-quiz
            int reQuiz = getValidatedInput(
                "Do you want to re-quiz (1: Yes, 2: No)? ",
                1, 2
            );

            if (reQuiz == 2) {
                playing = false;
            }
        }

        System.out.println("\nBye! Have a nice day!");
        scanner.close();
    }

    private static boolean loadMCQuestions(String filename) {
        System.out.println("loading " + filename + "...");

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int expectedQuestions = 0;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                if (lineNumber == 1) {
                    // First line should contain number of questions
                    try {
                        expectedQuestions = Integer.parseInt(line.trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: First line must be a number");
                        return false;
                        // Get out of the while loop
                    }
                } else {
                    // Parse question line
                    String[] parts = line.split("\\|");

                    // Validate line format
                    if (parts.length < 3) {
                        System.out.println("Warning: Skipping invalid line " + lineNumber +
                                         " (too few parts): " + line);
                        continue;
                    }

                    String questionText = parts[0];
                    ArrayList<Choice> choices = new ArrayList<>();
                    int correctChoiceIndex = -1;

                    // Parse choices
                    for (int i = 1; i < parts.length; i++) {
                        String choiceText = parts[i];
                        boolean isCorrect = false;

                        // Check if choice ends with *
                        if (choiceText.endsWith("*")) {
                            if (correctChoiceIndex != -1) {
                                System.out.println("Warning: Skipping line " + lineNumber +
                                                 " (multiple correct answers)");
                                break;
                            }
                            choiceText = choiceText.substring(0, choiceText.length() - 1);//remove *
                            isCorrect = true;
                            correctChoiceIndex = i - 1;
                        }

                        choices.add(new Choice(choiceText, isCorrect));
                    }

                    // Validate that we found exactly one correct answer
                    if (correctChoiceIndex == -1) {
                        System.out.println("Warning: Skipping line " + lineNumber +
                                         " (no correct answer marked)");
                        continue;
                    }

                    // Create and add the question
                    MultipleChoiceQuestion mcq = new MultipleChoiceQuestion(
                        questionText, choices, correctChoiceIndex
                    );
                    allQuestions.add(mcq);
                }
            }

            // Check if we loaded the expected number of questions
            if (allQuestions.size() != expectedQuestions) {
                System.out.println("Warning: Expected " + expectedQuestions +
                                 " questions, loaded " + allQuestions.size());
            }

            return allQuestions.size() > 0;

        } catch (FileNotFoundException e) {
            System.out.println("Error: File not found - " + filename);
            return false;
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return false;
        }
    }

    private static ArrayList<Question> generateMathQuestions(int numQuestions) {
        ArrayList<Question> mathQuestions = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < numQuestions; i++) {
            int operation = random.nextInt(4); // 0-3 for 4 operations

            switch (operation) {
                case 0:
                    mathQuestions.add(AdditionQuestion.generateRandom());
                    break;
                case 1:
                    mathQuestions.add(SubtractionQuestion.generateRandom());
                    break;
                case 2:
                    mathQuestions.add(MultiplicationQuestion.generateRandom());
                    break;
                case 3:
                    mathQuestions.add(DivisionQuestion.generateRandom());
                    break;
            }
        }

        return mathQuestions;
    }

    private static void playQuiz(ArrayList<Question> questions) {
        System.out.println();

        // Ask all questions
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            q.reset(); // Reset before asking
            System.out.println("Q" + (i + 1) + ". " + q.getQuestionText());
            q.askForAnswer(scanner);
            System.out.println();
        }

        System.out.println("End");
        System.out.println("-------------------------------------------------");

        // Display results and calculate marks
        double totalMarks = 0;
        double marksPerQuestion = 100.0 / questions.size();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            boolean isCorrect = q.isCorrect();
            double questionMark = isCorrect ? marksPerQuestion : 0;// correct show marks divided before, incorrect shows 0
            totalMarks += questionMark;

            System.out.println("Q" + (i + 1) + ". " + q.getQuestionText());//show questions again

            // For MC questions, show choices if applicable
            if (q instanceof MultipleChoiceQuestion) {
                System.out.println(((MultipleChoiceQuestion) q).getChoicesFormatted());
            }

            System.out.println("Your answer: " + q.getUserAnswer());

            if (isCorrect) {
                System.out.println("[correct] - " + marksPerQuestion + " marks");
            } else {
                System.out.println("[incorrect] - 0 mark");
                System.out.println("The correct answer is " + q.getCorrectAnswer());
            }
            System.out.println();
        }

        System.out.println("Your mark is " + String.format("%.1f", totalMarks));
        System.out.println("-------------------------------------------------\n");
    }

    private static int getValidatedInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int input = Integer.parseInt(scanner.nextLine().trim());
                if (input >= min && input <= max) {
                    return input;
                } else {
                    System.out.println("Please enter a number between " + min + " and " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}

// Abstract base class for all questions
abstract class Question {
    protected String questionText;
    protected String userAnswer;

    public Question(String questionText) {
        this.questionText = questionText;
    }

    public abstract void askForAnswer(Scanner scanner);
    public abstract boolean isCorrect();
    public abstract String getCorrectAnswer();
    public abstract void reset();

    public String getQuestionText() {
        return questionText;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    protected void setUserAnswer(String answer) {
        this.userAnswer = answer;
    }
}

// Choice class for Multiple Choice Questions
class Choice {
    private String text;
    private boolean isCorrect;

    public Choice(String text, boolean isCorrect) {
        this.text = text;
        this.isCorrect = isCorrect;
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect() {
        return isCorrect;
    }
}

// Multiple Choice Question class
class MultipleChoiceQuestion extends Question {
    private ArrayList<Choice> choices;
    private int correctChoiceIndex;
    private ArrayList<Choice> shuffledChoices;
    private char userChoiceLabel;

    public MultipleChoiceQuestion(String questionText, ArrayList<Choice> choices,
                                  int correctChoiceIndex) {
        super(questionText);
        this.choices = new ArrayList<>(choices);
        this.correctChoiceIndex = correctChoiceIndex;
        this.shuffledChoices = new ArrayList<>(choices);
    }

    @Override
    public void askForAnswer(Scanner scanner) {
        // Shuffle choices
        Collections.shuffle(shuffledChoices);

        // Display choices with labels A, B, C, etc.
        String[] labels = {"A", "B", "C", "D", "E", "F"};

        for (int i = 0; i < shuffledChoices.size(); i++) {
            System.out.print(labels[i] + ". " + shuffledChoices.get(i).getText());
            if (i < shuffledChoices.size() - 1) {
                System.out.print("\t");//tab between choices
            }
        }

        // Get valid input
        while (true) {
            System.out.print("\nYour answer: ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.length() == 1 && input.charAt(0) >= 'A' &&
                input.charAt(0) < ('A' + shuffledChoices.size())) {
                userChoiceLabel = input.charAt(0);// Store user's choice letter
                int choiceIndex = userChoiceLabel - 'A';//convert to number A = 0, B = 1
                setUserAnswer(shuffledChoices.get(choiceIndex).getText());
                break;
            } else {
                System.out.println("Invalid choice. Please enter A-" +
                    (char)('A' + shuffledChoices.size() - 1));
            }
        }
    }

    @Override
    public boolean isCorrect() {
        if (userAnswer == null) return false;// No answer yet

        int choiceIndex = userChoiceLabel - 'A';// Convert letter to number
        return shuffledChoices.get(choiceIndex).isCorrect();//check if that choice is correct
    }

    @Override
    public String getCorrectAnswer() {
        // Find correct choice in shuffled list
        for (Choice c : shuffledChoices) {
            if (c.isCorrect()) {
                return c.getText();//Return the text of correct choice
            }
        }
        return "";
    }

    @Override
    public void reset() {
        setUserAnswer(null);// clear old answer. Reason of clearing the old answer: If don't clear the old answer, the program still remembers the wrong answer from before
        Collections.shuffle(shuffledChoices); //shuffle choices again
    }

    public String getChoicesFormatted() {
        StringBuilder sb = new StringBuilder();
        String[] labels = {"A", "B", "C", "D", "E", "F"};

        for (int i = 0; i < shuffledChoices.size(); i++) {
            sb.append(labels[i]).append(". ").append(shuffledChoices.get(i).getText());
            if (i < shuffledChoices.size() - 1) {
                sb.append("\t");
            }
        }
        return sb.toString();
    }
}

// Math Question base class
abstract class MathQuestion extends Question {
    protected int operand1;
    protected int operand2;
    protected char operator;

    public MathQuestion(String questionText, int op1, int op2, char operator) {
        super(questionText);
        this.operand1 = op1;
        this.operand2 = op2;
        this.operator = operator;
    }

    @Override
    public void askForAnswer(Scanner scanner) {
        while (true) {
            try {
                System.out.print("Your answer: ");
                String input = scanner.nextLine().trim();

                // Try to parse as integer
                int answer = Integer.parseInt(input);
                setUserAnswer(String.valueOf(answer));
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter an integer.");
            }
        }
    }

    @Override
    public abstract void reset();

    protected abstract int calculateAnswer();

    @Override
    public boolean isCorrect() {
        if (userAnswer == null) return false;
        try {
            int userAnswerInt = Integer.parseInt(userAnswer);
            return userAnswerInt == calculateAnswer();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(calculateAnswer());
    }
}

// Addition Question
class AdditionQuestion extends MathQuestion {
    public AdditionQuestion(int op1, int op2) {
        super(op1 + " + " + op2 + " = ", op1, op2, '+');
    }

    public static AdditionQuestion generateRandom() {
        Random random = new Random();
        int op1 = random.nextInt(51); // 0-50
        int op2 = random.nextInt(51); // 0-50

        // Randomly swap operands sometimes
        if (random.nextBoolean()) {
            return new AdditionQuestion(op2, op1);
        }
        return new AdditionQuestion(op1, op2);
    }

    @Override
    protected int calculateAnswer() {
        return operand1 + operand2;
    }

    @Override
    public void reset() {
        setUserAnswer(null);
        Random random = new Random();
        // Sometimes swap operands
        if (random.nextBoolean()) {
            int temp = operand1;
            operand1 = operand2;
            operand2 = temp;
            questionText = operand1 + " + " + operand2 + " = ";
        }
    }
}

// Subtraction Question
class SubtractionQuestion extends MathQuestion {
    public SubtractionQuestion(int op1, int op2) {
        super(op1 + " - " + op2 + " = ", op1, op2, '-');
    }

    public static SubtractionQuestion generateRandom() {
        Random random = new Random();
        int op1, op2;

        do {
            op1 = random.nextInt(99) + 2; // 2-100
            op2 = random.nextInt(100) + 1; // 1-100
        } while (op1 - op2 < 0); // Ensure positive answer

        return new SubtractionQuestion(op1, op2);
    }

    @Override
    protected int calculateAnswer() {
        return operand1 - operand2;
    }

    @Override
    public void reset() {
        setUserAnswer(null);
    }
}

// Multiplication Question
class MultiplicationQuestion extends MathQuestion {
    public MultiplicationQuestion(int op1, int op2) {
        super(op1 + " * " + op2 + " = ", op1, op2, '*');
    }

    public static MultiplicationQuestion generateRandom() {
        Random random = new Random();
        int op1 = random.nextInt(11); // 0-10
        int op2 = random.nextInt(11); // 0-10

        // Randomly swap operands sometimes
        if (random.nextBoolean()) {
            return new MultiplicationQuestion(op2, op1);
        }
        return new MultiplicationQuestion(op1, op2);
    }

    @Override
    protected int calculateAnswer() {
        return operand1 * operand2;
    }

    @Override
    public void reset() {
        setUserAnswer(null);
        Random random = new Random();
        // Sometimes swap operands
        if (random.nextBoolean()) {
            int temp = operand1;
            operand1 = operand2;
            operand2 = temp;
            questionText = operand1 + " * " + operand2 + " = ";
        }
    }
}

// Division Question
class DivisionQuestion extends MathQuestion {
    public DivisionQuestion(int op1, int op2) {
        super(op1 + " / " + op2 + " = ", op1, op2, '/');
    }

    public static DivisionQuestion generateRandom() {
        Random random = new Random();
        int op1, op2;

        do {
            op1 = random.nextInt(97) + 4; // 4-100
            op2 = random.nextInt(49) + 2; // 2-50
        } while (op1 % op2 != 0); // Ensure integer answer

        return new DivisionQuestion(op1, op2);
    }

    @Override
    protected int calculateAnswer() {
        return operand1 / operand2;
    }

    @Override
    public void reset() {
        setUserAnswer(null);
    }
}