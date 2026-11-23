package com.example.test;

import com.example.test.domain.Restaurant;

import java.util.ArrayList;
import java.util.List;

public class ReviewNotebook {
    private final List<Review> reviews = new ArrayList<>();

    void addReview(Review review) {
        reviews.add(review);
    }

    void printReviews() {
        for (Review review : reviews) {
            System.out.println(review.describe());
        }
    }

    void printAverageRating() {
        if (reviews.isEmpty()) {
            System.out.println("아직 후기가 없어요.");
        }

        double totalRating = 0.0;
        for (Review review : reviews) {
            totalRating += review.getRating();
        }

        System.out.println(totalRating / reviews.size());
    }
}
