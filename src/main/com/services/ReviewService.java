
package main.com.services;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import main.com.dao.ReviewDAO;
import main.com.enums.UserRole;
import main.com.models.Property;
import main.com.models.Review;
import main.com.models.User;

public class ReviewService {
    private ReviewDAO reviewDAO = new ReviewDAO();
    private PropertyService propertyService = new PropertyService();

    public int addReview(User buyer, int propertyId, int rating, String comment)
            throws SQLException, Exception {

        if (buyer.getRole() != UserRole.BUYER) {
            throw new IllegalArgumentException("Only buyers can submit reviews");
        }

        Property property = propertyService.getPropertyById(propertyId);

        Review review = new Review(
                0,
                propertyId,
                buyer.getUserId(),
                property.getOwnerId(),
                rating,
                comment,
                LocalDateTime.now());

        return reviewDAO.addReview(review);
    }

    public List<Review> getPropertyReviews(int propertyId) throws SQLException {
        return reviewDAO.findByPropertyId(propertyId);
    }
}
