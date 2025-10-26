package com.venhancer.payment_service.dto.nomupay.request;



import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CardTokenization {

    @JsonProperty("RequestType")
    private int requestType;

    @JsonProperty("CustomerId")
    private String customerId;

    @JsonProperty("ValidityPeriod")
    private int validityPeriod = 0;
    @JsonProperty("CCTokenId")
    private String ccTokenId;
}