package com.example.test.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class DbCheckController {
    private final JdbcTemplate jdbcTemplate;

    public DbCheckController(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    @GetMapping("/db-check")
    public Integer dbCheck() {
        Integer result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reviews", Integer.class);
        return result;
    }

    @GetMapping("/db-check/{id}")
    public Integer dbCheckId(
            @PathVariable("id") int id
    ) {
        Integer result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reviews WHERE restaurant_id = ?",
                Integer.class,
                id
        );
        return result;

    }

    @GetMapping("/db-check/{id}/reviews")
    public List<String> getRestaurantReviews(
            @PathVariable("id") int id
    ) {
        List<String> result = jdbcTemplate.queryForList(
                "SELECT content FROM reviews WHERE restaurant_id = ? ORDER BY id",
                String.class,
                id
        );
        return result;
    }

    public record ReviewRow(int id, String content, double rating) {}
    @GetMapping("/db-check/{id}/detail")
    public List<ReviewRow> getRestaurantDetail(
            @PathVariable("id") int id
    ) {
        List<ReviewRow> row = jdbcTemplate.query(
                "SELECT id, content, rating FROM reviews WHERE restaurant_id = ? ORDER BY id",
                (rs, rowNum) -> new ReviewRow(
                        rs.getInt("id"),
                        rs.getString("content"),
                        rs.getDouble("rating")
                ),
                id
        );

        return row;
    }

    @PostMapping("/db-check/{id}/reviews")
    public int createReview(
            @PathVariable("id") int id,
            @RequestParam("rating") double rating,
            @RequestParam("content") String content
    ) {
        int result = jdbcTemplate.update(
                "INSERT INTO reviews(restaurant_id, rating, content) VALUES (?, ?, ?)",
                id, rating, content
        );

        return result;
    }

    public record RestaurantRow(int id, String name) {}
    @GetMapping("/db-check/restaurants")
    public List<RestaurantRow> getRestaurants() {
        List<RestaurantRow> row = jdbcTemplate.query(
                "SELECT id, name FROM restaurants ORDER BY id",
                (rs, rsNum) -> new RestaurantRow(
                        rs.getInt("id"),
                        rs.getString("name")
                )
        );

        return row;
    }

    @GetMapping("/db-check/restaurants/{id}")
    public String findById(
            @PathVariable("id") int id
    ) {
        Optional<RestaurantRow> row = jdbcTemplate.query(
                "SELECT id, name FROM restaurants WHERE id = ?",
                (rs, rowNum) -> new RestaurantRow(
                        rs.getInt("id"),
                        rs.getString("name")
                ),
                id
        ).stream().findFirst();


        return row.map(restaurant -> restaurant.name()).orElse("찾지 못했습니다.");
    }
}
