package com.kelompok7.inskawe.repositories.implementations;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.models.KomentarDTO;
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
        } else if ("komentar-terbanyak".equals(sort)) {
            list.sort(Comparator.comparingInt((GambarDTO g) -> g.getDaftarKomentar().size()).reversed());
        } else {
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
        dto.setDaftarKomentar(findCommentsByImageId(idImg));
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
    public List<KomentarDTO> findCommentsByImageId(Long idImg) {
        String sql = """
                    SELECT c.id_comment, c.id_img, a.username, c.content AS isi_comment, c.created_at
                    FROM comment c
                    JOIN account a ON c.id_user = a.id
                    WHERE c.id_img = ?
                    ORDER BY c.created_at ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new KomentarDTO(
                rs.getLong("id_comment"),
                rs.getLong("id_img"),
                rs.getString("username"),
                rs.getString("isi_comment"),
                rs.getTimestamp("created_at").toLocalDateTime()), idImg);
    }

    @Override
    public void insertComment(Long idImg, String username, String isiComment) {
        String sql = """
                INSERT INTO comment (id_img, id_user, content)
                VALUES (?, (SELECT id FROM account WHERE username = ?), ?)
                """;
        jdbcTemplate.update(sql, idImg, username, isiComment.trim());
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
}