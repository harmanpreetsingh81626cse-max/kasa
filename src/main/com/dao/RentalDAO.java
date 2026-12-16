package main.com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import main.com.config.DatabaseConnection;
import main.com.enums.RentalStatus;
import main.com.models.Rental;

public class RentalDAO {

    public int addRental(Rental rental) throws SQLException {
        String sql = "INSERT INTO rentals (property_id, buyer_id, owner_id, "
                + "start_date, end_date, monthly_rent, total_amount, status, booked_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, rental.getPropertyId());
            ps.setInt(2, rental.getBuyerId());
            ps.setInt(3, rental.getOwnerId());
            ps.setDate(4, java.sql.Date.valueOf(rental.getStartDate()));
            ps.setDate(5, java.sql.Date.valueOf(rental.getEndDate()));
            ps.setBigDecimal(6, rental.getMonthlyRent());
            ps.setBigDecimal(7, rental.getTotalAmount());
            ps.setString(8, rental.getStatus().name());
            ps.setTimestamp(9, java.sql.Timestamp.valueOf(rental.getBookedAt()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Creating rental failed; no ID was returned.");
    }

    public boolean hasOverlappingRental(int propertyId,
            LocalDate startDate, LocalDate endDate) throws SQLException {

        String sql = "SELECT rental_id FROM rentals "
                + "WHERE property_id = ? AND status = 'CONFIRMED' "
                + "AND start_date < ? AND end_date > ? LIMIT 1";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, propertyId);
            ps.setDate(2, java.sql.Date.valueOf(endDate));
            ps.setDate(3, java.sql.Date.valueOf(startDate));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Rental> findByBuyerId(int buyerId) throws SQLException {
        String sql = "SELECT * FROM rentals WHERE buyer_id = ? ORDER BY booked_at DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, buyerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rentals.add(mapRental(rs));
                }
            }
        }

        return rentals;
    }

    public List<Rental> findByOwnerId(int ownerId) throws SQLException {
        String sql = "SELECT * FROM rentals WHERE owner_id = ? ORDER BY booked_at DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rentals.add(mapRental(rs));
                }
            }
        }

        return rentals;
    }

    private Rental mapRental(ResultSet rs) throws SQLException {
        return new Rental(
                rs.getInt("rental_id"),
                rs.getInt("property_id"),
                rs.getInt("buyer_id"),
                rs.getInt("owner_id"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getBigDecimal("monthly_rent"),
                rs.getBigDecimal("total_amount"),
                RentalStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("booked_at").toLocalDateTime()
        );
    }
}
