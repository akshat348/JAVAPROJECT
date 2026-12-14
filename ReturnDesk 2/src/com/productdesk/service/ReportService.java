package com.productdesk.service;

import com.productdesk.dao.ReturnRequestDAO;
import com.productdesk.exception.DatabaseException;
import com.productdesk.model.ReturnRequest;
import com.productdesk.model.ReturnStatus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reports are built with HashMap + simple loops (no Stream API). */
public class ReportService {
    private final ReturnRequestDAO requestDAO = new ReturnRequestDAO();

    /** Product name -> number of return requests. */
    public Map<String, Integer> productWiseReturnFrequency() throws DatabaseException {
        Map<String, Integer> result = new HashMap<>();
        List<ReturnRequest> all = requestDAO.findAll();
        for (ReturnRequest r : all) {
            String key = r.getProductName();
            if (result.containsKey(key)) {
                result.put(key, result.get(key) + 1);
            } else {
                result.put(key, 1);
            }
        }
        return result;
    }

    /** Product name -> total money refunded. */
    public Map<String, Double> productWiseRefundTotals() throws DatabaseException {
        Map<String, Double> result = new HashMap<>();
        for (ReturnRequest r : requestDAO.findAll()) {
            if (r.getStatus() == ReturnStatus.REFUNDED) {
                double old = result.getOrDefault(r.getProductName(), 0.0);
                result.put(r.getProductName(), old + r.getRefundAmount());
            }
        }
        return result;
    }

    /** Rejection reason -> how many times it happened. */
    public Map<String, Integer> rejectionSummary() throws DatabaseException {
        Map<String, Integer> result = new HashMap<>();
        for (ReturnRequest r : requestDAO.findAll()) {
            if (r.getStatus() == ReturnStatus.REJECTED) {
                result.put(r.getDecisionReason(), result.getOrDefault(r.getDecisionReason(), 0) + 1);
            }
        }
        return result;
    }

    /** Status -> count (Pending / Approved / Rejected / Refunded / Exchanged). */
    public Map<ReturnStatus, Integer> statusSummary() throws DatabaseException {
        Map<ReturnStatus, Integer> result = new HashMap<>();
        for (ReturnRequest r : requestDAO.findAll()) {
            result.put(r.getStatus(), result.getOrDefault(r.getStatus(), 0) + 1);
        }
        return result;
    }
}
