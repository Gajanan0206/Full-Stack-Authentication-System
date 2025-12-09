package com.pravarthana.authify.Service;

import com.pravarthana.authify.Entity.UserEntity;
import com.pravarthana.authify.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Email not found: " + email));

        // Create authorities
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        // ✅ CRITICAL CHANGE: Always return TRUE for enabled
        // Verification check will be done in the controller
        return new User(
                existingUser.getEmail(),
                existingUser.getPassword(),
                true,  // ✅ ALWAYS TRUE - accountNonExpired
                true,  // ✅ ALWAYS TRUE - credentialsNonExpired
                true,  // ✅ ALWAYS TRUE - accountNonLocked
                true,  // ✅ ALWAYS TRUE - enabled (CHANGED FROM existingUser.isAccountVerified())
                authorities
        );
    }
}