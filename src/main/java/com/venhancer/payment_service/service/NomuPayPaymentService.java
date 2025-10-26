package com.venhancer.payment_service.service;



import com.venhancer.payment_service.dto.nomupay.CreatePaymentRequestDTO;
import com.venhancer.payment_service.dto.nomupay.callback.PaymentCallbackDTO;
import reactor.core.publisher.Mono;

public interface NomuPayPaymentService {

    Mono<String> initiate3DPayment(CreatePaymentRequestDTO paymentRequest, String customerIp);

    Mono<Void> handlePaymentCallback(PaymentCallbackDTO callbackDTO);
}