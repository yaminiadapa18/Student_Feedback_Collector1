package com.feedback;

import java.util.Arrays;

public class Student extends User {
    private final String rollNumber;
    private String comment;
    private int[] ratings;

    public Student(int id, String name, String rollNumber, int[] ratings, String comment) {
        super(id, name);
        this.rollNumber = rollNumber;
        this.ratings = ratings.clone();
        this.comment = comment;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getComment() {
        return comment;
    }

    public int[] getRatings() {
        return ratings.clone();
    }

    public void submitFeedback(int[] newRatings, String newComment) {
        if (newRatings == null || newRatings.length != 3) {
            throw new IllegalArgumentException("Exactly three ratings are required.");
        }

        for (int rating : newRatings) {
            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException("Each rating must be from 1 to 5.");
            }
        }

        if (newComment == null || newComment.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be blank.");
        }

        if (newComment.contains("|") || newComment.contains("\n") || newComment.contains("\r")) {
            throw new IllegalArgumentException("Comment cannot contain | or line breaks.");
        }

        // Change the saved response only after the complete response is valid.
        this.ratings = newRatings.clone();
        this.comment = newComment.trim();
    }

    // Used only to restore a new student's original pending state if file saving fails.
    public void restorePendingFeedback() {
        this.ratings = new int[]{0, 0, 0};
        this.comment = "";
    }

    public boolean hasSubmittedFeedback() {
        return ratings.length == 3
                && ratings[0] >= 1 && ratings[0] <= 5
                && ratings[1] >= 1 && ratings[1] <= 5
                && ratings[2] >= 1 && ratings[2] <= 5
                && comment != null && !comment.trim().isEmpty();
    }

    @Override
    public void showProfile() {
        System.out.println("Student ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Roll Number: " + rollNumber);
        System.out.println("Feedback: " +
                (hasSubmittedFeedback() ? "Submitted" : "Not submitted"));
    }

    @Override
    public String toString() {
        return "Student{id=" + getId() + ", name='" + getName()
                + "', rollNumber='" + rollNumber + "', ratings="
                + Arrays.toString(ratings) + "}";
    }
}
