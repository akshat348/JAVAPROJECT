package com.productdesk.dao;

import com.productdesk.exception.DatabaseException;
import com.productdesk.model.Invoice;
import com.productdesk.model.InvoiceItem;
import com.productdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    /** Invoice headers only (no items) - used for the invoice list. */
    public List<Invoice> findAll() throws DatabaseException {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT invoice_id, invoice_number, customer_name, purchase_date "
                   + "FROM invoices ORDER BY invoice_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Invoice(rs.getInt("invoice_id"), rs.getString("invoice_number"),
                        rs.getString("customer_name"), rs.getDate("purchase_date").toLocalDate()));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load invoices: " + e.getMessage(), e);
        }
        return list;
    }

    /** Invoice with all its items. Returns null if not found. */
    public Invoice findByNumber(String invoiceNumber) throws DatabaseException {
        String headerSql = "SELECT invoice_id, invoice_number, customer_name, purchase_date "
                         + "FROM invoices WHERE invoice_number = ?";
        // used_qty = quantity already returned or reserved by any non-rejected request
        String itemSql =
                "SELECT ii.invoice_item_id, ii.product_id, p.product_name, p.returnable, "
              + "       ii.quantity, ii.unit_price, "
              + "       COALESCE((SELECT SUM(r.requested_quantity) FROM return_requests r "
              + "                 WHERE r.invoice_item_id = ii.invoice_item_id "
              + "                   AND r.status <> 'REJECTED'), 0) AS used_qty "
              + "FROM invoice_items ii JOIN products p ON ii.product_id = p.product_id "
              + "WHERE ii.invoice_id = ? ORDER BY ii.invoice_item_id";
        try (Connection con = DBConnection.getConnection()) {
            Invoice invoice = null;
            try (PreparedStatement ps = con.prepareStatement(headerSql)) {
                ps.setString(1, invoiceNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        invoice = new Invoice(rs.getInt("invoice_id"), rs.getString("invoice_number"),
                                rs.getString("customer_name"), rs.getDate("purchase_date").toLocalDate());
                    }
                }
            }
            if (invoice == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                ps.setInt(1, invoice.getInvoiceId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        invoice.addItem(new InvoiceItem(
                                rs.getInt("invoice_item_id"), rs.getInt("product_id"),
                                rs.getString("product_name"), rs.getBoolean("returnable"),
                                rs.getInt("quantity"), rs.getDouble("unit_price"),
                                rs.getInt("used_qty")));
                    }
                }
            }
            return invoice;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load invoice: " + e.getMessage(), e);
        }
    }

    /** Saves invoice + its items in ONE transaction (all or nothing). */
    public void insert(Invoice invoice) throws DatabaseException {
        String invSql = "INSERT INTO invoices (invoice_number, customer_name, purchase_date) VALUES (?, ?, ?)";
        String itemSql = "INSERT INTO invoice_items (invoice_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int newId;
            try (PreparedStatement ps = con.prepareStatement(invSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, invoice.getInvoiceNumber());
                ps.setString(2, invoice.getCustomerName());
                ps.setDate(3, Date.valueOf(invoice.getPurchaseDate()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    newId = keys.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                for (InvoiceItem item : invoice.getItems()) {
                    ps.setInt(1, newId);
                    ps.setInt(2, item.getProductId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getUnitPrice());
                    ps.executeUpdate();
                }
            }
            con.commit();
        } catch (SQLException e) {
            rollbackQuietly(con);
            throw new DatabaseException("Could not save invoice: " + e.getMessage(), e);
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
