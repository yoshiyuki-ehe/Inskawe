package com.kelompok7.inskawe.repositories;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.models.KomentarDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GaleriRepository {

    private final JdbcTemplate jdbcTemplate;

    public GaleriRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> findAllTagNames() {
        String sql = "SELECT name_tag FROM tag ORDER BY name_tag ASC";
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

    // Potong daftar gambar sesuai halaman yang dibuka (Paginasi)
    public List<GambarDTO> getPaginatedGambar(List<GambarDTO> daftarGambar, int page, int pageSize) {
        if (daftarGambar == null || daftarGambar.isEmpty()) {
            return new ArrayList<>();
        }
        int safePage = Math.max(page, 1);
        int startIndex = (safePage - 1) * pageSize;
        if (startIndex >= daftarGambar.size()) {
            startIndex = 0;
        }
        int endIndex = Math.min(startIndex + pageSize, daftarGambar.size());
        return daftarGambar.subList(startIndex, endIndex);
    }

    // Ambil semua gambar (disesuaikan dengan skema initTabel.sql: image JOIN account)
    public List<GambarDTO> findAllGambar() {
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                """;
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")));
    }

    // Filter berdasarkan DESKRIPSI
    public List<GambarDTO> findByKeyword(String keyword) {
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                WHERE LOWER(i.description) LIKE ?
                """;
        String pattern = "%" + keyword.toLowerCase() + "%";
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                pattern);
    }

    // Filter berdasarkan MULTI-TAG
    public List<GambarDTO> findByTags(List<String> tags) {
        String placeholders = String.join(",", tags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE t.name_tag IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, a.username, i.description
                    HAVING COUNT(DISTINCT t.name_tag) = ?
                """;

        List<Object> params = new ArrayList<>(tags);
        params.add(tags.size());

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                params.toArray());
    }

    // Filter gabungan DESKRIPSI + MULTI-TAG
    public List<GambarDTO> findByKeywordAndTags(String keyword, List<String> tags) {
        String placeholders = String.join(",", tags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE LOWER(i.description) LIKE ?
                  AND t.name_tag IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, a.username, i.description
                    HAVING COUNT(DISTINCT t.name_tag) = ?
                """;

        List<Object> params = new ArrayList<>();
        params.add("%" + keyword.toLowerCase() + "%");
        params.addAll(tags);
        params.add(tags.size());

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                params.toArray());
    }

    // Sorting
    public List<GambarDTO> sortGambar(List<GambarDTO> list, String sort) {
        if ("terlama".equals(sort)) {
            list.sort(Comparator.comparing(GambarDTO::getIdImg));
        } else if ("komentar-terbanyak".equals(sort)) {
            list.sort(Comparator.comparingInt((GambarDTO g) -> g.getDaftarKomentar().size()).reversed());
        } else {
            list.sort(Comparator.comparing(GambarDTO::getIdImg).reversed());
        }
        return list;
    }

    private GambarDTO mapToDto(Long idImg, String username, String deskripsi) {
        GambarDTO dto = new GambarDTO();
        dto.setIdImg(idImg);
        dto.setUsername(username);
        dto.setDeskripsi(deskripsi);
        dto.setTags(findTagsByImageId(idImg));
        dto.setDaftarKomentar(findCommentsByImageId(idImg));
        return dto;
    }

    public List<String> findTagsByImageId(Long idImg) {
        String sql = """
                    SELECT t.name_tag
                    FROM tag t
                    JOIN image_tag it ON t.id_tag = it.id_tag
                    WHERE it.id_img = ?
                    ORDER BY t.name_tag ASC
                """;
        return jdbcTemplate.queryForList(sql, String.class, idImg);
    }

    public List<KomentarDTO> findCommentsByImageId(Long idImg) {
        String sql = """
                    SELECT c.id_comment, c.id_img, a.username, c.content, c.created_at
                    FROM comment c
                    JOIN account a ON c.id_user = a.id
                    WHERE c.id_img = ?
                    ORDER BY c.created_at ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new KomentarDTO(
                rs.getLong("id_comment"),
                rs.getLong("id_img"),
                rs.getString("username"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toLocalDateTime()), idImg);
    }

    public void insertComment(Long idImg, Long idUser, String content) {
        String sql = "INSERT INTO comment (id_img, id_user, content) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, idImg, idUser, content.trim());
    }

    public byte[] findImageBytesById(Long idImg) {
        try {
            String sql = "SELECT image FROM image WHERE id_img = ?";
            return jdbcTemplate.queryForObject(sql, byte[].class, idImg);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
