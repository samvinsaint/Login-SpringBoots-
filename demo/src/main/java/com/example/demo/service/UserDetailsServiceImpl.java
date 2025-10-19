package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service  // บอกว่านี่คือ Service Bean
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired  // ให้ Spring inject UserRepository เข้ามา
    private UserRepository userRepository;

    // เมธอดนี้ถูกเรียกตอน Login
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // ค้นหาผู้ใช้จากฐานข้อมูล
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with username: " + username));

        // แปลง User เป็น UserDetails (ที่ Spring Security ใช้)
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),        // Username
                user.getPassword(),        // Password (encrypted)
                user.isEnabled(),          // Account enabled?
                true,                      // Account not expired?
                true,                      // Credentials not expired?
                true,                      // Account not locked?
                getAuthorities(user)       // Roles/Authorities
        );
    }

    // แปลง Role ของ User เป็น GrantedAuthority
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        return Collections.singletonList(
                new SimpleGrantedAuthority(user.getRole())
        );
    }
}