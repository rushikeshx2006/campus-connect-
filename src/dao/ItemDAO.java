package dao;

import connection.DBConnection;
import model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * ItemDAO - Data Access Object for Lost and Found Items
 * Implements full CRUD, search/filtering, and dashboard metric queries using PreparedStatement.
 */
public class ItemDAO {

    /**
     * Inserts a new lost or found item report into the database.
     *
     * @param item Item to insert
     * @return true if successfully inserted, false otherwise
     */
    public boolean addItem(Item item) {
        String sql = "INSERT INTO items (item_type, item_name, category, description, location, item_date, reported_by, status, user_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, item.getItemType());
            pstmt.setString(2, item.getItemName().trim());
            pstmt.setString(3, item.getCategory().trim());
            pstmt.setString(4, item.getDescription() != null ? item.getDescription().trim() : "");
            pstmt.setString(5, item.getLocation().trim());
            pstmt.setString(6, item.getItemDate().trim());
            pstmt.setString(7, item.getReportedBy().trim());
            pstmt.setString(8, item.getStatus().trim());
            
            if (item.getUserId() > 0) {
                pstmt.setInt(9, item.getUserId());
            } else {
                pstmt.setNull(9, Types.INTEGER);
            }

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ItemDAO] addItem Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(pstmt, conn);
        }
    }

    /**
     * Retrieves all reported items ordered from newest to oldest.
     *
     * @return List of all Item records
     */
    public List<Item> getAllItems() {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id, created_at " +
                     "FROM items ORDER BY item_id DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ItemDAO] getAllItems Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return list;
    }

    /**
     * Retrieves an item by its primary key ID.
     */
    public Item getItemById(int itemId) {
        String sql = "SELECT item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id, created_at " +
                     "FROM items WHERE item_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, itemId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToItem(rs);
            }
        } catch (SQLException e) {
            System.err.println("[ItemDAO] getItemById Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return null;
    }

    /**
     * Updates an existing item's details.
     *
     * @param item Item with updated values
     * @return true if updated successfully, false otherwise
     */
    public boolean updateItem(Item item) {
        String sql = "UPDATE items SET item_type = ?, item_name = ?, category = ?, description = ?, " +
                     "location = ?, item_date = ?, reported_by = ?, status = ? WHERE item_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, item.getItemType());
            pstmt.setString(2, item.getItemName().trim());
            pstmt.setString(3, item.getCategory().trim());
            pstmt.setString(4, item.getDescription() != null ? item.getDescription().trim() : "");
            pstmt.setString(5, item.getLocation().trim());
            pstmt.setString(6, item.getItemDate().trim());
            pstmt.setString(7, item.getReportedBy().trim());
            pstmt.setString(8, item.getStatus().trim());
            pstmt.setInt(9, item.getItemId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ItemDAO] updateItem Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(pstmt, conn);
        }
    }

    /**
     * Quick status update (e.g. mark as 'Returned' or 'Resolved').
     *
     * @param itemId Item primary key ID
     * @param newStatus New status value
     * @return true if updated successfully
     */
    public boolean updateStatus(int itemId, String newStatus) {
        String sql = "UPDATE items SET status = ? WHERE item_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newStatus.trim());
            pstmt.setInt(2, itemId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ItemDAO] updateStatus Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(pstmt, conn);
        }
    }

    /**
     * Deletes an item from the database.
     *
     * @param itemId ID of the item to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteItem(int itemId) {
        String sql = "DELETE FROM items WHERE item_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, itemId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ItemDAO] deleteItem Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(pstmt, conn);
        }
    }

    /**
     * Searches and filters items with multiple criteria.
     *
     * @param keyword  matching text in name, description, location, or reporter (optional)
     * @param category specific category or "All"
     * @param itemType 'Lost', 'Found', or "All"
     * @param status   'Lost', 'Found', 'Returned', 'Resolved', or "All"
     * @return filtered list of items
     */
    public List<Item> searchAndFilter(String keyword, String category, String itemType, String status) {
        List<Item> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id, created_at " +
                "FROM items WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(item_name) LIKE ? OR LOWER(description) LIKE ? OR LOWER(location) LIKE ? OR LOWER(reported_by) LIKE ?) ");
            String kwParam = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kwParam);
            params.add(kwParam);
            params.add(kwParam);
            params.add(kwParam);
        }

        if (category != null && !category.trim().isEmpty() && !category.equalsIgnoreCase("All Categories") && !category.equalsIgnoreCase("All")) {
            sql.append("AND category = ? ");
            params.add(category.trim());
        }

        if (itemType != null && !itemType.trim().isEmpty() && !itemType.equalsIgnoreCase("All Types") && !itemType.equalsIgnoreCase("All")) {
            sql.append("AND item_type = ? ");
            params.add(itemType.trim());
        }

        if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("All Statuses") && !status.equalsIgnoreCase("All")) {
            sql.append("AND status = ? ");
            params.add(status.trim());
        }

        sql.append("ORDER BY item_id DESC");

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ItemDAO] searchAndFilter Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return list;
    }

    /**
     * Retrieves the N most recently reported items for dashboard preview.
     */
    public List<Item> getRecentItems(int limit) {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id, created_at " +
                     "FROM items ORDER BY item_id DESC LIMIT ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ItemDAO] getRecentItems Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return list;
    }

    /**
     * Dashboard Metric: Count of total lost items.
     */
    public int getLostCount() {
        return getCountByQuery("SELECT COUNT(*) FROM items WHERE item_type = 'Lost'");
    }

    /**
     * Dashboard Metric: Count of total found items.
     */
    public int getFoundCount() {
        return getCountByQuery("SELECT COUNT(*) FROM items WHERE item_type = 'Found'");
    }

    /**
     * Dashboard Metric: Count of returned or resolved items.
     */
    public int getReturnedOrResolvedCount() {
        return getCountByQuery("SELECT COUNT(*) FROM items WHERE status IN ('Returned', 'Resolved')");
    }

    /**
     * Dashboard Metric: Total reported items.
     */
    public int getTotalCount() {
        return getCountByQuery("SELECT COUNT(*) FROM items");
    }

    /**
     * Helper to execute a single-scalar COUNT query.
     */
    private int getCountByQuery(String sql) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[ItemDAO] getCountByQuery Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return 0;
    }

    /**
     * Helper to map a ResultSet row to an Item model object.
     */
    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt("item_id"),
                rs.getString("item_type"),
                rs.getString("item_name"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getString("location"),
                rs.getString("item_date"),
                rs.getString("reported_by"),
                rs.getString("status"),
                rs.getInt("user_id"),
                rs.getString("created_at")
        );
    }
}
