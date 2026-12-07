package com.kelompok7.inskawe.repositories;

import java.util.List;
import java.util.Optional;

import com.kelompok7.inskawe.models.Tag;

/**
 * TagRepository Interface
 */
public interface TagRepository {
    // GET METHOD
    List<Tag> findAllTags();
    Optional<Tag> findTagById(long idTag);
    Optional<Tag> findTagByName(String nameTag);
    List<Tag> findAllByKeyword(String word);
    List<Tag> findAllSorted(String[] categories, Boolean[] directions);

    // POST METHOD
    int saveTag(String nameTag);

    // PATCH METHOD
    int updateNameTag(long idTag, String nameTag);

    // DELETE METHOD
    int deleteTag(long idTag);
}
