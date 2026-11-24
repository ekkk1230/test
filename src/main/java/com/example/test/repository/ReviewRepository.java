package com.example.test.repository;

import com.example.test.Review;
import com.example.test.domain.Restaurant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ReviewRepository {
    private final JdbcTemplate jdbcTemplate;

    public ReviewRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public void save(int restaurantId, Review review) {
        jdbcTemplate.update(
                "INSERT INTO reviews(restaurant_id, rating, content) VALUES (?, ?, ?)",
                restaurantId, review.getRating(), review.getContent()
        );
    }

    public List<Review> findByRestaurant(int restaurantId, Restaurant restaurant) {
        List<Review> row = jdbcTemplate.query(
                "SELECT id, content, rating FROM reviews WHERE restaurant_id = ? ORDER BY id",
                (rs, rsNum) -> new Review(
                        restaurant,
                        rs.getString("content"),
                        rs.getDouble("rating")
                ),
                restaurantId
        );

        return row;
    }
}
