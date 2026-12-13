package com.kelompok7.inskawe.repositories.implementations;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.repositories.GaleriRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class JdbcGaleriRepository implements GaleriRepository {

    private final JdbcTemplate jdbcTemplate;
    private final Map<Long, Set<String>> likesStore = new ConcurrentHashMap<>();
    private static final String sqlAwal = """
            SELECT i.id_img, a.username, i.description AS deskripsi
            FROM image i
            JOIN account a ON i.id_user = a.id
            """;

    public JdbcGaleriRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<String> findAllTagNames() {
        String sql = "SELECT name_tag FROM tag ORDER BY name_tag ASC";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    @Override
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

    @Override
    public List<GambarDTO> findAllGambar() {
        return jdbcTemplate.query(sqlAwal, this::mapRowToDto);
    }

    @Override
    public List<GambarDTO> findByKeyword(String keyword) {
        String sql = sqlAwal + " WHERE LOWER(i.description) LIKE ?";
        String pattern = "%" + keyword.toLowerCase() + "%";
        return jdbcTemplate.query(sql, this::mapRowToDto, pattern);
    }

    @Override
    public List<GambarDTO> findByTags(List<String> tags) {
        List<String> lowerTags = tags.stream().map(String::toLowerCase).distinct().toList();
        String placeholders = String.join(",", lowerTags.stream().map(t -> "?").toList());

        // i.id_img IN (...) subquery
        String sql = sqlAwal + """
                WHERE i.id_img IN (
                    SELECT it.id_img
                    FROM image_tag it
                    JOIN tag t ON it.id_tag = t.id_tag
                    WHERE LOWER(t.name_tag) IN (""" + placeholders + """
                    )
                    GROUP BY it.id_img
                    HAVING COUNT(DISTINCT LOWER(t.name_tag)) = ?
                )
                """;

        List<Object> params = new ArrayList<>(lowerTags);
        params.add(lowerTags.size());

        return jdbcTemplate.query(sql, this::mapRowToDto, params.toArray());
    }

    @Override
    public List<GambarDTO> findByKeywordAndTags(String keyword, List<String> tags) {
        List<String> lowerTags = tags.stream().map(String::toLowerCase).distinct().toList();
        String placeholders = String.join(",", lowerTags.stream().map(t -> "?").toList());

        // AND i.id_img IN (...) subquery
        String sql = sqlAwal + """
                WHERE LOWER(i.description) LIKE ?
                  AND i.id_img IN (
                      SELECT it.id_img
                      FROM image_tag it
                      JOIN tag t ON it.id_tag = t.id_tag
                      WHERE LOWER(t.name_tag) IN (""" + placeholders + """
                      )
                      GROUP BY it.id_img
                      HAVING COUNT(DISTINCT LOWER(t.name_tag)) = ?
                  )
                """;

        List<Object> params = new ArrayList<>();
        params.add("%" + keyword.toLowerCase() + "%");
        params.addAll(lowerTags);
        params.add(lowerTags.size());

        return jdbcTemplate.query(sql, this::mapRowToDto, params.toArray());
    }

    @Override
    public List<GambarDTO> sortGambar(List<GambarDTO> list, String sort) {
        if ("terlama".equals(sort)) {
            list.sort(Comparator.comparing(GambarDTO::getIdImg));
        }
        // ini terbaru lah pokonya
        else {
            list.sort(Comparator.comparing(GambarDTO::getIdImg).reversed());
        }
        return list;
    }

    private GambarDTO mapRowToDto(ResultSet rs, int rowNum) throws SQLException {
        Long idImg = rs.getLong("id_img");
        GambarDTO dto = new GambarDTO();
        dto.setIdImg(idImg);
        dto.setUsername(rs.getString("username"));
        dto.setDeskripsi(rs.getString("deskripsi"));
        dto.setTags(findTagsByImageId(idImg));
        // dto.setDaftarKomentar(findCommentsByImageId(idImg)); kata yujin gausa
        return dto;
    }

    @Override
    public GambarDTO findGambarById(Long idImg) {
        String sql = sqlAwal + " WHERE i.id_img = ?";
        List<GambarDTO> hasil = jdbcTemplate.query(sql, this::mapRowToDto, idImg);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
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

    @Override
    public byte[] findImageBytesById(Long idImg) {
        String sql = "SELECT image FROM image WHERE id_img = ?";
        return jdbcTemplate.queryForObject(sql, byte[].class, idImg);
    }

    @Override
    public void toggleLike(Long idImg, String username) {
        likesStore.computeIfAbsent(idImg, k -> ConcurrentHashMap.newKeySet());
        Set<String> users = likesStore.get(idImg);
        if (users.contains(username)) {
            users.remove(username);
            jdbcTemplate.update("UPDATE image SET likes = GREATEST(likes - 1, 0) WHERE id_img = ?", idImg);
        } else {
            users.add(username);
            jdbcTemplate.update("UPDATE image SET likes = likes + 1 WHERE id_img = ?", idImg);
        }
    }

    @Override
    public boolean isLikedByUser(Long idImg, String username) {
        if (username == null) {
            return false;
        }
        return likesStore.getOrDefault(idImg, Set.of()).contains(username);
    }

    @Override
    public int countLikes(Long idImg) {
        Integer count = jdbcTemplate.queryForObject("SELECT likes FROM image WHERE id_img = ?", Integer.class, idImg);
        return count != null ? count : 0;
    }

    // dari sini kebawah punya cavel
    private GambarDTO mapToDto(Long idImg, String username, String deskripsi) {
        GambarDTO dto = new GambarDTO();
        dto.setIdImg(idImg);
        dto.setUsername(username);
        dto.setDeskripsi(deskripsi);
        dto.setTags(findTagsByImageId(idImg));
        // dto.setDaftarKomentar(findCommentsByImageId(idImg));  
        return dto;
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

    // Potong daftar gambar sesuai halaman yang dibuka (Paginasi) punya cavel,
    @Override
    public List<GambarDTO> getPaginatedGambar(List<GambarDTO> daftarGambar, int page, int pageSize) {
        if (daftarGambar == null || daftarGambar.isEmpty()) {
            return new ArrayList<>();
        }
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, daftarGambar.size());
        return daftarGambar.subList(startIndex, endIndex);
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
    public boolean updateImageByUser(Long idImg, Long userId, byte[] newImageBytes, String description,
            List<String> tagNames) {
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

    // Hapus gambar hanya jika milik userId (tag & komentar ikut terhapus karena ON
    // DELETE CASCADE)
    public boolean deleteImageByUser(Long idImg, Long userId) {
        String sql = "DELETE FROM image WHERE id_img = ? AND id_user = ?";
        return jdbcTemplate.update(sql, idImg, userId) > 0;
    }

}