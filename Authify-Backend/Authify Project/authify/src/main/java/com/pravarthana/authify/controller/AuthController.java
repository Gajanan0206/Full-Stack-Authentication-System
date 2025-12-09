package com.pravarthana.authify.controller;

import com.pravarthana.authify.IO.AuthRequest;
import com.pravarthana.authify.IO.AuthResponse;
import com.pravarthana.authify.Repository.UserRepository;
import com.pravarthana.authify.Service.AppUserDetailsService;
import com.pravarthana.authify.Service.ProfileService;
import com.pravarthana.authify.Util.JwtUtil;
import java.util.Optional;
import com.pravarthana.authify.Entity.UserEntity; // Add your UserEntity import
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
//@RequestMapping("/api/v1.0")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService appUserDetailsService;
    private final ProfileService profileService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    // ----------------------------------------------------
    //  LOGIN
    // ----------------------------------------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            // ✅ FIRST: Check if user exists
            Optional<UserEntity> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid email or password"));
            }

            // ✅ SECOND: Check if account is verified
            UserEntity user = userOpt.get();
            if (!user.isAccountVerified()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Account not verified. Please verify your email first."));
            }

            // ✅ THIRD: Try authentication
            authenticate(request.getEmail(), request.getPassword());

            UserDetails userDetails = appUserDetailsService.loadUserByUsername(request.getEmail());
            String jwtToken = jwtUtil.generateToken(userDetails);

            ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("None")
                    .secure(false)
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(Map.of(
                            "success", true,
                            "message", "Login successful",
                            "email", request.getEmail(),
                            "token", jwtToken
                    ));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid email or password"));

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication Failed: " + ex.getMessage()));
        }
    }

    // ----------------------------------------------------
    //  VERIFY OTP
    // ----------------------------------------------------
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");

        boolean verified = profileService.verifyOtp(email, otp);

        if (verified) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "OTP verified successfully"
            ));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", "Invalid or expired OTP"
            ));
        }
    }

    // ----------------------------------------------------
    //  SEND PASSWORD RESET OTP
    // ----------------------------------------------------
    @PostMapping("/send-reset-otp")
    public ResponseEntity<?> sendResetOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        boolean sent = profileService.sendResetOtp(email);

        if (sent) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Reset OTP sent successfully"
            ));
        } else {
            return error("Email not found", HttpStatus.BAD_REQUEST);
        }
    }

    // ----------------------------------------------------
    //  RESET PASSWORD
    // ----------------------------------------------------
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        boolean reset = profileService.resetPassword(email, otp, newPassword);

        if (reset) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Password reset successfully"
            ));
        } else {
            return error("Invalid OTP or email", HttpStatus.BAD_REQUEST);
        }
    }

    // ----------------------------------------------------
    //  LOGOUT (Clear Cookie)
    // ----------------------------------------------------
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie clearCookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)              // DELETE COOKIE
                .sameSite("None")
                .secure(false)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .body(Map.of(
                        "success", true,
                        "message", "Logged out successfully"
                ));
    }

    // ----------------------------------------------------
    //  PRIVATE METHODS
    // ----------------------------------------------------
    private void authenticate(String email, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
    }

    private ResponseEntity<Map<String, Object>> error(String message, HttpStatus status) {
        Map<String, Object> err = new HashMap<>();
        err.put("error", true);
        err.put("message", message);
        return ResponseEntity.status(status).body(err);
    }
}
