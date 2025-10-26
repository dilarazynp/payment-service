package com.venhancer.payment_service.dto.nomupay;

import lombok.Data;

@Data
public class CreatePaymentRequestDTO {

    private String orderId;
    private int priceInCents;
    private String currency;
    private int installment;

    private String cardNumber;
    private String cardOwnerName;
    private int expireYear;
    private int expireMonth;
    private String cvv;

    private String customerId;
    private String customerName;
    private String customerSurname;
    private String customerEmail;
}