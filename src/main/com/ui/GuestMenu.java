
package main.com.ui;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import main.com.models.Property;
import main.com.services.PropertyService;

public class GuestMenu {
    private Scanner sc;
    private PropertyService propertyService = new PropertyService();

    public GuestMenu(Scanner sc) {
        this.sc = sc;
    }

    public void showMenu() {
        try {
            List<Property> properties = propertyService.getAvailableProperties();

            System.out.println("\n========== AVAILABLE PROPERTIES ==========");

            if (properties.isEmpty()) {
                System.out.println("No properties are currently available.");
                return;
            }

            int count = Math.min(properties.size(), 5);

            for (int i = 0; i < count; i++) {
                Property p = properties.get(i);

                System.out.println("\nProperty ID: " + p.getPropertyId());
                System.out.println("Title: " + p.getTitle());
                System.out.println("Location: " + p.getCity() + ", " + p.getState());
                System.out.println("Type: " + p.getPropertyType());
                System.out.println("Listing: " + p.getListingType());
                System.out.println("Price: Rs. " + p.getPrice());
                System.out.println("----------------------------------------");
            }

            System.out.println("\nLogin or create an account to access property services.");

        } catch (SQLException e) {
            System.out.println("Unable to load properties: " + e.getMessage());
        }
    }
}
