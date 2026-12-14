package com.productdesk.dao;

import com.productdesk.exception.DatabaseException;
import com.productdesk.model.Product;
import com.productdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> findAll() throws DatabaseException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT product_id, product_name, category, returnable FROM products ORDER BY product_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Product(rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("category"), rs.getBoolean("returnable")));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load products: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns null if the product does not exist. */
    public Product findById(int productId) throws DatabaseException {
        String sql = "SELECT product_id, product_name, category, returnable FROM products WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Product(rs.getInt("product_id"), rs.getString("product_name"),
                            rs.getString("category"), rs.getBoolean("returnable"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not find product: " + e.getMessage(), e);
        }
        return null;
    }
}
