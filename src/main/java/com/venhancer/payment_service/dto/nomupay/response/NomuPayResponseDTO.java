package com.venhancer.payment_service.dto.nomupay.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.List;

@Data
@JacksonXmlRootElement(localName = "Result")
public class NomuPayResponseDTO {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JsonProperty("Item")

    private List<ResultItem> items;

    public String findValueByKey(String key) {
        if (items == null) {
            return null;
        }
        return items.stream()
                .filter(item -> key.equals(item.getKey()))
                .findFirst()
                .map(ResultItem::getValue)
                .orElse(null);
    }
}