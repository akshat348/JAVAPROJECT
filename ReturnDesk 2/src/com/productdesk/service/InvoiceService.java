package com.productdesk.service;

import com.productdesk.dao.InvoiceDAO;
import com.productdesk.dao.ProductDAO;
import com.productdesk.exception.DatabaseException;
import com.productdesk.exception.InvoiceNotFoundException;
import com.productdesk.exception.ReturnException;
import com.productdesk.model.Invoice;
import com.productdesk.model.Product;

import java.time.LocalDate;
import java.util.List;

public class InvoiceService {
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public List<Invoice> listInvoices() throws DatabaseException {
        return invoiceDAO.findAll();
    }

    public List<Product> listProducts() throws DatabaseException {
        return productDAO.findAll();
    }

    public Product findProduct(int productId) throws DatabaseException {
        return productDAO.findById(productId);
    }

    public Invoice getInvoice(String invoiceNumber) throws ReturnException {
        Invoice invoice = invoiceDAO.findByNumber(invoiceNumber);
        if (invoice == null) {
            throw new InvoiceNotFoundException("Invoice '" + invoiceNumber + "' was not found.");
        }
        return invoice;
    }

    public void addInvoice(Invoice invoice) throws ReturnException {
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().trim().isEmpty()) {
            throw new ReturnException("Invoice number cannot be empty.");
        }
        if (invoice.getItems().isEmpty()) {
            throw new ReturnException("An invoice must contain at least one item.");
        }
        if (invoice.getPurchaseDate().isAfter(LocalDate.now())) {
            throw new ReturnException("Purchase date cannot be in the future.");
        }
        if (invoiceDAO.findByNumber(invoice.getInvoiceNumber()) != null) {
            throw new ReturnException("Invoice number already exists.");
        }
        invoiceDAO.insert(invoice);
    }
}
