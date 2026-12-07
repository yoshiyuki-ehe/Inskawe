package com.kelompok7.inskawe.repositories;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.models.KomentarDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GaleriRepository {

    private final JdbcTemplate jdbcTemplate;

    public GaleriRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> findAllTagNames() {
        String sql = "SELECT nama_tag FROM tag ORDER BY nama_tag ASC";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    public List<GambarDTO> getFilteredGambar(String keyword, List<String> tags, String sort) {
        boolean adaKeyword = (keyword != null && !keyword.trim().isEmpty());
        boolean adaTags = (tags != null && !tags.isEmpty());

        List<GambarDTO> hasil;

        if (adaKeyword && adaTags) {
            hasil = findByKeywordAndTags(keyword.trim(), tags);
        } else if (adaKeyword) {
            hasil = findByKeyword(keyword.trim());
        } else if (adaTags) {
            hasil = findByTags(tags);
        } else {
            hasil = findAllGambar();
        }

        return sortGambar(hasil, sort);
    }

    // Ambil semua gambar (tanpa filter)
    public List<GambarDTO> findAllGambar() {
        String sql = "SELECT id_img, username, deskripsi FROM image";
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("deskripsi")));
    }

    // Filter berdasarkan DESKRIPSI
    public List<GambarDTO> findByKeyword(String keyword) {
        String sql = "SELECT id_img, username, deskripsi FROM image WHERE LOWER(deskripsi) LIKE ?";
        String pattern = "%" + keyword.toLowerCase() + "%";
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("deskripsi")),
                pattern);
    }

    // Filter berdasarkan MULTI-TAG
    public List<GambarDTO> findByTags(List<String> tags) {
        String placeholders = String.join(",", tags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, i.username, i.deskripsi
                FROM image i
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE t.nama_tag IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, i.username, i.deskripsi
                    HAVING COUNT(DISTINCT t.nama_tag) = ?
                """;

        List<Object> params = new ArrayList<>(tags);
        params.add(tags.size());

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("deskripsi")),
                params.toArray());
    }

    // Filter gabungan DESKRIPSI + MULTI-TAG
    public List<GambarDTO> findByKeywordAndTags(String keyword, List<String> tags) {
        String placeholders = String.join(",", tags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, i.username, i.deskripsi
                FROM image i
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE LOWER(i.deskripsi) LIKE ?
                  AND t.nama_tag IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, i.username, i.deskripsi
                    HAVING COUNT(DISTINCT t.nama_tag) = ?
                """;

        List<Object> params = new ArrayList<>();
        params.add("%" + keyword.toLowerCase() + "%");
        params.addAll(tags);
        params.add(tags.size());

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("deskripsi")),
                params.toArray());
    }

    // Sorting
    public List<GambarDTO> sortGambar(List<GambarDTO> list, String sort) {
        if ("terlama".equals(sort)) {
            list.sort(Comparator.comparing(GambarDTO::getIdImg));
        } else if ("komentar-terbanyak".equals(sort)) {
            list.sort(Comparator.comparingInt((GambarDTO g) -> g.getDaftarKomentar().size()).reversed());
        } else {
            // Default: terbaru
            list.sort(Comparator.comparing(GambarDTO::getIdImg).reversed());
        }
        return list;
    }

    // Helper mapping agar tidak berulang
    private GambarDTO mapToDto(Long idImg, String username, String deskripsi) {
        GambarDTO dto = new GambarDTO();
        dto.setIdImg(idImg);
        dto.setUsername(username);
        dto.setDeskripsi(deskripsi);
        dto.setTags(findTagsByImageId(idImg));
        dto.setDaftarKomentar(findCommentsByImageId(idImg));
        return dto;
    }

    // Ambil daftar nama_tag milik satu gambar
    public List<String> findTagsByImageId(Long idImg) {
        String sql = """
                    SELECT t.nama_tag
                    FROM tag t
                    JOIN image_tag it ON t.id_tag = it.id_tag
                    WHERE it.id_img = ?
                    ORDER BY t.nama_tag ASC
                """;
        return jdbcTemplate.queryForList(sql, String.class, idImg);
    }

    // Ambil semua komentar milik satu gambar
    public List<KomentarDTO> findCommentsByImageId(Long idImg) {
        String sql = """
                    SELECT id_comment, id_img, username, isi_comment, created_at
                    FROM comment
                    WHERE id_img = ?
                    ORDER BY created_at ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new KomentarDTO(
                rs.getLong("id_comment"),
                rs.getLong("id_img"),
                rs.getString("username"),
                rs.getString("isi_comment"),
                rs.getTimestamp("created_at").toLocalDateTime()), idImg);
    }

    // Simpan komentar baru ke tabel comment
    public void insertComment(Long idImg, String username, String isiComment) {
        String sql = "INSERT INTO comment (id_img, username, isi_comment) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, idImg, username, isiComment.trim());
    }

    // 4. Ambil raw bytes gambar (BYTEA) untuk ditampilkan di <img>
    public byte[] findImageBytesById(Long idImg) {
        String sql = "SELECT image FROM image WHERE id_img = ?";
        return jdbcTemplate.queryForObject(sql, byte[].class, idImg);
    }
}