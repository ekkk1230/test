package com.example.test.repository;

import com.example.test.domain.Restaurant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class RestaurantRepository {
    private final JdbcTemplate jdbcTemplate;

    public RestaurantRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public record RestaurantRow(int id, String name) {}
    public record RestaurantViewRow(int id, String name, int viewCount) {}

    public List<RestaurantRow> getRestaurantList(String sortType, int pageSize, int offset) {
        String sql;
        if ("count".equals(sortType)) {
            sql = "SELECT id, name FROM restaurants ORDER BY viewCount DESC, id ASC";
        } else {
            sql = "SELECT id, name FROM restaurants ORDER BY created_at DESC, id DESC";
        }

        List<RestaurantRow> restaurantRow = jdbcTemplate.query(
                sql + " LIMIT ? OFFSET ?",
                (rs, rowNum) -> new RestaurantRow(
                        rs.getInt("id"),
                        rs.getString("name")
                ),
                pageSize, offset
        );

        return restaurantRow;
    }

    public Integer countRestaurants() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM restaurants",
                Integer.class
        );
    };

    public Integer countRestaurantsByName(String value) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM restaurants WHERE name LIKE ?",
                Integer.class,
                "%" + value + "%"
        );
    }

    public List<RestaurantViewRow> getRestaurantViewList(LocalDate weekStart, LocalDate weekEnd) {
        return jdbcTemplate.query(
                """
                SELECT r.id, r.name, COUNT(*) AS weekly_view_count
                FROM restaurants AS r
                INNER JOIN restaurant_views AS v ON r.id = v.restaurant_id
                WHERE v.viewed_at >= ?
                  AND v.viewed_at <  ?
                GROUP BY r.id, r.name
                ORDER BY weekly_view_count DESC, r.id ASC
                LIMIT 3
                """,
                (rs, rowNum) -> new RestaurantViewRow(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("weekly_view_count")
                ),
                weekStart, weekEnd
        );
    }

    public int addRestaurant(String name) {
        return jdbcTemplate.update(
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

    public void updateViewTable(int id) {
        jdbcTemplate.update(
                "INSERT INTO restaurant_views(restaurant_id) VALUES (?)",
                id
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

    public void updateViewCount(int id) {
        jdbcTemplate.update(
                "UPDATE restaurants SET viewCount = viewCount + 1 WHERE id = ?",
                id
        );
    }

    public int deleteRestaurant(int id) {
        return jdbcTemplate.update(
                "DELETE FROM restaurants WHERE id = ?",
                id
        );
    }

    public List<RestaurantRow> searchRestaurant(String value, String sortType, int pageSize, int offset) {
        String sql;

        if ("count".equals(sortType)) {
            // 조회수가 같은 맛집끼리만 ID가 작은 순서로
            sql = "SELECT id, name FROM restaurants WHERE name LIKE ? ORDER BY viewCount DESC, id ASC";
        } else {
            sql = "SELECT id, name FROM restaurants WHERE name LIKE ? ORDER BY created_at DESC, id DESC";
        }

        return jdbcTemplate.query(
                sql + " LIMIT ? OFFSET ?",
                (rs, rowNum) -> new RestaurantRow(
                        rs.getInt("id"),
                        rs.getString("name")
                ),
                "%" + value + "%", pageSize, offset
        );
    }
}
