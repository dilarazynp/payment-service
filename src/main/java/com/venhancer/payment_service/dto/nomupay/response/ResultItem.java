package com.venhancer.payment_service.dto.nomupay.response;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

@Data
public class ResultItem {

    @JacksonXmlProperty(isAttribute = true)
    private String Key;

    @JacksonXmlProperty(isAttribute = true)
    private String Value;
}