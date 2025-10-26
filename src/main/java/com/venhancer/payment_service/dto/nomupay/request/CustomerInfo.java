package com.venhancer.payment_service.dto.nomupay.request;



import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CustomerInfo {

    @JsonProperty("CustomerName")
    private String customerName;

    @JsonProperty("CustomerSurname")
    private String customerSurname;

    @JsonProperty("CustomerEmail")
    private String customerEmail;
}