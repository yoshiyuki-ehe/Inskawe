package com.kelompok7.inskawe.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GambarDTO {
    private Long idImg;
    private String username;
    private String deskripsi;
    private List<String> tags;
    private List<KomentarDTO> daftarKomentar;
}