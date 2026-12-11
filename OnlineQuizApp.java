import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class Question {
    private String prompt;
    private String[] options;
    private int correctOption;

    public Question(String prompt, String[] options, int correctOption) {
        this.prompt = prompt;
        this.options = options;
        this.correctOption = correctOption;
    }

    public String getPrompt() { return prompt; }
    public String[] getOptions() { return options; }
    public int getCorrectOption() { return correctOption; }
}

class QuizService {
    private List<Question> questionBank = new ArrayList<>();
    private Map<Integer, Integer> userResponses = new HashMap<>();

    public void addQuestion(Question q) {
        questionBank.add(q);
    }

    public int conductQuiz(Scanner scanner) {
        Collections.shuffle(questionBank);
        int score = 0;

        for (int i = 0; i < questionBank.size(); i++) {
            Question q = questionBank.get(i);
            System.out.println("\nQ" + (i + 1) + ": " + q.getPrompt());
            String[] opts = q.getOptions();
            for (int j = 0; j < opts.length; j++) {
                System.out.println((j + 1) + ". " + opts[j]);
            }

            int answer = getValidInput(scanner, opts.length);
            userResponses.put(i + 1, answer);

            if (answer == q.getCorrectOption()) {
                score++;
            }
        }
        return score;
    }

    private int getValidInput(Scanner scanner, int maxOption) {
        while (true) {
            System.out.print("Enter your choice (1-" + maxOption + "): ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= maxOption) {
                    return choice;
                }
                System.out.println("Invalid range. Please enter a number between 1 and " + maxOption + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    public void saveResult(String studentName, int score, int total) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("quiz_results.txt", true))) {
            writer.write("Candidate: " + studentName + " | Score: " + score + "/" + total);
            writer.newLine();
            System.out.println("Result saved to quiz_results.txt.");
        } catch (IOException e) {
            System.out.println("Error saving result: " + e.getMessage());
        }
    }

    public int getTotalQuestions() {
        return questionBank.size();
    }
}

public class OnlineQuizApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        QuizService quiz = new QuizService();

        quiz.addQuestion(new Question(
            "Which collection in Java stores unique elements only?",
            new String[]{"ArrayList", "HashSet", "LinkedList", "Vector"}, 2));
        quiz.addQuestion(new Question(
            "Which keyword is used to inherit a class in Java?",
            new String[]{"implements", "inherits", "extends", "super"}, 3));
        quiz.addQuestion(new Question(
            "Which exception is thrown when dividing an integer by zero?",
            new String[]{"NullPointerException", "ArithmeticException", "IOException", "NumberFormatException"}, 2));

        System.out.print("Enter Candidate Name: ");
        String name = scanner.nextLine().trim();

        int score = quiz.conductQuiz(scanner);
        System.out.println("\nQuiz Completed! " + name + ", your score is: " + score + "/" + quiz.getTotalQuestions());
        quiz.saveResult(name, score, quiz.getTotalQuestions());
        scanner.close();
    }
}
