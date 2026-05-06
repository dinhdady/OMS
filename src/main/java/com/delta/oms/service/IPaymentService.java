package com.delta.oms.service;

import com.delta.oms.dto.request.CreatePaymentRequest;
import com.delta.oms.dto.request.RefundPaymentRequest;
import com.delta.oms.dto.response.PaymentResponse;
import com.delta.oms.dto.response.PaymentSummaryResponse;

import java.util.List;

/**
 * Service interface for payment management operations
 * Handles payment creation, refunds, and payment tracking
 * Integrates with OrderService for payment amount updates
 */
public interface IPaymentService {

    /**
     * Creates a new payment for an order
     * Validates order status and payment amount constraints
     * Updates order paid amount through OrderService integration
     * 
     * @param request Payment creation request with order details
     * @return PaymentResponse with created payment information
     * @throws BusinessException if order status invalid or payment amount exceeds debt
     * @throws ResourceNotFoundException if order not found
     */
    PaymentResponse createPayment(CreatePaymentRequest request);

    /**
     * Refunds an existing payment
     * Uses pessimistic locking to prevent concurrent modifications
     * Updates order payment status and debt amounts
     * 
     * @param paymentId ID of the payment to refund
     * @param request Refund details with reason
     * @return PaymentResponse with updated payment information
     * @throws BusinessException if payment status invalid or order not eligible for refund
     * @throws ResourceNotFoundException if payment or order not found
     */
    PaymentResponse refundPayment(Long paymentId, RefundPaymentRequest request);

    /**
     * Retrieves all payments for a specific order
     * Provides complete payment history for order tracking
     * 
     * @param orderId ID of the order to retrieve payments for
     * @return List of PaymentResponse objects for the order
     * @throws ResourceNotFoundException if order not found
     */
    List<PaymentResponse> getPaymentsByOrder(Long orderId);

    /**
     * Retrieves payment summary for an order
     * Includes payment status, totals, and detailed payment list
     * Used for order detail views and payment tracking
     * 
     * @param orderId ID of the order to get payment summary for
     * @return PaymentSummaryResponse with complete payment information
     * @throws ResourceNotFoundException if order not found
     */
    PaymentSummaryResponse getPaymentSummaryByOrder(Long orderId);
}
