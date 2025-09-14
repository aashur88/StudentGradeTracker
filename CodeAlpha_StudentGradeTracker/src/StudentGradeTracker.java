import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

/**
 * Student Grade Tracker - CodeAlpha Task 1
 * A comprehensive Java application for managing student grades
 * Features: Add students, calculate statistics, GUI & Console interfaces
 *
 * @author CodeAlpha Intern
 * Repository: CodeAlpha_StudentGradeTracker
 */

// Student class to represent individual student data
class Student {
    private String name;
    private int studentId;
    private ArrayList<Double> grades;

    public Student(String name, int studentId) {
        this.name = name;
        this.studentId = studentId;
        this.grades = new ArrayList<>();
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public ArrayList<Double> getGrades() { return grades; }

    // Add a grade to the student
    public void addGrade(double grade) {
        if (grade >= 0 && grade <= 100) {
            grades.add(grade);
        } else {
            throw new IllegalArgumentException("Grade must be between 0 and 100");
        }
    }

    // Calculate average grade
    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }

    // Get highest grade
    public double getHighestGrade() {
        if (grades.isEmpty()) return 0.0;
        return Collections.max(grades);
    }

    // Get lowest grade
    public double getLowestGrade() {
        if (grades.isEmpty()) return 0.0;
        return Collections.min(grades);
    }

    // Get letter grade based on average
    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return "A";
        else if (avg >= 80) return "B";
        else if (avg >= 70) return "C";
        else if (avg >= 60) return "D";
        else return "F";
    }

    @Override
    public String toString() {
        return String.format("ID: %d, Name: %s, Average: %.2f, Letter Grade: %s",
                studentId, name, getAverage(), getLetterGrade());
    }
}

// Main Grade Tracker class
class GradeTracker {
    private ArrayList<Student> students;

    public GradeTracker() {
        this.students = new ArrayList<>();
    }

    // Add a new student
    public void addStudent(String name, int studentId) {
        // Check if student ID already exists
        for (Student student : students) {
            if (student.getStudentId() == studentId) {
                throw new IllegalArgumentException("Student ID already exists!");
            }
        }
        students.add(new Student(name, studentId));
    }

    // Find student by ID
    public Student findStudent(int studentId) {
        for (Student student : students) {
            if (student.getStudentId() == studentId) {
                return student;
            }
        }
        return null;
    }

    // Add grade to a student
    public boolean addGradeToStudent(int studentId, double grade) {
        Student student = findStudent(studentId);
        if (student != null) {
            student.addGrade(grade);
            return true;
        }
        return false;
    }

    // Get all students
    public ArrayList<Student> getAllStudents() {
        return students;
    }

    // Calculate class average
    public double getClassAverage() {
        if (students.isEmpty()) return 0.0;
        double total = 0;
        int count = 0;
        for (Student student : students) {
            if (!student.getGrades().isEmpty()) {
                total += student.getAverage();
                count++;
            }
        }
        return count > 0 ? total / count : 0.0;
    }

    // Get highest performing student
    public Student getTopStudent() {
        if (students.isEmpty()) return null;
        Student topStudent = null;
        double highestAvg = -1;

        for (Student student : students) {
            if (!student.getGrades().isEmpty() && student.getAverage() > highestAvg) {
                highestAvg = student.getAverage();
                topStudent = student;
            }
        }
        return topStudent;
    }

    // Generate summary report
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n=== STUDENT GRADE TRACKER SUMMARY REPORT ===\n");
        report.append("Total Students: ").append(students.size()).append("\n");
        report.append("Class Average: ").append(String.format("%.2f", getClassAverage())).append("\n");

        Student topStudent = getTopStudent();
        if (topStudent != null) {
            report.append("Top Performer: ").append(topStudent.getName())
                    .append(" (").append(String.format("%.2f", topStudent.getAverage())).append(")\n");
        }

        report.append("\n--- Individual Student Details ---\n");
        for (Student student : students) {
            report.append(student.toString()).append("\n");
            if (!student.getGrades().isEmpty()) {
                report.append("  Grades: ").append(student.getGrades().toString()).append("\n");
                report.append("  Highest: ").append(student.getHighestGrade())
                        .append(", Lowest: ").append(student.getLowestGrade()).append("\n");
            } else {
                report.append("  No grades recorded\n");
            }
            report.append("\n");
        }

        return report.toString();
    }
}

// GUI Interface
class GradeTrackerGUI extends JFrame {
    private GradeTracker tracker;
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JTextField nameField, idField, gradeField, searchIdField;
    private JTextArea reportArea;

    public GradeTrackerGUI() {
        tracker = new GradeTracker();
        initializeGUI();
        loadSampleData(); // Load some sample data
    }

    private void initializeGUI() {
        setTitle("Student Grade Tracker - CodeAlpha");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create main panels
        JPanel inputPanel = createInputPanel();
        JPanel tablePanel = createTablePanel();
        JPanel reportPanel = createReportPanel();

        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Students", inputPanel);
        tabbedPane.addTab("View Students", tablePanel);
        tabbedPane.addTab("Summary Report", reportPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JLabel statusBar = new JLabel("Ready - CodeAlpha Student Grade Tracker");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);

        setSize(800, 600);
        setLocationRelativeTo(null);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Title
        JLabel titleLabel = new JLabel("Student Grade Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(10, 10, 20, 10);
        panel.add(titleLabel, gbc);

        // Student input section
        gbc.gridwidth = 1; gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(20);
        panel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton addStudentBtn = new JButton("Add Student");
        addStudentBtn.addActionListener(this::addStudent);
        panel.add(addStudentBtn, gbc);

        // Grade input section
        gbc.gridwidth = 1; gbc.gridy = 4;
        gbc.gridx = 0; gbc.insets = new Insets(20, 10, 5, 10);
        panel.add(new JLabel("Add Grade - Student ID:"), gbc);
        gbc.gridx = 1;
        searchIdField = new JTextField(20);
        panel.add(searchIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.insets = new Insets(5, 10, 5, 10);
        panel.add(new JLabel("Grade (0-100):"), gbc);
        gbc.gridx = 1;
        gradeField = new JTextField(20);
        panel.add(gradeField, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JButton addGradeBtn = new JButton("Add Grade");
        addGradeBtn.addActionListener(this::addGrade);
        panel.add(addGradeBtn, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table setup
        String[] columnNames = {"ID", "Name", "Average", "Letter Grade", "Highest", "Lowest", "Grade Count"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);

        panel.add(new JLabel("Student Overview", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Table");
        refreshBtn.addActionListener(e -> refreshTable());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        reportArea = new JTextArea();
        reportArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);

        panel.add(new JLabel("Detailed Summary Report", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton generateBtn = new JButton("Generate Report");
        generateBtn.addActionListener(e -> generateReport());
        panel.add(generateBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void addStudent(ActionEvent e) {
        try {
            String name = nameField.getText().trim();
            int id = Integer.parseInt(idField.getText().trim());

            if (name.isEmpty()) {
                throw new IllegalArgumentException("Name cannot be empty");
            }

            tracker.addStudent(name, id);
            nameField.setText("");
            idField.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Student added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addGrade(ActionEvent e) {
        try {
            int id = Integer.parseInt(searchIdField.getText().trim());
            double grade = Double.parseDouble(gradeField.getText().trim());

            if (tracker.addGradeToStudent(id, grade)) {
                gradeField.setText("");
                refreshTable();
                JOptionPane.showMessageDialog(this, "Grade added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                throw new IllegalArgumentException("Student ID not found");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Student student : tracker.getAllStudents()) {
            Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    String.format("%.2f", student.getAverage()),
                    student.getLetterGrade(),
                    student.getGrades().isEmpty() ? "N/A" : String.format("%.2f", student.getHighestGrade()),
                    student.getGrades().isEmpty() ? "N/A" : String.format("%.2f", student.getLowestGrade()),
                    student.getGrades().size()
            };
            tableModel.addRow(row);
        }
    }

    private void generateReport() {
        reportArea.setText(tracker.generateSummaryReport());
    }

    private void loadSampleData() {
        // Add sample students and grades for demonstration
        try {
            tracker.addStudent("Alice Johnson", 101);
            tracker.addStudent("Bob Smith", 102);
            tracker.addStudent("Carol Williams", 103);
            tracker.addStudent("David Brown", 104);

            // Add sample grades
            tracker.addGradeToStudent(101, 95.5);
            tracker.addGradeToStudent(101, 87.0);
            tracker.addGradeToStudent(101, 92.5);

            tracker.addGradeToStudent(102, 78.0);
            tracker.addGradeToStudent(102, 82.5);
            tracker.addGradeToStudent(102, 75.0);

            tracker.addGradeToStudent(103, 88.5);
            tracker.addGradeToStudent(103, 91.0);

            tracker.addGradeToStudent(104, 65.0);
            tracker.addGradeToStudent(104, 70.5);
            tracker.addGradeToStudent(104, 68.0);

            refreshTable();
        } catch (Exception e) {
            System.out.println("Error loading sample data: " + e.getMessage());
        }
    }
}

// Console Interface
class ConsoleInterface {
    private GradeTracker tracker;
    private Scanner scanner;

    public ConsoleInterface() {
        tracker = new GradeTracker();
        scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== STUDENT GRADE TRACKER - CODEALPHA ===");
        System.out.println("Console Interface");

        while (true) {
            printMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> addGrade();
                case 3 -> viewAllStudents();
                case 4 -> viewStudentDetails();
                case 5 -> generateReport();
                case 6 -> {
                    System.out.println("Thank you for using Student Grade Tracker!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Add New Student");
        System.out.println("2. Add Grade to Student");
        System.out.println("3. View All Students");
        System.out.println("4. View Student Details");
        System.out.println("5. Generate Summary Report");
        System.out.println("6. Exit");
    }

    private void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        int id = getIntInput("Enter student ID: ");

        try {
            tracker.addStudent(name, id);
            System.out.println("Student added successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addGrade() {
        int id = getIntInput("Enter student ID: ");
        double grade = getDoubleInput("Enter grade (0-100): ");

        try {
            if (tracker.addGradeToStudent(id, grade)) {
                System.out.println("Grade added successfully!");
            } else {
                System.out.println("Student not found!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllStudents() {
        ArrayList<Student> students = tracker.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found!");
            return;
        }

        System.out.println("\n--- ALL STUDENTS ---");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private void viewStudentDetails() {
        int id = getIntInput("Enter student ID: ");
        Student student = tracker.findStudent(id);

        if (student != null) {
            System.out.println("\n--- STUDENT DETAILS ---");
            System.out.println("Name: " + student.getName());
            System.out.println("ID: " + student.getStudentId());
            System.out.println("Grades: " + student.getGrades());
            System.out.println("Average: " + String.format("%.2f", student.getAverage()));
            System.out.println("Highest Grade: " + student.getHighestGrade());
            System.out.println("Lowest Grade: " + student.getLowestGrade());
            System.out.println("Letter Grade: " + student.getLetterGrade());
        } else {
            System.out.println("Student not found!");
        }
    }

    private void generateReport() {
        System.out.println(tracker.generateSummaryReport());
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }
}

// Main class
public class StudentGradeTracker {
    public static void main(String[] args) {
        System.out.println("Student Grade Tracker - CodeAlpha Task 1");
        System.out.println("Choose interface: ");
        System.out.println("1. GUI Interface (Recommended)");
        System.out.println("2. Console Interface");

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter choice (1 or 2): ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());

            if (choice == 1) {
                // Launch GUI
                SwingUtilities.invokeLater(() -> {
                    try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    } catch (Exception e) {
                        // Use default look and feel
                    }
                    new GradeTrackerGUI().setVisible(true);
                });
            } else if (choice == 2) {
                // Launch Console Interface
                new ConsoleInterface().start();
            } else {
                System.out.println("Invalid choice! Launching GUI by default...");
                SwingUtilities.invokeLater(() -> new GradeTrackerGUI().setVisible(true));
            }
        } catch (Exception e) {
            System.out.println("Invalid input! Launching GUI by default...");
            SwingUtilities.invokeLater(() -> new GradeTrackerGUI().setVisible(true));
        }
    }
}