package com.tubes_pbw.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model data Tag untuk kategori gambar.
 * Menggunakan Lombok @Data untuk getter & setter otomatis.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tag {
    private Integer id;
    private String name;
    private Integer usageCount;
    private Integer usagePercentage;
}
