package com.venhancer.payment_service.dto.nomupay.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

@Data
@JacksonXmlRootElement(localName = "INPUT")
public class NomuPayRequestDTO {

    @JsonProperty("ServiceType")
    private String serviceType = "CCProxy";

    @JsonProperty("OperationType")
    private String operationType = "Sale3DSEC";

    @JsonProperty("Token")
    private Token token;

    @JsonProperty("CreditCardInfo")
    private CreditCardInfo creditCardInfo;

    @JsonProperty("CustomerInfo")
    private CustomerInfo customerInfo;

    @JsonProperty("Language")
    private String language;

    @JsonProperty("CardTokenization")
    private CardTokenization cardTokenization;

    @JsonProperty("MPAY")
    private String mpay;

    @JsonProperty("CurrencyCode")
    private String currencyCode;

    @JsonProperty("Port")
    private String port;

    @JsonProperty("IPAddress")
    private String ipAddress;

    @JsonProperty("PaymentContent")
    private String paymentContent;

    @JsonProperty("InstallmentCount")
    private int installmentCount;

    @JsonProperty("ErrorURL")
    private String errorURL;

    @JsonProperty("SuccessURL")
    private String successURL;

    @JsonProperty("Description")
    private String description;

    @JsonProperty("ExtraParam")
    private String extraParam;

    @JsonProperty("PaymentTypeId")
    private Integer paymentTypeId;
}