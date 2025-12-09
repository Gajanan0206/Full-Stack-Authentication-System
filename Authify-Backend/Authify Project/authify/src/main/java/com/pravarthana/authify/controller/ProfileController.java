package com.pravarthana.authify.controller;

import com.pravarthana.authify.IO.ProfileRequest;
import com.pravarthana.authify.IO.ProfileResponse;
import com.pravarthana.authify.Service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
//@RequestMapping("/api/v1.0")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody ProfileRequest request) {
        try {
            ProfileResponse response = profileService.createProfile(request);

            // ✅ Return proper JSON response
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("success", true);
            successResponse.put("message", "Registration successful! Please verify your email.");
            successResponse.put("data", response);

            return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);

        } catch (ResponseStatusException ex) {
            // ✅ Handle the "Email Already Exists" exception
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", ex.getReason());
            return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);

        } catch (Exception ex) {
            // ✅ Handle any other exception
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Registration failed: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/test")
    public String test(){
        return "Auth is working";
    }

}
