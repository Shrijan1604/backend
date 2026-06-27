package com.shrijan.simplebank.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankResponse {

    private  String responseCode;
    private String responseMessage;
    private AccountInfo accountInfo;
    private String accessToken;
    private String tokenType;
    private Long expiresIn;


}
