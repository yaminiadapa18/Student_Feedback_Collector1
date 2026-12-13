package com.feedback;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FileManager {
    private final Path dataDirectory = Path.of("data");
    private final Path studentsFile = dataDirectory.resolve("students.txt");
    private final Path reportFile = dataDirectory.resolve("report.txt");

    public List<Student> loadStudents() throws IOException {
        Files.createDirectories(dataDirectory);

        List<Student> loadedStudents = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        Set<String> rollNumbers = new HashSet<>();

        if (!Files.exists(studentsFile)) {
            return loadedStudents;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(studentsFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    String[] fields = line.split("\\|", -1);
                    if (fields.length != 5) {
                        throw new IllegalArgumentException("Expected 5 fields.");
                    }

                    int id = Integer.parseInt(fields[0].trim());
                    if (id <= 0 || !ids.add(id)) {
                        throw new IllegalArgumentException("ID must be positive and unique.");
                    }

                    String name = fields[1].trim();
                    String rollNumber = fields[2].trim().toUpperCase(Locale.ROOT);
                    if (name.isEmpty() || rollNumber.isEmpty()) {
                        throw new IllegalArgumentException("Name and roll number are required.");
                    }
                    if (name.contains("|") || name.contains("\n") || name.contains("\r")) {
                        throw new IllegalArgumentException("Invalid name.");
                    }
                    if (!rollNumbers.add(rollNumber)) {
                        throw new IllegalArgumentException("Duplicate roll number.");
                    }

                    String[] ratingFields = fields[3].split(",", -1);
                    if (ratingFields.length != 3) {
                        throw new IllegalArgumentException("Exactly three ratings are required.");
                    }

                    int[] ratings = new int[3];
                    for (int i = 0; i < 3; i++) {
                        ratings[i] = Integer.parseInt(ratingFields[i].trim());
                    }

                    String comment = fields[4];
                    boolean pending = ratings[0] == 0 && ratings[1] == 0 && ratings[2] == 0
                            && comment.isEmpty();

                    boolean submitted = ratings[0] >= 1 && ratings[0] <= 5
                            && ratings[1] >= 1 && ratings[1] <= 5
                            && ratings[2] >= 1 && ratings[2] <= 5
                            && !comment.trim().isEmpty();

                    if (!pending && !submitted) {
                        throw new IllegalArgumentException("Ratings/comment are inconsistent.");
                    }
                    if (comment.contains("|") || comment.contains("\n") || comment.contains("\r")) {
                        throw new IllegalArgumentException("Invalid comment.");
                    }

                    loadedStudents.add(new Student(id, name, rollNumber, ratings, comment));
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid data in students.txt at line "
                            + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }

        return loadedStudents;
    }

    public void saveStudents(List<Student> students) throws IOException {
        Files.createDirectories(dataDirectory);
        Path tempFile = dataDirectory.resolve("students.tmp");

        try (BufferedWriter writer =
                     Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            for (Student student : students) {
                int[] ratings = student.getRatings();
                writer.write(student.getId() + "|" + student.getName() + "|"
                        + student.getRollNumber() + "|" + ratings[0] + ","
                        + ratings[1] + "," + ratings[2] + "|" + student.getComment());
                writer.newLine();
            }
        }

        replaceFile(tempFile, studentsFile);
    }

    public void saveReport(String reportText) throws IOException {
        Files.createDirectories(dataDirectory);
        Path tempFile = dataDirectory.resolve("report.tmp");

        try (BufferedWriter writer =
                     Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write(reportText);
        }

        replaceFile(tempFile, reportFile);
    }

    private void replaceFile(Path tempFile, Path originalFile) throws IOException {
        try {
            Files.move(tempFile, originalFile,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tempFile, originalFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
