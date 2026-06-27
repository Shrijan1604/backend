package com.shrijan.simplebank.dto;


import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginDto {

   private String email;
   private String password;
}
