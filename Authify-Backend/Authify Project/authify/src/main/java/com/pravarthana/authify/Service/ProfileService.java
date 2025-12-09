package com.pravarthana.authify.Service;

import com.pravarthana.authify.IO.ProfileRequest;
import com.pravarthana.authify.IO.ProfileResponse;

public interface ProfileService {

    ProfileResponse createProfile(ProfileRequest request);

    boolean verifyOtp(String email, String otp);

    boolean sendResetOtp(String email);

    boolean resetPassword(String email, String otp, String newPassword);
}
