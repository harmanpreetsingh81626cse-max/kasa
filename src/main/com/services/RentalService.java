package main.com.services;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import main.com.dao.RentalDAO;
import main.com.enums.ListingType;
import main.com.enums.PropertyStatus;
import main.com.enums.RentalStatus;
import main.com.enums.UserRole;
import main.com.exceptions.PropertyNotFoundException;
import main.com.models.Property;
import main.com.models.Rental;
import main.com.models.User;

public class RentalService {

    private final RentalDAO rentalDAO = new RentalDAO();
    private final PropertyService propertyService = new PropertyService();

    public int bookRental(User buyer, int propertyId,
                          LocalDate startDate, int months)
            throws SQLException, PropertyNotFoundException {

        if (buyer == null || buyer.getRole() != UserRole.BUYER) {
            throw new IllegalArgumentException("Only buyers can book rentals");
        }

        if (months <= 0 || startDate == null
                || startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid rental dates or duration");
        }

        Property property = propertyService.getPropertyById(propertyId);

        if (property.getListingType() != ListingType.RENT) {
            throw new IllegalArgumentException("This property is not listed for rent");
        }

        if (property.getStatus() != PropertyStatus.AVAILABLE) {
            throw new IllegalArgumentException("Property is not available");
        }

        if (property.getOwnerId() == buyer.getUserId()) {
            throw new IllegalArgumentException("You cannot rent your own property");
        }

        LocalDate endDate = startDate.plusMonths(months);

        if (rentalDAO.hasOverlappingRental(propertyId, startDate, endDate)) {
            throw new IllegalArgumentException(
                    "Property is already booked for these dates");
        }

        BigDecimal monthlyRent = property.getPrice();
        BigDecimal totalAmount = monthlyRent.multiply(BigDecimal.valueOf(months));

        Rental rental = new Rental(
                0,
                propertyId,
                buyer.getUserId(),
                property.getOwnerId(),
                startDate,
                endDate,
                monthlyRent,
                totalAmount,
                RentalStatus.CONFIRMED,
                LocalDateTime.now());

        return rentalDAO.addRental(rental);
    }

    public List<Rental> getBuyerRentals(int buyerId) throws SQLException {
        if (buyerId <= 0) {
            throw new IllegalArgumentException("Invalid buyer ID");
        }

        return rentalDAO.findByBuyerId(buyerId);
    }

    public List<Rental> getOwnerRentals(int ownerId) throws SQLException {
        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID");
        }

        return rentalDAO.findByOwnerId(ownerId);
    }
}
