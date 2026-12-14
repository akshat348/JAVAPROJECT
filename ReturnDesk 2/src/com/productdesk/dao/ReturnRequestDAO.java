package com.productdesk.dao;

import com.productdesk.exception.DatabaseException;
import com.productdesk.model.ReturnRequest;
import com.productdesk.model.ReturnStatus;
import com.productdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReturnRequestDAO {

    private static final String BASE_SELECT =
            "SELECT r.return_id, r.invoice_item_id, i.invoice_number, p.product_name, ii.unit_price, "
          + "       r.request_date, r.requested_quantity, r.reason, r.status, r.decision_reason, "
          + "       COALESCE(f.amount, 0) AS refund_amount "
          + "FROM return_requests r "
          + "JOIN invoice_items ii ON r.invoice_item_id = ii.invoice_item_id "
          + "JOIN invoices i ON ii.invoice_id = i.invoice_id "
          + "JOIN products p ON ii.product_id = p.product_id "
          + "LEFT JOIN refunds f ON f.return_id = r.return_id ";

    /** Saves a new request (status PENDING) and returns the generated return id. */
    public int insert(ReturnRequest r) throws DatabaseException {
        String sql = "INSERT INTO return_requests "
                   + "(invoice_item_id, request_date, requested_quantity, reason, status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getInvoiceItemId());
            ps.setDate(2, Date.valueOf(r.getRequestDate()));
            ps.setInt(3, r.getRequestedQuantity());
            ps.setString(4, r.getReason());
            ps.setString(5, r.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save return request: " + e.getMessage(), e);
        }
    }

    /** Returns null if not found. */
    public ReturnRequest findById(int returnId) throws DatabaseException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE_SELECT + "WHERE r.return_id = ?")) {
            ps.setInt(1, returnId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load return request: " + e.getMessage(), e);
        }
        return null;
    }

    public List<ReturnRequest> findByStatus(ReturnStatus status) throws DatabaseException {
        List<ReturnRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     BASE_SELECT + "WHERE r.status = ? ORDER BY r.return_id")) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load requests: " + e.getMessage(), e);
        }
        return list;
    }

    public List<ReturnRequest> findAll() throws DatabaseException {
        List<ReturnRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE_SELECT + "ORDER BY r.return_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load requests: " + e.getMessage(), e);
        }
        return list;
    }

    /** Used for APPROVED / REJECTED decisions. */
    public void updateDecision(int returnId, ReturnStatus status, String decisionReason)
            throws DatabaseException {
        String sql = "UPDATE return_requests SET status = ?, decision_reason = ? WHERE return_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, decisionReason);
            ps.setInt(3, returnId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update decision: " + e.getMessage(), e);
        }
    }

    private ReturnRequest map(ResultSet rs) throws SQLException {
        ReturnRequest r = new ReturnRequest();
        r.setReturnId(rs.getInt("return_id"));
        r.setInvoiceItemId(rs.getInt("invoice_item_id"));
        r.setInvoiceNumber(rs.getString("invoice_number"));
        r.setProductName(rs.getString("product_name"));
        r.setUnitPrice(rs.getDouble("unit_price"));
        r.setRequestDate(rs.getDate("request_date").toLocalDate());
        r.setRequestedQuantity(rs.getInt("requested_quantity"));
        r.setReason(rs.getString("reason"));
        r.setStatus(ReturnStatus.valueOf(rs.getString("status")));
        r.setDecisionReason(rs.getString("decision_reason"));
        r.setRefundAmount(rs.getDouble("refund_amount"));
        return r;
    }
}
