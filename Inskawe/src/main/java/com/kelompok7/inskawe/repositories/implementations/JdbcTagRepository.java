package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.repositories.TagRepository;

/**
 * @author @esevel18
 *         JdbcTagRepository
 */

@Repository
public class JdbcTagRepository implements TagRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Get tag with customize paremeter, default (become an ordinary findAll)
     * 
     * @see com.kelompok7.inskawe.repositories.TagRepository#findAll(java.lang.String,
     *      java.lang.String, java.lang.String, java.lang.String, int, int)
     */
    @Override
    public List<Tag> findAll(String keyword, String name, String totalLikes, String totalUsed, int offset,
            int pageSize) {
        StringBuilder sql = new StringBuilder("SELECT * FROM tag_statistic_view ");
        String limitOffset = String.format("LIMIT %d OFFSET %d", pageSize, offset);
        // Behave like ordinary find all
        if (keyword == null && name == null && totalLikes == null && totalUsed == null) {
            sql.append(limitOffset);
            return jdbcTemplate.query(sql.toString(), this::rowToTagStatisticMapper);
        }

        // Customize find all

        // Behave like search
        if (keyword != null && !keyword.isBlank()) {
            sql.append(String.format("WHERE name_tag ILIKE '%%%s%%' ", keyword));
        }

        boolean isNamePresent = name != null && !name.isBlank();
        boolean isTotalLikesPresent = totalLikes != null && !totalLikes.isBlank();
        boolean isTotalUsedPresent = totalUsed != null && !totalUsed.isBlank();

        // Checkout immedietly, so WHERE clause is not appended with ORDER BY
        if (!isNamePresent && !isTotalLikesPresent && !isTotalLikesPresent) {
            sql.append(limitOffset);
            return jdbcTemplate.query(sql.toString(), this::rowToTagStatisticMapper);
        }

        StringBuilder orderBy = new StringBuilder("ORDER BY ");

        if (isNamePresent) {
            orderBy.append(String.format("name_tag %s ", name.toUpperCase()));
        }

        if (isTotalLikesPresent) {
            orderBy.append(String.format("total_likes %s ", totalLikes.toUpperCase()));
        }

        if (isTotalUsedPresent) {
            orderBy.append(String.format("total_used %s ", totalUsed.toUpperCase()));
        }

        sql.append(orderBy);

        sql.append(limitOffset);

        System.out.println("\n============SQL============\n" + sql);
        return jdbcTemplate.query(sql.toString(), this::rowToTagStatisticMapper);
    }

    /**
     * Find tag by id
     * 
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagById(long)
     */
    @Override
    public Optional<Tag> findTagById(long idTag) {
        String sql = "SELECT * FROM tag_statistic_view " +
                "WHERE idTag = ?";

        List<Tag> tags = jdbcTemplate.query(sql, this::rowToTagStatisticMapper, idTag);
        return tags.isEmpty() ? Optional.empty() : Optional.of(tags.get(0));
    }

    /**
     * Find tag by tag name
     * 
     * @return tag
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagByName(java.lang.String)
     */
    @Override
    public Optional<Tag> findTagByName(String nameTag) {
        String sql = "SELECT * FROM tag_statistic_view " +
                "WHERE name_tag = ?";

        List<Tag> tags = jdbcTemplate.query(sql, this::rowToTagStatisticMapper, nameTag);
        return tags.isEmpty() ? Optional.empty() : Optional.of(tags.get(0));
    }

    /**
     * Count tag in database
     * 
     * @return number of tags in database
     * @see com.kelompok7.inskawe.repositories.TagRepository#countAll()
     */
    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM tag_statistic_view ";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    /**
     * Create a brand new tag from the given name
     * 
     * @return number of affectedRows
     * @see com.kelompok7.inskawe.repositories.TagRepository#saveTag(java.lang.String)
     */
    @Override
    public int saveTag(String nameTag) {
        String sql = "INSERT INTO Tag(name_tag) VALUES " +
                "(?)";
        return jdbcTemplate.update(sql, nameTag);
    }

    /**
     * Update name tag with the given id_tag
     * 
     * @return number of affected rows
     * @see com.kelompok7.inskawe.repositories.TagRepository#updateNameTag(java.lang.Long,
     *      java.lang.String)
     */
    @Override
    public int updateNameTag(long idTag, String nameTag) {
        String sql = "UPDATE tag " +
                "SET name_tag = ? " +
                "WHERE id_tag = ?";
        return jdbcTemplate.update(sql, nameTag, idTag);
    }

    /**
     * Delete tag with the given id
     * 
     * @return numner of affected rows
     * @see com.kelompok7.inskawe.repositories.TagRepository#deleteTag(long)
     */
    @Override
    public int deleteTag(long idTag) {
        String sql = "DELETE FROM tag " +
                "WHERE id_tag = ?";
        return jdbcTemplate.update(sql, idTag);
    }

    /**
     * Mapper from record to tag statistic
     * 
     * @param rs
     * @param numRow
     * @return tag
     * @throws SQLException
     */
    private Tag rowToTagStatisticMapper(ResultSet rs, int numRow) throws SQLException {
        Tag tagStatistic = new Tag();
        tagStatistic.setId(rs.getLong("id_tag"));
        tagStatistic.setNameTag(rs.getString("name_tag"));
        tagStatistic.setTotalUsed(rs.getLong("total_used"));
        tagStatistic.setTotalLikes(rs.getLong("total_likes"));

        return tagStatistic;
    }

}