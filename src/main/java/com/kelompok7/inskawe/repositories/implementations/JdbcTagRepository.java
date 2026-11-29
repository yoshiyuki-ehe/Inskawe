package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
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
     * @see com.kelompok7.inskawe.repositories.TagRepository#findAllTags()
     */
    @Override
    public List<Tag> findAllTags(){
        String sql =  "SELECT * FROM tag"; 
        return jdbcTemplate.query(sql, this::rowToTagMapper);
    }

    /**
     * Queries for filtering the tags based on their popularity (how many it used)
     * Sorted from the most popular to the least popular
     * Used for filtering and statistic display
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTheMostUsedTags()
     */
    @Override
    public List<TagStatistic> findTheMostUsedTags() {
        String sql = "SELECT * FROM tag_statistic_view";
        List<TagStatistic> tagStatistics = jdbcTemplate.query(sql, this::rowToTagStatisticMapper);
        Collections.sort(tagStatistics, (a, b) -> Long.compare(b.getTotalUsed(), a.getTotalUsed()));
        return tagStatistics ;
    }

    /** 
     * Queries for filtering the tags based on their likes
     * Sorted from the most likes to the least one
     * Used for filtering and statistic display
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTheMostLikedTags()
     */
    @Override 
    public List<TagStatistic> findTheMostLikedTags(){
        String sql = "SELECT * FROM tag_statistic_view";
        List<TagStatistic> tagStatistics = jdbcTemplate.query(sql, this::rowToTagStatisticMapper);
        Collections.sort(tagStatistics, (a, b) -> Long.compare(b.getTotalLikes(), a.getTotalLikes()));
        return tagStatistics;
    }

    /**
     *  Find tag by id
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
     * @see com.kelompok7.inskawe.repositories.TagRepository#findTagByName(java.lang.String)
     */
    @Override 
    public Optional<Tag> findTagByName(String tagName){
        String sql = 
            "SELECT * FROM tag " +
            "WHERE name_tag = ?";

        Tag tag = jdbcTemplate.queryForObject(sql, Tag.class, tagName);
        return Optional.ofNullable(tag);
    }

    /**    
     * Find tags that contain the given word, it could be just a single tag, or a list of tags, 
     * and order it lexicographically
     * Used for searching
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

    // TODO:
    // POST method

    // PUT method
    
    // DELETE method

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
