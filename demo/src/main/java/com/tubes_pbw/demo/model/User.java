package com.tubes_pbw.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model data Pengguna (sementara sebelum ERD final).
 * Menggunakan anotasi Lombok @Data untuk membuat getter & setter otomatis.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    private String username;
    private String fullName;
    private String passwordHash;
    private String role; // "ADMIN" atau "USER"
    private Integer totalPictures;
    private String joinedDate;
}
