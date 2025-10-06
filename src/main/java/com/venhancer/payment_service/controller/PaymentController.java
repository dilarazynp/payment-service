package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.dto.PaymentRequestDTO;
import com.venhancer.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handles payment-related operations such as initiating 3D secure payments.
 * All endpoints under /payment require authentication except for callback endpoints.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping("/directPayment")
    public ResponseEntity<String> directPayment(
            @RequestBody PaymentRequestDTO dto,
            @RequestHeader(value = "Authorization") String authHeader) {

        log.info("[PAYMENT] Direct payment request received (Authorization header: {})",
                (authHeader != null ? "present" : "missing"));

        String htmlForm = paymentService.doDirectPayment(dto, authHeader);

        log.info("[PAYMENT] Direct payment form successfully generated for user");

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(htmlForm);
    }
}
