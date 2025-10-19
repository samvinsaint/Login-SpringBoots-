package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // บอกว่านี่คือ Repository Bean
public interface UserRepository extends JpaRepository<User, Long> {
    // JpaRepository<User, Long> หมายถึง:
    // - User = Entity ที่จัดการ
    // - Long = ชนิดข้อมูลของ Primary Key

    // ค้นหาผู้ใช้จาก username
    Optional<User> findByUsername(String username);

    // เช็คว่ามี username นี้อยู่หรือไม่
    boolean existsByUsername(String username);

    // เช็คว่ามี email นี้อยู่หรือไม่
    boolean existsByEmail(String email);
}