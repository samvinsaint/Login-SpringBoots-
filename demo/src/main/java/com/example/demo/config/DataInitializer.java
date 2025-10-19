package com.example.demo.config;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // ลบข้อมูลเก่าทั้งหมด
        userRepository.deleteAll();

        // สร้าง Admin
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@example.com");
        admin.setRole("ROLE_ADMIN");
        admin.setEnabled(true);
        userRepository.save(admin);

        System.out.println("✅ สร้าง Admin สำเร็จ - Username: admin, Password: admin123");

        // สร้าง User
        User user = new User();
        user.setUsername("user");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setEmail("user@example.com");
        user.setRole("ROLE_USER");
        user.setEnabled(true);
        userRepository.save(user);

        System.out.println("✅ สร้าง User สำเร็จ - Username: user, Password: user123");

        // แสดงจำนวนผู้ใช้
        System.out.println("📊 จำนวนผู้ใช้ทั้งหมด: " + userRepository.count());
    }
}
