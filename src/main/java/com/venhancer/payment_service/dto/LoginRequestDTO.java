package com.venhancer.payment_service.dto;

import lombok.Data;

@Data
public class LoginRequestDTO {
    private String phoneNumber;
    private String password;
}
