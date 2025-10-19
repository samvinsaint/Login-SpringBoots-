package com.example.demo.config;

import com.example.demo.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Bean สำหรับเข้ารหัส Password
     * ใช้ BCrypt Algorithm (มาตรฐานสากล)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Bean สำหรับ Authentication Provider
     * เชื่อมโยง UserDetailsService กับ PasswordEncoder
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

        // ตั้งค่า UserDetailsService (โหลดข้อมูลผู้ใช้)
        authProvider.setUserDetailsService(userDetailsService);

        // ตั้งค่า PasswordEncoder (เข้ารหัสและเปรียบเทียบรหัสผ่าน)
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    /**
     * Bean สำหรับ Authentication Manager
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Bean หลักสำหรับกำหนดกฎ Security ทั้งหมด
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // ปิด CSRF สำหรับ H2 Console
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                )

                // กำหนดว่า URL ไหนต้องการสิทธิ์อะไร
                .authorizeHttpRequests(authorize -> authorize
                        // URL เหล่านี้ไม่ต้อง Login
                        .requestMatchers(
                                "/login",           // หน้า Login
                                "/h2-console/**",   // H2 Database Console
                                "/css/**",          // ไฟล์ CSS
                                "/js/**",           // ไฟล์ JavaScript
                                "/images/**"        // ไฟล์รูปภาพ
                        ).permitAll()

                        // URL อื่นๆ ทั้งหมดต้อง Login
                        .anyRequest().authenticated()
                )

                // ตั้งค่า Login Form
                .formLogin(form -> form
                        .loginPage("/login")                    // หน้า Login
                        .loginProcessingUrl("/login")           // URL สำหรับ Submit Form
                        .defaultSuccessUrl("/home", true)       // Login สำเร็จไปที่ไหน
                        .failureUrl("/login?error=true")        // Login ผิดไปที่ไหน
                        .usernameParameter("username")          // ชื่อ parameter username
                        .passwordParameter("password")          // ชื่อ parameter password
                        .permitAll()
                )

                // ตั้งค่า Logout
                .logout(logout -> logout
                        .logoutUrl("/logout")                   // URL สำหรับ Logout
                        .logoutSuccessUrl("/login?logout=true") // Logout แล้วไปที่ไหน
                        .invalidateHttpSession(true)            // ลบ Session
                        .deleteCookies("JSESSIONID")            // ลบ Cookie
                        .permitAll()
                )

                // อนุญาตให้ H2 Console ใช้ iframe
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin())
                );

        return http.build();
    }
}