package com.venhancer.payment_service.dto.nomupay.callback;

import lombok.Data;

@Data
public class PaymentCallbackDTO {


    private String OrderId;
    private String MPAY;

    private String StatusCode;

    private String ResultCode;
    private String ResultMessage;
    private String LastTransactionDate;
    private String MaskedCCNo;
    private String CCTokenId;
    private String ExtraParam;

    private String CurrencyCode;
    private String CustomerIPAddress;
    private String InstallmentCount;
    private String Price;

}