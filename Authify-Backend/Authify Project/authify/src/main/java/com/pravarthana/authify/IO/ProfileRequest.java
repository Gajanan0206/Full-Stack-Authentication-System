package com.pravarthana.authify.IO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.aspectj.bridge.IMessage;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileRequest {
    @NotBlank(message = "Name Should Not Be Empty")
    private String name;
    @NotNull(message = "Email Should Not Be Empty")
    @Email(message = "Kindly Add Valid Email Address")
    private String email;
    @Size(min=6,message = "password must be at least 6 characters")
    private String password;
}
