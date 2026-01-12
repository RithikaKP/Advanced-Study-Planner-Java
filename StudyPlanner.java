import java.io.*;
import java.util.*;

class Subject {
    String name;
    int daysLeft;
    String difficulty;
    int priority;
    String status;

    Subject(String name, int daysLeft, String difficulty, String status) {
        this.name = name;
        this.daysLeft = daysLeft;
        this.difficulty = difficulty;
        this.status = status;
        calculatePriority();
    }

    final void calculatePriority() {
        priority = 0;

        // Difficulty based priority
        if (difficulty.equalsIgnoreCase("Hard"))
            priority += 3;
        else if (difficulty.equalsIgnoreCase("Medium"))
            priority += 2;
        else
            priority += 1;

        // Exam proximity based priority
        if (daysLeft <= 5)
            priority += 3;
        else if (daysLeft <= 10)
            priority += 2;
        else
            priority += 1;
    }
}

public class StudyPlanner {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Subject> subjects = new ArrayList<>();
    static final String FILE_NAME = "subjects.txt";

    public static void main(String[] args) {

        loadFromFile();

        int choice;
        do {
            System.out.println("\n===== ADVANCED STUDY PLANNER =====");
            System.out.println("1. Add Subjects");
            System.out.println("2. Generate Multi-Day Study Plan");
            System.out.println("3. Update Study Progress");
            System.out.println("4. View Statistics");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addSubjects();
                    saveToFile();
                    break;
                case 2:
                    generateMultiDayPlan();
                    break;
                case 3:
                    updateProgress();
                    saveToFile();
                    break;
                case 4:
                    viewStatistics();
                    break;
                case 5:
                    saveToFile();
                    System.out.println("Data saved. Exiting Study Planner.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 5);

        sc.close();
    }

    // ================= FILE HANDLING =================

    static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Subject s : subjects) {
                pw.println("-------------------------------");
                pw.println("SUBJECT NAME : " + s.name);
                pw.println("DAYS LEFT   : " + s.daysLeft);
                pw.println("DIFFICULTY  : " + s.difficulty);
                pw.println("PRIORITY    : " + s.priority);
                pw.println("STATUS      : " + s.status);
            }
            pw.println("-------------------------------");

        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    static void loadFromFile() {
        subjects.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            String name = "", difficulty = "", status = "";
            int daysLeft = 0;

            while ((line = br.readLine()) != null) {

                if (line.startsWith("SUBJECT NAME")) {
                    name = line.split(":")[1].trim();
                } else if (line.startsWith("DAYS LEFT")) {
                    daysLeft = Integer.parseInt(line.split(":")[1].trim());
                } else if (line.startsWith("DIFFICULTY")) {
                    difficulty = line.split(":")[1].trim();
                } else if (line.startsWith("STATUS")) {
                    status = line.split(":")[1].trim();
                    subjects.add(new Subject(name, daysLeft, difficulty, status));
                }
            }

            if (!subjects.isEmpty())
                System.out.println("Data loaded from file.");

        } catch (IOException e) {
            System.out.println("No previous data found.");
        }
    }

    // ================= MODULES =================

    static void addSubjects() {
        System.out.print("Enter number of subjects: ");
        int n = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < n; i++) {
            System.out.println("\nSubject " + (i + 1));

            System.out.print("Name: ");
            String name = sc.nextLine();

            System.out.print("Days left for exam: ");
            int days = sc.nextInt();
            sc.nextLine();

            System.out.print("Difficulty (Easy/Medium/Hard): ");
            String diff = sc.nextLine();

            subjects.add(new Subject(name, days, diff, "Pending"));
        }

        System.out.println("Subjects added successfully!");
    }

    static void generateMultiDayPlan() {
        if (subjects.isEmpty()) {
            System.out.println("No subjects available.");
            return;
        }

        System.out.print("Enter number of days to plan: ");
        int days = sc.nextInt();

        System.out.print("Enter daily study hours: ");
        int hours = sc.nextInt();

        subjects.sort((a, b) -> b.priority - a.priority);

        for (int d = 1; d <= days; d++) {
            System.out.println("\nDAY " + d + " STUDY PLAN");
            int remaining = hours;

            for (Subject s : subjects) {
                if (remaining <= 0)
                    break;

                int allocated = Math.max(1, remaining / 2);
                System.out.println(s.name + " - " + allocated + " hrs");
                remaining -= allocated;
            }
        }
    }

    static void updateProgress() {
        if (subjects.isEmpty()) {
            System.out.println("No subjects to update.");
            return;
        }

        for (int i = 0; i < subjects.size(); i++) {
            System.out.println((i + 1) + ". " + subjects.get(i).name +
                    " (" + subjects.get(i).status + ")");
        }

        System.out.print("Select subject number: ");
        int index = sc.nextInt() - 1;
        sc.nextLine();

        if (index < 0 || index >= subjects.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        System.out.print("Enter status (Completed/In Progress/Pending): ");
        subjects.get(index).status = sc.nextLine();

        System.out.println("Progress updated successfully!");
    }

    static void viewStatistics() {
        if (subjects.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        int completed = 0;
        for (Subject s : subjects) {
            if (s.status.equalsIgnoreCase("Completed"))
                completed++;
        }

        int total = subjects.size();
        double percentage = (completed * 100.0) / total;

        System.out.println("\nSTUDY STATISTICS");
        System.out.println("Total Subjects : " + total);
        System.out.println("Completed      : " + completed);
        System.out.println("Pending        : " + (total - completed));
        System.out.println("Completion     : " + percentage + "%");
    }
}
