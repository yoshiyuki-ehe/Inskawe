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
    List<Tag> findTagByWord(String word);
    List<Tag> findTheMostUsedTags();
    List<Tag> findTheMostLikedTags();

    // POST METHOD
    int saveTag(String nameTag);

    // PATCH METHOD
    int updateNameTag(long idTag, String nameTag);

    // DELETE METHOD
    int deleteTag(long idTag);
}
