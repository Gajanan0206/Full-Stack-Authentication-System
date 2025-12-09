package com.pravarthana.authify.Util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class OtpUtil {
    private final SecureRandom random = new SecureRandom();

    public String generateOtp(int digits) {
        int bound = (int) Math.pow(10, digits);
        int otp = random.nextInt(bound - bound/10) + bound/10; // ensures leading digit non-zero
        return String.valueOf(otp);
    }
}
