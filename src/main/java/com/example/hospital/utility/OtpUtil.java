// src/main/java/com/example/hospital/utility/OtpUtil.java
package com.example.hospital.utility;

import java.security.SecureRandom; // Better for security than Random

public class OtpUtil {

    public static String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000); // Generates a 6-digit OTP
        return String.valueOf(otp);
    }
}