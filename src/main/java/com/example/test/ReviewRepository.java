package com.example.test;

import com.example.test.domain.Restaurant;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ReviewRepository {
    private final List<Review> reviews = new ArrayList<>();

    public void save(Review review) {
        reviews.add(review);
    }

    public List<Review> findByRestaurant(Restaurant restaurant) {
        List<Review> matchingReviews = new ArrayList<>();

        for (Review review : reviews) {
            if (review.getRestaurant() == restaurant) {
                matchingReviews.add(review);
            }
        }

        return matchingReviews;
    }
}
