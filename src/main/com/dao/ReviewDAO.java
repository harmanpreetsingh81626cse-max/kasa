
package main.com.dao;

import main.com.config.DatabaseConnection;
import main.com.models.Review;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public int addReview(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (property_id, buyer_id, owner_id, rating, comment) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, review.getPropertyId());
            ps.setInt(2, review.getBuyerId());
            ps.setInt(3, review.getOwnerId());
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    public List<Review> findByPropertyId(int propertyId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE property_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, propertyId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }
        }

        return reviews;
    }

    private Review mapReview(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("created_at");
        LocalDateTime createdAt = timestamp != null ? timestamp.toLocalDateTime() : LocalDateTime.now();

        return new Review(
                rs.getInt("review_id"),
                rs.getInt("property_id"),
                rs.getInt("buyer_id"),
                rs.getInt("owner_id"),
                rs.getInt("rating"),
                rs.getString("comment"),
                createdAt);
    }
}
