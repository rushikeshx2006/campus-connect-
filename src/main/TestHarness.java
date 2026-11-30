package main;

import connection.DBConnection;
import dao.ItemDAO;
import dao.UserDAO;
import model.Item;
import model.User;

import java.util.List;

/**
 * TestHarness - Automated verification suite for CampusConnect.
 * Verifies all JDBC queries, PreparedStatement executions, and DAO operations.
 */
public class TestHarness {

    private static int testsRun = 0;
    private static int testsPassed = 0;

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println(" 🧪 CampusConnect - Automated Database & DAO Test Suite");
        System.out.println("===============================================================");

        UserDAO userDAO = new UserDAO();
        ItemDAO itemDAO = new ItemDAO();

        // 1. Test Database Connectivity
        runTest("Database Connection", () -> {
            boolean connected = DBConnection.testConnection();
            System.out.println("   Active DB: " + DBConnection.getActiveDbType());
            return connected;
        });

        // 2. Test User Registration
        String testUsername = "test_student_" + System.currentTimeMillis();
        User testUser = new User("Test Student", "test@campus.edu", testUsername, "pass123");
        runTest("UserDAO - Register New User", () -> userDAO.registerUser(testUser));

        // 3. Test Username Taken Check
        runTest("UserDAO - Check Username Exists", () -> userDAO.isUsernameTaken(testUsername));

        // 4. Test User Login
        runTest("UserDAO - Authenticate Registered User", () -> {
            User logged = userDAO.loginUser(testUsername, "pass123");
            return logged != null && logged.getName().equals("Test Student");
        });

        // 5. Test Invalid Login Rejection
        runTest("UserDAO - Reject Invalid Password", () -> {
            User logged = userDAO.loginUser(testUsername, "wrongpassword");
            return logged == null;
        });

        // 6. Test Default Seeded Admin Login
        runTest("UserDAO - Seeded Admin Login (admin / admin123)", () -> {
            User admin = userDAO.loginUser("admin", "admin123");
            return admin != null;
        });

        // 7. Test Add Lost Item
        Item lostItem = new Item("Lost", "MacBook Air M2", "Electronics", "Midnight Blue with scratch on bottom", "Library 3rd Floor", "2026-11-20", "Test Student", "Lost", 1);
        runTest("ItemDAO - Insert Lost Item", () -> itemDAO.addItem(lostItem));

        // 8. Test Add Found Item
        Item foundItem = new Item("Found", "Scientific Notebook", "Books & Notes", "Hardbound lab journal with Physics formulas", "Physics Lab B", "2026-11-20", "Test Student", "Found", 1);
        runTest("ItemDAO - Insert Found Item", () -> itemDAO.addItem(foundItem));

        // 9. Test Get All Items
        runTest("ItemDAO - Retrieve All Items", () -> {
            List<Item> items = itemDAO.getAllItems();
            System.out.println("   Total items currently in DB: " + items.size());
            return items != null && !items.isEmpty();
        });

        // 10. Test Search Items by Keyword
        runTest("ItemDAO - Search Keyword 'MacBook'", () -> {
            List<Item> results = itemDAO.searchAndFilter("MacBook", "All Categories", "All Types", "All Statuses");
            return results != null && !results.isEmpty() && results.get(0).getItemName().contains("MacBook");
        });

        // 11. Test Filter by Category
        runTest("ItemDAO - Filter by Category 'Electronics'", () -> {
            List<Item> results = itemDAO.searchAndFilter("", "Electronics", "All Types", "All Statuses");
            return results != null && !results.isEmpty();
        });

        // 12. Test Update Item Details
        final int[] targetIdHolder = new int[1];
        runTest("ItemDAO - Update Item Details", () -> {
            List<Item> results = itemDAO.searchAndFilter("MacBook", "All Categories", "All Types", "All Statuses");
            if (results.isEmpty()) return false;
            Item target = results.get(0);
            targetIdHolder[0] = target.getItemId();

            target.setItemName("MacBook Air M2 (Silver Sleeve)");
            target.setDescription("Updated: Owner contacted library desk.");
            return itemDAO.updateItem(target);
        });

        // 13. Test Quick Status Update to 'Returned'
        runTest("ItemDAO - Update Status to 'Returned'", () -> {
            if (targetIdHolder[0] <= 0) return false;
            return itemDAO.updateStatus(targetIdHolder[0], "Returned");
        });

        // 14. Test Metric Counts
        runTest("ItemDAO - Validate Metric Queries", () -> {
            int lost = itemDAO.getLostCount();
            int found = itemDAO.getFoundCount();
            int resolved = itemDAO.getReturnedOrResolvedCount();
            int total = itemDAO.getTotalCount();
            System.out.println("   Counts -> Lost: " + lost + " | Found: " + found + " | Resolved/Returned: " + resolved + " | Total: " + total);
            return total >= (lost + found - resolved); // basic sanity
        });

        // 15. Test Delete Item
        runTest("ItemDAO - Delete Test Item", () -> {
            if (targetIdHolder[0] <= 0) return false;
            return itemDAO.deleteItem(targetIdHolder[0]);
        });

        // Print Final Summary
        System.out.println("===============================================================");
        System.out.println(" 📊 TEST SUMMARY: " + testsPassed + " / " + testsRun + " Passed (" + (testsPassed == testsRun ? "100% SUCCESS" : "FAILURES DETECTED") + ")");
        System.out.println("===============================================================");

        if (testsPassed == testsRun) {
            System.out.println("🎉 All CRUD operations and database queries verified successfully!");
        } else {
            System.exit(1);
        }
    }

    private static void runTest(String testName, TestCallable callable) {
        testsRun++;
        try {
            boolean ok = callable.call();
            if (ok) {
                testsPassed++;
                System.out.println("  [PASS] " + testName);
            } else {
                System.err.println("  [FAIL] " + testName + " (Returned false)");
            }
        } catch (Exception e) {
            System.err.println("  [FAIL] " + testName + " (Exception: " + e.getMessage() + ")");
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    interface TestCallable {
        boolean call() throws Exception;
    }
}
