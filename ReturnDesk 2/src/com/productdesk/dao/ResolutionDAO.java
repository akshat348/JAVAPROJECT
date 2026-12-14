package com.productdesk.dao;

import com.productdesk.exception.DatabaseException;
import com.productdesk.model.ReturnStatus;
import com.productdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Refund / Exchange records. Each method does TWO things (insert record + update status)
 * inside ONE transaction, so a request is never marked REFUNDED without a refund record.
 */
public class ResolutionDAO {

    public void completeRefund(int returnId, double amount, String method, String referenceNo)
            throws DatabaseException {
        String insertSql = "INSERT INTO refunds (return_id, amount, method, reference_no) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE return_requests SET status = ? WHERE return_id = ?";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, returnId);
                ps.setDouble(2, amount);
                ps.setString(3, method);
                ps.setString(4, referenceNo);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setString(1, ReturnStatus.REFUNDED.name());
                ps.setInt(2, returnId);
                ps.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new DatabaseException("Could not complete refund: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    public void completeExchange(int returnId, int replacementProductId, int quantity, String notes)
            throws DatabaseException {
        String insertSql = "INSERT INTO exchanges (return_id, replacement_product_id, quantity, notes) "
                         + "VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE return_requests SET status = ? WHERE return_id = ?";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, returnId);
                ps.setInt(2, replacementProductId);
                ps.setInt(3, quantity);
                ps.setString(4, notes);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setString(1, ReturnStatus.EXCHANGED.name());
                ps.setInt(2, returnId);
                ps.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new DatabaseException("Could not complete exchange: " + e.getMessage(), e);
        } finally {
            closeQuietly(con);
        }
    }

    private void rollbackQuietly(Connection con) {
        try {
            if (con != null) con.rollback();
        } catch (SQLException ignored) { }
    }

    private void closeQuietly(Connection con) {
        try {
            if (con != null) con.close();
        } catch (SQLException ignored) { }
    }
}
