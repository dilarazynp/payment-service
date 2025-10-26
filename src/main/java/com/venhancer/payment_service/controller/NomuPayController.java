package com.venhancer.payment_service.controller;

import com.venhancer.payment_service.config.NomuPayConfig;
import com.venhancer.payment_service.dto.nomupay.CreatePaymentRequestDTO;
import com.venhancer.payment_service.dto.nomupay.callback.PaymentCallbackDTO;
import com.venhancer.payment_service.service.NomuPayPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/payment/nomupay")
@RequiredArgsConstructor
@Slf4j
public class NomuPayController {

    private final NomuPayPaymentService nomuPayPaymentService;
    private final NomuPayConfig nomuPayConfig;

    @PostMapping(value = "/initiate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Map<String, String>>> initiatePayment(
            @RequestBody CreatePaymentRequestDTO requestDto,
            HttpServletRequest request) {

        log.info("Yüklenen Konfigürasyon Değerleri: {}", nomuPayConfig);

        String customerIp = "127.0.0.1";

        log.info("NomuPay ödeme başlatma isteği alındı. Sipariş ID: {}", requestDto.getOrderId());

        return nomuPayPaymentService.initiate3DPayment(requestDto, customerIp)
                .map(redirectUrl ->
                        ResponseEntity.ok(Map.of("redirectUrl", redirectUrl))
                )
                .onErrorResume(initiationError -> {
                    log.error("Ödeme başlatılamadı. Sipariş ID: {}. Hata Mesajı: {}", requestDto.getOrderId(), initiationError.getMessage(), initiationError);
                    return Mono.just(ResponseEntity
                            .status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("error", initiationError.getMessage())));
                });
    }


    @PostMapping(value = "/callback/success", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<ResponseEntity<Void>> handleSuccessCallback(PaymentCallbackDTO callbackDto) {

        log.info("NomuPay BAŞARILI callback alındı. MPAY (Sipariş ID): {}", callbackDto.getMPAY());
        return nomuPayPaymentService.handlePaymentCallback(callbackDto)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorResume(processingError -> {
                    log.error("BAŞARILI callback işlenirken HATA oluştu. MPAY: {}. Hata: {}", callbackDto.getMPAY(), processingError.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @PostMapping(value = "/callback/error", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<ResponseEntity<Void>> handleErrorCallback(PaymentCallbackDTO callbackDto) {

        log.warn("NomuPay BAŞARISIZ callback alındı. MPAY (Sipariş ID): {}. Hata Kodu: {}, Mesaj: {}",
                callbackDto.getMPAY(), callbackDto.getResultCode(), callbackDto.getResultMessage());
        return nomuPayPaymentService.handlePaymentCallback(callbackDto)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorResume(processingError -> {
                    log.error("BAŞARISIZ callback işlenirken HATA oluştu. MPAY: {}. Hata: {}", callbackDto.getMPAY(), processingError.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

}
