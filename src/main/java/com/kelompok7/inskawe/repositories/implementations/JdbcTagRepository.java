package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.models.TagStatistic;
import com.kelompok7.inskawe.repositories.TagRepository;

@Repository 
public class JdbcTagRepository implements TagRepository{

    @Autowired 
    private JdbcTemplate jdbcTemplate;

    // GET Method
    /**
     * Find all tags that available in database
     * used for initial display
     * @return list of tags
     * @see com.kelompok7.inskawe.repositories.TagRepository#findAllTags()
     */
    @Override
    public List<TagStatistic> findAllTags(){
        String sql =  "SELECT * FROM tag_statistic_view"; 
        return jdbcTemplate.query(sql, this::rowToTagStatisticMapper);
    }

    /**
     * Queries for filtering the tags based on their popularity (how many it used)
     * Sorted from the most popular to the least popular
     * Used for filtering and statistic display
     * @return list of tag statistics
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTheMostUsedTags()
     */
    @Override
    public List<TagStatistic> findTheMostUsedTags() {
        String sql = 
            "SELECT * FROM tag_statistic_view " + 
            "ORDER BY total_used";
        List<TagStatistic> tagStatistics = jdbcTemplate.query(sql, this::rowToTagStatisticMapper);
        return tagStatistics ;
    }

    /** 
     * Queries for filtering the tags based on their likes
     * Sorted from the most likes to the least one
     * Used for filtering and statistic display
     * @return list of tag
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTheMostLikedTags()
     */
    @Override 
    public List<TagStatistic> findTheMostLikedTags(){
        String sql = 
            "SELECT * FROM tag_statistic_view " + 
            "ORDER BY total_likes";
        List<TagStatistic> tagStatistics = jdbcTemplate.query(sql, this::rowToTagStatisticMapper);
        return tagStatistics;
    }

    /**
     * Find tag by id
     * @return tag
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagByName(java.lang.String)
     */
    @Override 
    public Optional<Tag> findTagById(long idTag){
        String sql = 
            "SELECT * FROM tag " + 
            "WHERE idTag = ?";
        
        Tag tag = jdbcTemplate.queryForObject(sql, Tag.class, idTag);
        return Optional.ofNullable(tag);
    }

    /**
     * Find tag by tag name
     * @return tag
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagByName(java.lang.String)
     */
    @Override 
    public Optional<Tag> findTagByName(String nameTag){
        String sql = 
            "SELECT * FROM tag " +
            "WHERE name_tag = ?";

        Tag tag = jdbcTemplate.queryForObject(sql, Tag.class, nameTag);
        return Optional.ofNullable(tag);
    }

    /**    
     * Find tags that contain the given word, it could be just a single tag, or a list of tags, 
     * and order it lexicographically
     * Used for searching
     * @return list of tag
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagByWord(java.lang.String)
     */
    @Override
    public List<Tag> findTagByWord(String word){
        String sql = 
            "SELECT * FROM tag " + 
            "WHERE name_tag ILIKE ? " + 
            "ORDER BY name_tag";
        return jdbcTemplate.query(sql, this::rowToTagMapper, "%" + word + "%");
    }

    // POST method
    /**
     * Create a brand new tag from the given name 
     * @return number of affectedRows
     * @see com.kelompok7.inskawe.repositories.TagRepository#saveTag(java.lang.String)
     */
    @Override
    public int saveTag(String nameTag) {
        String sql = 
            "INSERT INTO Tag(nameTag) VALUES " + 
            "(?)";
        return jdbcTemplate.update(sql, nameTag);
    }

    // PUT method
    /** 
     * Update name tag with the given id_tag
     * @return number of affected rows
     * @see com.kelompok7.inskawe.repositories.TagRepository#updateNameTag(java.lang.Long, java.lang.String)
     */
    @Override
    public int updateNameTag(long idTag, String nameTag) {
        String sql = 
            "UPDATE tag " + 
            "SET name_tag = ? " + 
            "WHERE id_tag = ?";
        return jdbcTemplate.update(sql, nameTag, idTag);
    }

    // DELETE method
    /** 
     * Delete tag with the given id
     * @return numner of affected rows
     * @see com.kelompok7.inskawe.repositories.TagRepository#deleteTag(long)
     */
    @Override
    public int deleteTag(long idTag) {
        String sql = 
            "DELETE FROM tag " + 
            "WHERE id_tag = ?";
        return jdbcTemplate.update(sql, idTag);
    }

    // Mapper

    /**
     * Mapper from record to tag model
     * @param ResultSet
     * @param numRow
     * @return Tag
     */
    private Tag rowToTagMapper(ResultSet rs, int numRow) throws SQLException {
        Tag tag = new Tag();
        tag.setId(rs.getLong("id_tag"));
        tag.setNameTag(rs.getString("name_tag"));

        return tag;
    }

    /**
     * Mapper from record to tag statistic DTO
     * @param rs
     * @param numRow
     * @return
     * @throws SQLException
     */
    private TagStatistic rowToTagStatisticMapper(ResultSet rs, int numRow) throws SQLException {
        TagStatistic tagStatistic = new TagStatistic();
        tagStatistic.setId(rs.getLong("id_tag"));
        tagStatistic.setNameTag(rs.getString("name_tag"));
        tagStatistic.setTotalUsed(rs.getLong("total_used"));
        tagStatistic.setTotalLikes(rs.getLong("total_likes"));

        return tagStatistic;
    }
    
}
