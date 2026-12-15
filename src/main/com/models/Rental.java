package main.com.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import main.com.enums.RentalStatus;

public class Rental {

    private int rentalId;
    private int propertyId;
    private int buyerId;
    private int ownerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private BigDecimal totalAmount;
    private RentalStatus status;
    private LocalDateTime bookedAt;

    public Rental(int rentalId, int propertyId, int buyerId, int ownerId,
                  LocalDate startDate, LocalDate endDate,
                  BigDecimal monthlyRent, BigDecimal totalAmount,
                  RentalStatus status, LocalDateTime bookedAt) {

        if (propertyId <= 0 || buyerId <= 0 || ownerId <= 0) {
            throw new IllegalArgumentException("Invalid rental details");
        }

        if (buyerId == ownerId) {
            throw new IllegalArgumentException("Owner cannot rent their own property");
        }

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid rental dates");
        }

        if (monthlyRent == null || monthlyRent.compareTo(BigDecimal.ZERO) <= 0
                || totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid rental amount");
        }

        if (status == null || bookedAt == null) {
            throw new IllegalArgumentException("Rental status and booking date are required");
        }

        this.rentalId = rentalId;
        this.propertyId = propertyId;
        this.buyerId = buyerId;
        this.ownerId = ownerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
        this.totalAmount = totalAmount;
        this.status = status;
        this.bookedAt = bookedAt;
    }

    public int getRentalId() { return rentalId; }
    public int getPropertyId() { return propertyId; }
    public int getBuyerId() { return buyerId; }
    public int getOwnerId() { return ownerId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public RentalStatus getStatus() { return status; }
    public LocalDateTime getBookedAt() { return bookedAt; }
}