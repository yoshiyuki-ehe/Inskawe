package com.kelompok7.inskawe.models;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KomentarDTO {
    private Long idComment;
    private Long idImg;
    private String username;
    private String isiComment;
    private LocalDateTime createdAt;
}