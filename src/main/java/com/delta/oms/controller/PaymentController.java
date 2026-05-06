package com.delta.oms.controller;

import com.delta.oms.common.dto.ApiResponse;
import com.delta.oms.dto.request.CreatePaymentRequest;
import com.delta.oms.dto.request.RefundPaymentRequest;
import com.delta.oms.dto.response.PaymentResponse;
import com.delta.oms.dto.response.PaymentSummaryResponse;
import com.delta.oms.service.IPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SALES')")
public class PaymentController {

    private final IPaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment created successfully"));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody RefundPaymentRequest request) {
        PaymentResponse response = paymentService.refundPayment(paymentId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment refunded successfully"));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByOrder(@PathVariable Long orderId) {
        List<PaymentResponse> response = paymentService.getPaymentsByOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(response, "Payments retrieved successfully"));
    }

    @GetMapping("/order/{orderId}/summary")
    public ResponseEntity<ApiResponse<PaymentSummaryResponse>> getPaymentSummaryByOrder(@PathVariable Long orderId) {
        PaymentSummaryResponse response = paymentService.getPaymentSummaryByOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment summary retrieved successfully"));
    }
}
