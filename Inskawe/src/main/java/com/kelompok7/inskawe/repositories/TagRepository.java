package com.kelompok7.inskawe.repositories;

import java.util.List;
import java.util.Optional;

import com.kelompok7.inskawe.models.Tag;

/**
 * @author @esevel18
 *         TagRepository Interface
 */
public interface TagRepository {
    // GET METHOD
    List<Tag> findAll(String keyword, String name, String totalLikes, String totalUsed, int offset, int pageSize);

    Optional<Tag> findTagById(long idTag);

    Optional<Tag> findTagByName(String nameTag);

    int countAll();

    // POST METHOD
    int saveTag(String nameTag);

    // PATCH METHOD
    int updateNameTag(long idTag, String nameTag);

    // DELETE METHOD
    int deleteTag(long idTag);
}