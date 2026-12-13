package com.feedback;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static FeedbackService service;
    private static final Teacher teacher = new Teacher();

    public static void main(String[] args) {
        try {
            service = new FeedbackService(new FileManager());
            System.out.println("Student records loaded successfully.");
        } catch (IOException ex) {
            System.out.println("Cannot start the application: " + ex.getMessage());
            System.out.println("Please correct the data file and restart.");
            return;
        }

        while (true) {
            System.out.println("\n===== STUDENT FEEDBACK COLLECTOR =====");
            System.out.println("1. Teacher Menu");
            System.out.println("2. Student Menu");
            System.out.println("0. Exit");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> teacherMenu();
                case 2 -> studentLogin();
                case 0 -> {
                    System.out.println("Thank you for using the application!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void teacherMenu() {
        while (true) {
            System.out.println("\n===== TEACHER MENU =====");
            System.out.println("1. Register Student");
            System.out.println("2. View Students");
            System.out.println("3. View Submitted Feedback");
            System.out.println("4. View and Save Course Summary");
            System.out.println("0. Back");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> registerStudent();
                case 2 -> viewStudents();
                case 3 -> viewAllFeedback();
                case 4 -> viewAndSaveSummary();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void studentLogin() {
        int id = readInt("\nEnter Student ID: ");
        Student student = service.findStudentById(id);

        if (student == null) {
            System.out.println("Student ID not found.");
            return;
        }

        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("Logged in as: " + student.getName()
                    + " (ID: " + student.getId() + ")");
            System.out.println("1. View My Profile");
            System.out.println("2. Submit or Replace My Feedback");
            System.out.println("3. View My Feedback");
            System.out.println("0. Back");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> student.showProfile();
                case 2 -> enterFeedback(student);
                case 3 -> viewOneFeedback(student);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void registerStudent() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        System.out.print("Enter roll number: ");
        String rollNumber = sc.nextLine();

        try {
            Student student = service.registerStudent(name, rollNumber);
            System.out.println("Student registered successfully. Student ID: "
                    + student.getId());
        } catch (IllegalArgumentException | IOException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
        }
    }

    private static void viewStudents() {
        List<Student> students = service.getStudents();

        if (students.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        System.out.println("\n===== STUDENT RECORDS =====");
        for (Student student : students) {
            student.showProfile();
            System.out.println("---------------------------");
        }
    }

    private static void viewAllFeedback() {
        List<Student> students = service.getStudents();
        boolean found = false;

        for (Student student : students) {
            if (student.hasSubmittedFeedback()) {
                found = true;
                displayFeedback(student);
            }
        }

        if (!found) {
            System.out.println("No submitted feedback found.");
        }
    }

    private static void enterFeedback(Student student) {
        int[] ratings = new int[3];
        String[] criteria = service.getCriteria();

        System.out.println("\nRate each criterion from 1 to 5.");

        for (int i = 0; i < criteria.length; i++) {
            ratings[i] = readRating(criteria[i]);
        }

        System.out.print("Enter your comment: ");
        String comment = sc.nextLine();

        try {
            service.submitFeedback(student.getId(), ratings, comment);
            System.out.println("Feedback saved successfully.");
        } catch (IllegalArgumentException | IOException ex) {
            System.out.println("Feedback was not saved: " + ex.getMessage());
        }
    }

    private static void viewOneFeedback(Student student) {
        if (!student.hasSubmittedFeedback()) {
            System.out.println("Feedback not submitted.");
            return;
        }
        displayFeedback(student);
    }

    private static void displayFeedback(Student student) {
        int[] ratings = student.getRatings();
        String[] criteria = service.getCriteria();

        System.out.println("\nStudent ID: " + student.getId());
        System.out.println("Student Name: " + student.getName());
        for (int i = 0; i < criteria.length; i++) {
            System.out.println(criteria[i] + ": " + ratings[i]);
        }
        System.out.println("Comment: " + student.getComment());
        System.out.println("---------------------------");
    }

    private static void viewAndSaveSummary() {
        String report = service.buildReport();
        System.out.println("\n" + report);

        System.out.print("Save report? (y/n): ");
        String answer = sc.nextLine().trim();

        if (answer.equalsIgnoreCase("y")) {
            try {
                service.saveReport();
                System.out.println("Report saved successfully to data/report.txt");
            } catch (IOException ex) {
                System.out.println("Report could not be saved: " + ex.getMessage());
            }
        }
    }

    private static int readRating(String criterion) {
        while (true) {
            int rating = readInt(criterion + " (1-5): ");
            if (rating >= 1 && rating <= 5) {
                return rating;
            }
            System.out.println("Rating must be from 1 to 5.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
