package com.venhancer.payment_service.dto.nomupay.request;



import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreditCardInfo {

    @JsonProperty("CreditCardNo")
    private String creditCardNo;

    @JsonProperty("OwnerName")
    private String ownerName;

    @JsonProperty("ExpireYear")
    private int expireYear;

    @JsonProperty("ExpireMonth")
    private int expireMonth;

    @JsonProperty("Cvv")
    private String cvv;

    @JsonProperty("Price")
    private int price;
}
