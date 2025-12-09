package com.pravarthana.authify.Service;

import com.pravarthana.authify.Util.OtpUtil;
import com.pravarthana.authify.IO.ProfileRequest;
import com.pravarthana.authify.IO.ProfileResponse;
import com.pravarthana.authify.Repository.UserRepository;
import com.pravarthana.authify.Entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final OtpUtil otpUtil;

    // OTP Time (10 minutes)
    private final long VERIFY_OTP_TTL = 1000L * 60 * 10;
    private final long RESET_OTP_TTL = 1000L * 60 * 10;

    @Override
    public ProfileResponse createProfile(ProfileRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email Already Exists");
        }

        // Build user entity
        UserEntity newUser = UserEntity.builder()
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .isAccountVerified(false)
                .build();

        String otp = otpUtil.generateOtp(6);
        newUser.setVerifyOtp(otp);
        newUser.setVerifyOtpExpireAt(System.currentTimeMillis() + VERIFY_OTP_TTL);

        newUser = userRepository.save(newUser);

        mailService.sendSimpleEmail(
                newUser.getEmail(),
                "Verify your Authify account",
                "Your verification OTP is: " + otp + "\n(Valid for 10 minutes)"
        );

        return convertToProfileResponse(newUser);
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        try {
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (user.getVerifyOtp() == null || !user.getVerifyOtp().equals(otp)) {
                throw new RuntimeException("Invalid OTP");
            }

            if (System.currentTimeMillis() > user.getVerifyOtpExpireAt()) {
                throw new RuntimeException("OTP Expired");
            }

            user.setAccountVerified(true);
            user.setVerifyOtp(null);
            user.setVerifyOtpExpireAt(0L);
            userRepository.save(user);
            return true;

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()  // ✅ This will be sent as JSON message
            );
        }
    }

    @Override
    public boolean sendResetOtp(String email) {
        try {
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String otp = otpUtil.generateOtp(6);

            user.setResetOtp(otp);
            user.setResetOtpExpireAt(System.currentTimeMillis() + RESET_OTP_TTL);
            userRepository.save(user);

            mailService.sendSimpleEmail(
                    user.getEmail(),
                    "Password Reset OTP",
                    "Your reset OTP is: " + otp + "\n(Valid for 10 minutes)"
            );
            return true;

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()  // ✅ This will be sent as JSON message
            );
        }
    }

    @Override
    public boolean resetPassword(String email, String otp, String newPassword) {

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
                );

        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }

        if (System.currentTimeMillis() > user.getResetOtpExpireAt()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP Expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetOtp(null);
        user.setResetOtpExpireAt(0L);
        userRepository.save(user);
        return true;
    }

    private ProfileResponse convertToProfileResponse(UserEntity user) {
        return ProfileResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .isAccountVerified(user.isAccountVerified())
                .build();
    }
}
