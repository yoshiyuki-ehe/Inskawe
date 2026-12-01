package com.tubes_pbw.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model data untuk gambar slideshow pada Homepage Guest.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SlideItem {
    private String imageUrl;
    private String title;
    private String caption;
    private String author;
}
