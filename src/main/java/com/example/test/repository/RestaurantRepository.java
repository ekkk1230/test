package com.example.test.repository;

import com.example.test.domain.Restaurant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RestaurantRepository {
    private final JdbcTemplate jdbcTemplate;

    public RestaurantRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public record RestaurantRow(int id, String name) {}
    public List<RestaurantRow> getRestaurantList() {
        List<RestaurantRow> restaurantRow = jdbcTemplate.query(
                "SELECT * FROM restaurants ORDER BY id",
                (rs, rowNum) -> new RestaurantRow(
                        rs.getInt("id"),
                        rs.getString("name")
                )
        );

        return restaurantRow;
    }

    public void addRestaurant(String name) {
        jdbcTemplate.update(
                "INSERT INTO restaurants(name) VALUES (?)",
                name
        );
    }

    public void updateRestaurant(int id, String name) {
        jdbcTemplate.update(
                "UPDATE restaurants SET name = ? WHERE id = ?",
                name, id
        );
    }

    public Restaurant findById(int id) {
        Optional<Restaurant> row = jdbcTemplate.query(
                "SELECT * FROM restaurants WHERE id = ?",
                (rs, rowNum) -> new Restaurant(
                        rs.getString("name"),
                        rs.getInt("viewCount"),
                        rs.getDouble("rating"),
                        rs.getBoolean("status")
                ),
                id
        ).stream().findFirst();

        return row.orElse(null);
    }

    public void deleteRestaurant(int id) {
        jdbcTemplate.update(
                "DELETE FROM restaurants WHERE id = ?",
                id
        );
    }
}
