package com.venhancer.payment_service.dto.nomupay.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Token {

    @JsonProperty("UserCode")
    private String userCode;

    @JsonProperty("Pin")
    private String pin;
}