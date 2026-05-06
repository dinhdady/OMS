package com.delta.oms.service.impl;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.request.CreatePaymentRequest;
import com.delta.oms.dto.request.RefundPaymentRequest;
import com.delta.oms.dto.response.PaymentResponse;
import com.delta.oms.dto.response.PaymentSummaryResponse;
import com.delta.oms.entity.Order;
import com.delta.oms.entity.Payment;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import com.delta.oms.common.security.SecurityUtils;
import com.delta.oms.repository.OrderRepository;
import com.delta.oms.repository.PaymentRepository;
import com.delta.oms.service.IOrderService;
import com.delta.oms.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Payment service implementation with complete business logic
 * Handles payment creation, refunds, and payment tracking
 * Uses pessimistic locking for concurrent operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements IPaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final IOrderService orderService;

    @Override
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        log.info("Creating payment for order: {}, amount: {}", request.getOrderId(), request.getAmount());

        // 1. Load Order, kiểm tra status không phải CANCELLED/RETURNED
        Order order = orderRepository.findByIdWithLock(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));

        if (OrderStatus.CANCELLED.equals(order.getStatus()) || OrderStatus.RETURNED.equals(order.getStatus())) {
            throw new BusinessException("Không thể thanh toán cho đơn hàng đã hủy hoặc đã trả hàng");
        }

        // 2. Kiểm tra order.debtAmount > 0
        if (order.getDebtAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Đơn hàng đã thanh toán đủ");
        }

        // 3. Kiểm tra amount <= order.debtAmount
        if (request.getAmount().compareTo(order.getDebtAmount()) > 0) {
            throw new BusinessException(String.format(
                "Số tiền thanh toán (%s) vượt quá công nợ còn lại (%s)",
                request.getAmount(), order.getDebtAmount()));
        }

        // 4. Tạo Payment: status = SUCCESS, paidAt = now()
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(request.getAmount());
        payment.setMethod(request.getMethod());
        payment.setTransactionId(request.getTransactionRef());
        payment.setNote(request.getNote());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        payment.setCreatedBy(getCurrentUser());

        // 5. Update accumulated paid amount instead of overwriting it
        BigDecimal updatedPaidAmount = order.getPaidAmount().add(request.getAmount());
        orderService.updatePaidAmount(request.getOrderId(), updatedPaidAmount);

        // 6. Lưu Payment → trả về PaymentResponse
        Payment savedPayment = paymentRepository.save(payment);
        
        log.info("Payment created successfully: {}, amount: {}", savedPayment.getId(), savedPayment.getAmount());
        return convertToPaymentResponse(savedPayment);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId, RefundPaymentRequest request) {
        log.info("Refunding payment: {}, reason: {}", paymentId, request.getReason());

        // 1. Load Payment, kiểm tra status = SUCCESS
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        if (!PaymentStatus.SUCCESS.equals(payment.getPaymentStatus())) {
            throw new BusinessException("Chỉ hoàn tiền cho thanh toán thành công");
        }

        Order order = orderRepository.findByIdWithLock(payment.getOrder().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", payment.getOrder().getId()));

        // 3. Kiểm tra order.status = RETURNED hoặc CANCELLED
        if (!OrderStatus.RETURNED.equals(order.getStatus()) && !OrderStatus.CANCELLED.equals(order.getStatus())) {
            throw new BusinessException("Chỉ hoàn tiền khi đơn đã hủy hoặc trả hàng");
        }

        // 4. payment.status = REFUNDED
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        payment.setRefundReason(request.getReason());
        payment.setRefundedAt(LocalDateTime.now());

        // 5. order.paidAmount -= payment.amount
        BigDecimal newPaidAmount = order.getPaidAmount().subtract(payment.getAmount());
        order.setPaidAmount(newPaidAmount);

        // 6. order.debtAmount = order.totalAmount - order.paidAmount
        BigDecimal newDebtAmount = order.getTotalAmount().subtract(newPaidAmount);
        order.setDebtAmount(newDebtAmount);

        // 7. Cập nhật PaymentStatus của Order
        if (newPaidAmount.compareTo(BigDecimal.ZERO) == 0) {
            order.setPaymentStatus(PaymentStatus.UNPAID);
        } else if (newPaidAmount.compareTo(order.getTotalAmount()) < 0) {
            order.setPaymentStatus(PaymentStatus.PARTIAL);
        } else {
            order.setPaymentStatus(PaymentStatus.PAID);
        }

        // 8. Lưu → trả về PaymentResponse
        paymentRepository.save(payment);
        orderRepository.save(order);

        log.info("Payment refunded successfully: {}, amount: {}", payment.getId(), payment.getAmount());
        return convertToPaymentResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByOrder(Long orderId) {
        log.debug("Retrieving payments for order: {}", orderId);

        // Validate order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }

        List<Payment> payments = paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        
        return payments.stream()
                .map(this::convertToPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentSummaryResponse getPaymentSummaryByOrder(Long orderId) {
        log.debug("Retrieving payment summary for order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        List<PaymentResponse> payments = getPaymentsByOrder(orderId);

        PaymentSummaryResponse summary = new PaymentSummaryResponse();
        summary.setTotalAmount(order.getTotalAmount());
        summary.setPaidAmount(order.getPaidAmount());
        summary.setDebtAmount(order.getDebtAmount());
        summary.setPaymentStatus(order.getPaymentStatus());
        summary.setPayments(payments);

        return summary;
    }

    /**
     * Converts Payment entity to PaymentResponse
     * Maps all fields including audit information
     */
    private PaymentResponse convertToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setMethod(payment.getMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setNote(payment.getNote());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        response.setCreatedBy(payment.getCreatedBy());
        response.setRefundReason(payment.getRefundReason());
        response.setRefundedAt(payment.getRefundedAt());
        return response;
    }

    /**
     * Gets current user from security context
     * TODO: Implement proper security context retrieval
     */
    private String getCurrentUser() {
        // TODO: Implement proper security context retrieval
        return SecurityUtils.getCurrentUsername().orElse("system");
    }
}
