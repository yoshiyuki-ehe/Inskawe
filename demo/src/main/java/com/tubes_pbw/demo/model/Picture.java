package com.tubes_pbw.demo.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model data Gambar (Picture) yang diunggah pengguna.
 * Menggunakan Lombok @Data untuk getter & setter otomatis.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Picture {
    private Integer id;
    private String imageUrl;
    private String description; // Maksimal 120 karakter
    private String uploaderUsername;
    private String uploaderFullName;
    private List<String> tags;
    private Integer likeCount;
    private String uploadedDate;
}
