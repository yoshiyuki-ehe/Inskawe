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
        List<String> combinedTags = new ArrayList<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.trim().isEmpty()) {
                    combinedTags.add(tag.trim().toLowerCase());
                }
            }
        }

        StringBuilder remainingKeyword = new StringBuilder();
        if (keyword != null && !keyword.trim().isEmpty()) {
            for (String word : keyword.trim().split("\\s+")) {
                if (word.startsWith("#") && word.length() > 1) {
                    String tagName = word.substring(1).toLowerCase();
                    if (!combinedTags.contains(tagName)) {
                        combinedTags.add(tagName);
                    }
                } else {
                    if (!remainingKeyword.isEmpty()) {
                        remainingKeyword.append(" ");
                    }
                    remainingKeyword.append(word);
                }
            }
        }

        String cleanKeyword = remainingKeyword.toString();
        boolean adaKeyword = !cleanKeyword.isEmpty();
        boolean adaTags = !combinedTags.isEmpty();

        List<GambarDTO> hasil;

        if (adaKeyword && adaTags) {
            hasil = findByKeywordAndTags(cleanKeyword, combinedTags);
        } else if (adaKeyword) {
            hasil = findByKeyword(cleanKeyword);
        } else if (adaTags) {
            hasil = findByTags(combinedTags);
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
        List<String> lowerTags = tags.stream().map(String::toLowerCase).distinct().toList();
        String placeholders = String.join(",", lowerTags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE LOWER(t.name_tag) IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, a.username, i.description
                    HAVING COUNT(DISTINCT LOWER(t.name_tag)) = ?
                """;

        List<Object> params = new ArrayList<>(lowerTags);
        params.add(lowerTags.size());

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                params.toArray());
    }

    // Filter gabungan DESKRIPSI + MULTI-TAG
    public List<GambarDTO> findByKeywordAndTags(String keyword, List<String> tags) {
        List<String> lowerTags = tags.stream().map(String::toLowerCase).distinct().toList();
        String placeholders = String.join(",", lowerTags.stream().map(t -> "?").toList());
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                JOIN image_tag it ON i.id_img = it.id_img
                JOIN tag t ON it.id_tag = t.id_tag
                WHERE LOWER(i.description) LIKE ?
                  AND LOWER(t.name_tag) IN (""" + placeholders + """
                    )
                    GROUP BY i.id_img, a.username, i.description
                    HAVING COUNT(DISTINCT LOWER(t.name_tag)) = ?
                """;

        List<Object> params = new ArrayList<>();
        params.add("%" + keyword.toLowerCase() + "%");
        params.addAll(lowerTags);
        params.add(lowerTags.size());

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

    public GambarDTO findGambarById(Long idImg) {
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                WHERE i.id_img = ?
                """;
        List<GambarDTO> hasil = jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                idImg);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    // Ambil daftar name_tag milik satu gambar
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

    // Ambil semua gambar milik user tertentu saja
    public List<GambarDTO> findGambarByUserId(Long userId) {
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                WHERE i.id_user = ?
                ORDER BY i.id_img DESC
                """;
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                userId);
    }

    // Ambil 1 gambar hanya jika pemiliknya cocok dengan userId yang login
    public GambarDTO findGambarByIdAndUserId(Long idImg, Long userId) {
        String sql = """
                SELECT i.id_img, a.username, i.description
                FROM image i
                JOIN account a ON i.id_user = a.id
                WHERE i.id_img = ? AND i.id_user = ?
                """;
        List<GambarDTO> hasil = jdbcTemplate.query(sql,
                (rs, rowNum) -> mapToDto(rs.getLong("id_img"), rs.getString("username"), rs.getString("description")),
                idImg, userId);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    // Simpan gambar baru beserta tag-nya
    public void saveNewImage(Long userId, byte[] imageBytes, String description, List<String> tagNames) {
        String insertSql = "INSERT INTO image (id_user, image, description) VALUES (?, ?, ?) RETURNING id_img";
        Long newImgId = jdbcTemplate.queryForObject(insertSql, Long.class, userId, imageBytes, description);
        if (newImgId != null) {
            insertTagsForImage(newImgId, tagNames);
        }
    }

    // Ganti gambar / deskripsi / tag hanya jika milik userId
    public boolean updateImageByUser(Long idImg, Long userId, byte[] newImageBytes, String description, List<String> tagNames) {
        int updated;
        if (newImageBytes != null && newImageBytes.length > 0) {
            String sql = "UPDATE image SET image = ?, description = ? WHERE id_img = ? AND id_user = ?";
            updated = jdbcTemplate.update(sql, newImageBytes, description, idImg, userId);
        } else {
            String sql = "UPDATE image SET description = ? WHERE id_img = ? AND id_user = ?";
            updated = jdbcTemplate.update(sql, description, idImg, userId);
        }

        if (updated > 0) {
            jdbcTemplate.update("DELETE FROM image_tag WHERE id_img = ?", idImg);
            insertTagsForImage(idImg, tagNames);
            return true;
        }
        return false;
    }

    // Hapus gambar hanya jika milik userId (tag & komentar ikut terhapus karena ON DELETE CASCADE)
    public boolean deleteImageByUser(Long idImg, Long userId) {
        String sql = "DELETE FROM image WHERE id_img = ? AND id_user = ?";
        return jdbcTemplate.update(sql, idImg, userId) > 0;
    }

    private void insertTagsForImage(Long idImg, List<String> tagNames) {
        if (tagNames == null) {
            return;
        }
        String findTagIdSql = "SELECT id_tag FROM tag WHERE name_tag = ?";
        String insertImageTagSql = "INSERT INTO image_tag (id_img, id_tag) VALUES (?, ?)";
        List<String> tagSudahDiproses = new ArrayList<>();

        for (String tagName : tagNames) {
            if (tagName == null || tagName.trim().isEmpty()) {
                continue;
            }
            String bersih = tagName.trim();
            if (tagSudahDiproses.contains(bersih)) {
                continue;
            }
            tagSudahDiproses.add(bersih);

            List<Long> tagIds = jdbcTemplate.queryForList(findTagIdSql, Long.class, bersih);
            if (!tagIds.isEmpty()) {
                jdbcTemplate.update(insertImageTagSql, idImg, tagIds.get(0));
            }
        }
    }
}
