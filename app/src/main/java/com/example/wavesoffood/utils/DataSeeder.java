package com.example.wavesoffood.utils;

import android.util.Log;
import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DataSeeder {
    private static final String TAG = "DataSeeder";
    private EnhancedDatabaseManager dbManager;

    public DataSeeder() {
        dbManager = EnhancedDatabaseManager.getInstance();
    }

    public void seedDatabase() {
        seedDatabase(null);
    }
    
    public void seedDatabase(SeedingCallback callback) {
        Log.d(TAG, "Starting database seeding...");
        
        // Seed in order to maintain relationships
        seedCategories();
        seedRestaurants();
        seedMenuItems();
        seedCoupons();
        seedSampleUsers();
        
        if (callback != null) {
            callback.onSeedingComplete();
        }
        
        Log.d(TAG, "Database seeding completed");
    }

    private void seedCategories() {
        List<Category> categories = Arrays.asList(
            new Category("cat_1", "Pizza", "Delicious pizzas with various toppings", 
                "https://example.com/pizza.jpg", true, 1),
            new Category("cat_2", "Burgers", "Juicy burgers with fresh ingredients", 
                "https://example.com/burger.jpg", true, 2),
            new Category("cat_3", "Indian", "Authentic Indian cuisine", 
                "https://example.com/indian.jpg", true, 3),
            new Category("cat_4", "Chinese", "Traditional Chinese dishes", 
                "https://example.com/chinese.jpg", true, 4),
            new Category("cat_5", "Desserts", "Sweet treats and desserts", 
                "https://example.com/dessert.jpg", true, 5),
            new Category("cat_6", "Beverages", "Refreshing drinks and beverages", 
                "https://example.com/drinks.jpg", true, 6)
        );

        for (Category category : categories) {
            // Save categories to database when method is available
            Log.d(TAG, "Category created: " + category.getName());
        }
    }

    private void seedRestaurants() {
        List<Restaurant> restaurants = Arrays.asList(
            createRestaurant("rest_1", "Pizza Palace", "Best pizzas in town", 
                "Italian, Pizza", "https://example.com/pizza_palace.jpg", 
                4.5f, 25, 2.5, true, 
                "123 Main St, Downtown", "9:00 AM - 11:00 PM"),
            
            createRestaurant("rest_2", "Burger King", "Home of the Whopper", 
                "American, Burgers", "https://example.com/burger_king.jpg", 
                4.2f, 20, 1.8, true, 
                "456 Oak Ave, City Center", "10:00 AM - 12:00 AM"),
            
            createRestaurant("rest_3", "Spice Garden", "Authentic Indian flavors", 
                "Indian, Vegetarian", "https://example.com/spice_garden.jpg", 
                4.7f, 35, 3.2, true, 
                "789 Curry Lane, Little India", "11:00 AM - 10:00 PM"),
            
            createRestaurant("rest_4", "Dragon Palace", "Traditional Chinese cuisine", 
                "Chinese, Asian", "https://example.com/dragon_palace.jpg", 
                4.3f, 30, 2.8, true, 
                "321 Bamboo St, Chinatown", "12:00 PM - 11:00 PM"),
            
            createRestaurant("rest_5", "Sweet Treats", "Desserts and coffee", 
                "Desserts, Coffee", "https://example.com/sweet_treats.jpg", 
                4.6f, 15, 1.5, true, 
                "654 Sugar Ave, Sweet District", "8:00 AM - 9:00 PM")
        );

        for (Restaurant restaurant : restaurants) {
            dbManager.saveRestaurant(restaurant, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Restaurant saved: " + restaurant.getName());
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to save restaurant: " + error);
                }
            });
        }
    }

    private Restaurant createRestaurant(String id, String name, String description, 
                                      String cuisine, String imageUrl, float rating, 
                                      int deliveryTime, double distance, boolean isOpen,
                                      String address, String hours) {
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(id);
        restaurant.setName(name);
        restaurant.setDescription(description);
        restaurant.setCuisineType(cuisine);
        restaurant.setImageUrl(imageUrl);
        restaurant.setRating(rating);
        restaurant.setDeliveryTime(deliveryTime);
        restaurant.setDistance(distance);
        restaurant.setOpen(isOpen);
        restaurant.setAddress(address);
        restaurant.setOperatingHours(hours);
        restaurant.setDeliveryFee(40.0);
        restaurant.setMinOrderAmount(150.0);
        return restaurant;
    }

    private void seedMenuItems() {
        // Pizza Palace Menu Items
        List<MenuItem> pizzaPalaceItems = Arrays.asList(
            createMenuItem("item_1", "rest_1", "Margherita Pizza", "Classic pizza with tomato, mozzarella, and basil", 
                299.0, 0, "Pizza", true, true, "https://example.com/margherita.jpg"),
            createMenuItem("item_2", "rest_1", "Pepperoni Pizza", "Pizza topped with pepperoni and cheese", 
                399.0, 50, "Pizza", false, true, "https://example.com/pepperoni.jpg"),
            createMenuItem("item_3", "rest_1", "Veggie Supreme", "Loaded with fresh vegetables", 
                449.0, 0, "Pizza", true, true, "https://example.com/veggie.jpg")
        );

        // Burger King Menu Items
        List<MenuItem> burgerKingItems = Arrays.asList(
            createMenuItem("item_4", "rest_2", "Whopper", "Flame-grilled beef patty with fresh ingredients", 
                249.0, 0, "Burgers", false, true, "https://example.com/whopper.jpg"),
            createMenuItem("item_5", "rest_2", "Chicken Burger", "Crispy chicken patty with lettuce and mayo", 
                199.0, 30, "Burgers", false, true, "https://example.com/chicken_burger.jpg"),
            createMenuItem("item_6", "rest_2", "Veggie Burger", "Plant-based patty with fresh veggies", 
                179.0, 20, "Burgers", true, true, "https://example.com/veggie_burger.jpg")
        );

        // Spice Garden Menu Items
        List<MenuItem> spiceGardenItems = Arrays.asList(
            createMenuItem("item_7", "rest_3", "Butter Chicken", "Creamy tomato-based chicken curry", 
                349.0, 0, "Main Course", false, true, "https://example.com/butter_chicken.jpg"),
            createMenuItem("item_8", "rest_3", "Paneer Tikka Masala", "Cottage cheese in spiced tomato gravy", 
                299.0, 0, "Main Course", true, true, "https://example.com/paneer_tikka.jpg"),
            createMenuItem("item_9", "rest_3", "Biryani", "Fragrant rice with spices and meat/vegetables", 
                399.0, 50, "Rice", false, true, "https://example.com/biryani.jpg")
        );

        // Save all menu items
        List<MenuItem> allItems = new ArrayList<>();
        allItems.addAll(pizzaPalaceItems);
        allItems.addAll(burgerKingItems);
        allItems.addAll(spiceGardenItems);

        for (MenuItem item : allItems) {
            dbManager.saveMenuItem(item, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Menu item saved: " + item.getName());
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to save menu item: " + error);
                }
            });
        }
    }

    private MenuItem createMenuItem(String id, String restaurantId, String name, String description,
                                  double price, double discount, String category, boolean isVeg,
                                  boolean isAvailable, String imageUrl) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setRestaurantId(restaurantId);
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setDiscount(discount);
        item.setCategory(category);
        item.setVeg(isVeg);
        item.setAvailable(isAvailable);
        item.setImageUrl(imageUrl);
        item.setRating(4.0f + (float)(Math.random() * 1.0)); // Random rating between 4.0-5.0
        item.setPreparationTime(15 + (int)(Math.random() * 20)); // Random prep time 15-35 mins
        return item;
    }

    private void seedCoupons() {
        List<Coupon> coupons = Arrays.asList(
            createCoupon("WELCOME50", "Welcome Offer", "Get 50% off on your first order", 
                Coupon.CouponType.PERCENTAGE, 50.0, 500.0, 100.0),
            createCoupon("FLAT100", "Flat ₹100 Off", "Flat ₹100 off on orders above ₹300", 
                Coupon.CouponType.FLAT_AMOUNT, 100.0, 300.0, 100.0),
            createCoupon("FREEDEL", "Free Delivery", "Free delivery on all orders", 
                Coupon.CouponType.FREE_DELIVERY, 0.0, 150.0, 40.0),
            createCoupon("SAVE20", "Save 20%", "Get 20% off on orders above ₹400", 
                Coupon.CouponType.PERCENTAGE, 20.0, 400.0, 150.0)
        );

        for (Coupon coupon : coupons) {
            // Save coupons to database when method is available
            Log.d(TAG, "Coupon created: " + coupon.getCode());
        }
    }

    private Coupon createCoupon(String code, String title, String description, 
                               Coupon.CouponType type, double value, double minOrderAmount, 
                               double maxDiscount) {
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setTitle(title);
        coupon.setDescription(description);
        coupon.setType(type);
        coupon.setValue(value);
        coupon.setMinOrderAmount(minOrderAmount);
        coupon.setMaxDiscount(maxDiscount);
        coupon.setActive(true);
        
        // Set validity for 30 days from now
        long currentTime = System.currentTimeMillis();
        coupon.setValidFrom(currentTime);
        coupon.setValidUntil(currentTime + (30L * 24 * 60 * 60 * 1000)); // 30 days
        
        return coupon;
    }

    private void seedSampleUsers() {
        List<User> users = Arrays.asList(
            createSampleUser("user_1", "john.doe@example.com", "John Doe", "+91 9876543210"),
            createSampleUser("user_2", "jane.smith@example.com", "Jane Smith", "+91 9876543211"),
            createSampleUser("user_3", "demo@wavesoffood.com", "Demo User", "+91 9999999999")
        );

        for (User user : users) {
            dbManager.saveUser(user, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Sample user saved: " + user.getEmail());
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to save sample user: " + error);
                }
            });
        }
    }

    private User createSampleUser(String id, String email, String name, String phone) {
        User user = new User();
        user.setUserId(id);
        user.setEmail(email);
        user.setName(name);
        user.setPhone(phone);
        user.setCity("Mumbai");
        user.setAddress("Sample Address, Mumbai");
        user.setLoginType("demo");
        user.setRegistrationDate(System.currentTimeMillis());
        user.setLastLoginDate(System.currentTimeMillis());
        user.setActive(true);
        return user;
    }

    // Method to seed sample orders for testing
    public void seedSampleOrders(String userId) {
        List<Order> orders = Arrays.asList(
            createSampleOrder("order_1", userId, "rest_1", "Pizza Palace", Order.OrderStatus.DELIVERED),
            createSampleOrder("order_2", userId, "rest_2", "Burger King", Order.OrderStatus.OUT_FOR_DELIVERY),
            createSampleOrder("order_3", userId, "rest_3", "Spice Garden", Order.OrderStatus.PREPARING)
        );

        for (Order order : orders) {
            dbManager.saveOrder(order, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Sample order saved: " + order.getOrderId());
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to save sample order: " + error);
                }
            });
        }
    }

    private Order createSampleOrder(String orderId, String userId, String restaurantId, 
                                   String restaurantName, Order.OrderStatus status) {
        Order order = new Order(userId, restaurantId, restaurantName);
        order.setOrderId(orderId);
        order.setStatus(status);
        order.setSubtotal(299.0);
        order.setDeliveryFee(40.0);
        order.setTaxes(15.0);
        order.setTotalAmount(354.0);
        order.setDeliveryAddress("123 Sample Address, Mumbai");
        order.setPaymentMethod("Online Payment");
        order.setSpecialInstructions("Please ring the bell");
        
        // Set estimated delivery time (1 hour from order time)
        long orderTime = System.currentTimeMillis() - (2 * 60 * 60 * 1000); // 2 hours ago
        order.setOrderTime(orderTime);
        order.setEstimatedDeliveryTime(orderTime + (60 * 60 * 1000)); // 1 hour later
        
        return order;
    }

    public static void initializeDatabase() {
        initializeDatabase(null);
    }
    
    public static void initializeDatabase(SeedingCallback callback) {
        DataSeeder seeder = new DataSeeder();
        seeder.seedDatabase(callback);
        Log.d(TAG, "Database initialization completed");
    }
    
    public interface SeedingCallback {
        void onSeedingComplete();
    }
}
