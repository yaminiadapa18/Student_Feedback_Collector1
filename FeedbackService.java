package com.feedback;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FeedbackService {
    private final List<Student> students = new ArrayList<>();
    private final Set<String> rollNumbers = new HashSet<>();
    private final FileManager fileManager;
    private int nextStudentId = 1;

    private static final String[] CRITERIA = {"Clarity", "Examples", "Pace"};

    public FeedbackService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;

        List<Student> loaded = fileManager.loadStudents();
        students.addAll(loaded);

        int largestId = 0;
        for (Student student : students) {
            rollNumbers.add(normalizeRollNumber(student.getRollNumber()));
            largestId = Math.max(largestId, student.getId());
        }
        nextStudentId = largestId + 1;
    }

    private String normalizeRollNumber(String rollNumber) {
        return rollNumber.trim().toUpperCase(Locale.ROOT);
    }

    public Student registerStudent(String name, String rollNumber) throws IOException {
        name = name == null ? "" : name.trim();
        rollNumber = rollNumber == null ? "" : rollNumber.trim();

        if (name.isEmpty() || rollNumber.isEmpty()) {
            throw new IllegalArgumentException("Name and roll number are required.");
        }
        if (name.contains("|") || name.contains("\n") || name.contains("\r")
                || rollNumber.contains("|") || rollNumber.contains("\n")
                || rollNumber.contains("\r")) {
            throw new IllegalArgumentException("Name and roll number cannot contain | or line breaks.");
        }

        String key = normalizeRollNumber(rollNumber);
        if (rollNumbers.contains(key)) {
            throw new IllegalArgumentException("Roll number already exists.");
        }

        Student student = new Student(nextStudentId, name, key,
                new int[]{0, 0, 0}, "");
        students.add(student);

        try {
            fileManager.saveStudents(students);
        } catch (IOException ex) {
            students.remove(student);
            throw ex;
        }

        rollNumbers.add(key);
        nextStudentId++;
        return student;
    }

    public Student findStudentById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public void submitFeedback(int studentId, int[] ratings, String comment)
            throws IOException {
        Student student = findStudentById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Student ID not found.");
        }

        int[] oldRatings = student.getRatings();
        String oldComment = student.getComment();

        student.submitFeedback(ratings, comment);

        try {
            fileManager.saveStudents(students);
        } catch (IOException ex) {
            // Roll back in-memory values if saving fails.
            if (oldRatings[0] == 0 && oldRatings[1] == 0 && oldRatings[2] == 0) {
                student.restorePendingFeedback();
            } else {
                student.submitFeedback(oldRatings, oldComment);
            }
            throw ex;
        }
    }

    public String buildReport() {
        int submitted = 0;
        int pending = 0;
        int[] totals = {0, 0, 0};

        for (Student student : students) {
            if (student.hasSubmittedFeedback()) {
                int[] ratings = student.getRatings();
                for (int i = 0; i < 3; i++) {
                    totals[i] += ratings[i];
                }
                submitted++;
            } else {
                pending++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("STUDENT FEEDBACK COLLECTOR - COURSE SUMMARY\n");
        report.append("-------------------------------------------\n");
        report.append("Submitted: ").append(submitted).append('\n');
        report.append("Pending: ").append(pending).append('\n');

        if (submitted == 0) {
            report.append("No feedback yet.\n");
        } else {
            for (int i = 0; i < 3; i++) {
                double average = totals[i] / (double) submitted;
                report.append(String.format(Locale.ROOT, "%s: %.2f%n",
                        CRITERIA[i], average));
            }
        }

        return report.toString();
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
    }

    public String[] getCriteria() {
        return CRITERIA.clone();
    }
}
