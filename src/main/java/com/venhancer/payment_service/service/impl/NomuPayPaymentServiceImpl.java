package com.venhancer.payment_service.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.venhancer.payment_service.config.NomuPayConfig;
import com.venhancer.payment_service.dto.nomupay.CreatePaymentRequestDTO;
import com.venhancer.payment_service.dto.nomupay.callback.PaymentCallbackDTO;
import com.venhancer.payment_service.dto.nomupay.request.*;
import com.venhancer.payment_service.dto.nomupay.response.NomuPayResponseDTO;
import com.venhancer.payment_service.service.NomuPayPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


@Service
@Slf4j
@RequiredArgsConstructor
public class NomuPayPaymentServiceImpl implements NomuPayPaymentService {


    @Qualifier("nomuPayWebClient")
    private final WebClient nomuPayWebClient;

    private final XmlMapper xmlMapper;

    private final NomuPayConfig nomuPayConfig;


    @Override
    public Mono<String> initiate3DPayment(CreatePaymentRequestDTO paymentRequest, String customerIp) {

        NomuPayRequestDTO requestDTO = buildRequestDto(paymentRequest, customerIp);

        Mono<String> xmlRequestMono = serializeToXml(requestDTO);

        return xmlRequestMono.flatMap(xmlRequest ->
                nomuPayWebClient.post()
                        .contentType(MediaType.valueOf("text/xml;charset=ISO-8859-9"))
                        .bodyValue(xmlRequest)
                        .retrieve()
                        .bodyToMono(String.class)
                        .flatMap(this::parseAndHandleResponse)
        );
    }

    @Override
    public Mono<Void> handlePaymentCallback(PaymentCallbackDTO callbackDTO) {
        log.info("NomuPay Callback alındı. OrderId (MPAY): {}", callbackDTO.getMPAY());
        log.debug("Callback DTO: {}", callbackDTO);

        String orderId = callbackDTO.getMPAY();
        String statusCode = callbackDTO.getStatusCode();

        return Mono.empty();
    }


    private Mono<String> parseAndHandleResponse(String xmlResponse) {
        try {
            log.debug("NomuPay XML Response: {}", xmlResponse);

            NomuPayResponseDTO responseDTO = xmlMapper.readValue(xmlResponse, NomuPayResponseDTO.class);

            String statusCode = responseDTO.findValueByKey("StatusCode");

            if ("0".equals(statusCode)) {

                String redirectUrl = responseDTO.findValueByKey("RedirectUrl");
                if (redirectUrl == null || redirectUrl.isBlank()) {
                    log.error("StatusCode 0 ama RedirectUrl boş geldi!");
                    return Mono.error(new RuntimeException("Geçersiz API cevabı: RedirectUrl boş."));
                }
                log.info("3D Secure URL alındı.");
                return Mono.just(redirectUrl);

            } else {

                String errorMessage = responseDTO.findValueByKey("ResultMessage");
                log.error("NomuPay API Hatası (StatusCode: {}): {}", statusCode, errorMessage);
                return Mono.error(new RuntimeException("Ödeme başlatılamadı: " + errorMessage));
            }

        } catch (JsonProcessingException parsingException) {
            log.error("Gelen XML Parse Hatası!", parsingException);
            return Mono.error(new RuntimeException("API cevabı anlaşılamadı", parsingException));
        }
    }

    private Mono<String> serializeToXml(Object requestDTO) {
        try {
            String xmlRequest = xmlMapper.writeValueAsString(requestDTO);
            log.debug("NomuPay XML İsteği: {}", xmlRequest);
            return Mono.just(xmlRequest);
        } catch (JsonProcessingException serializationException) {
            log.error("XML Serialization hatası!", serializationException);
            return Mono.error(new RuntimeException("XML oluşturulamadı", serializationException));
        }
    }

    private NomuPayRequestDTO buildRequestDto(CreatePaymentRequestDTO paymentRequest, String customerIp) {

        NomuPayRequestDTO request = new NomuPayRequestDTO();

        request.setToken(new Token(nomuPayConfig.getUserCode(), nomuPayConfig.getPin()));
        request.setLanguage(nomuPayConfig.getLanguage());

        request.setSuccessURL(nomuPayConfig.getSuccessUrl());
        request.setErrorURL(nomuPayConfig.getErrorUrl());

        request.setServiceType("CCProxy");
        request.setOperationType("Sale3DSEC");

        request.setMpay(paymentRequest.getOrderId());
        request.setIpAddress(customerIp);
        request.setCurrencyCode(paymentRequest.getCurrency());
        request.setInstallmentCount(paymentRequest.getInstallment());
        request.setPaymentContent("Siparis No: " + paymentRequest.getOrderId());

        CreditCardInfo cardInfo = new CreditCardInfo();
        cardInfo.setPrice(paymentRequest.getPriceInCents());
        cardInfo.setCreditCardNo(paymentRequest.getCardNumber());
        cardInfo.setOwnerName(paymentRequest.getCardOwnerName());
        cardInfo.setExpireYear(paymentRequest.getExpireYear());
        cardInfo.setExpireMonth(paymentRequest.getExpireMonth());
        cardInfo.setCvv(paymentRequest.getCvv());
        request.setCreditCardInfo(cardInfo);

        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setCustomerName(paymentRequest.getCustomerName());
        customerInfo.setCustomerSurname(paymentRequest.getCustomerSurname());
        customerInfo.setCustomerEmail(paymentRequest.getCustomerEmail());
        request.setCustomerInfo(customerInfo);

        return request;
    }

}