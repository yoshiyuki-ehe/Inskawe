package com.kelompok7.inskawe.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.repositories.TagRepository;

/**
 * @author @esevel18
 * TagService
 */

@Service 
public class TagService {
    @Autowired 
    private TagRepository tagRepository;

    /**
     * Get tag with some filters
     * @param keyword
     * @param name
     * @param totalLikes
     * @param totalUsed
     * @return list of tag
     */
    public List<Tag> getTags(String keyword, String name, String totalLikes, String totalUsed){
        return this.tagRepository.findAll(keyword, name, totalLikes, totalUsed);
    }

    /**
     * Get top 5 most liked tags
     * @return list of tags
     */
    public List<Tag> getTop5MostLikedTags(){
        List<Tag> tags = this.tagRepository.findAll(null, null, "desc", null).subList(0, 5);
        return tags;
    }


    /**
     * Get top 5 most used tags
     * @return
     */
    public List<Tag> getTop5MostUsedTags(){
        List<Tag> tags = this.tagRepository.findAll(null, null, null, "desc").subList(0, 5);
        return tags;
    }

    /**
     * Create tag
     * @param nameTag
     * @return boolean
     */
    public boolean createTag(String nameTag){
        // Search for the same name 
        Optional<Tag> tag = this.tagRepository.findTagByName(nameTag);

        if(tag.isPresent() && !tag.get().getNameTag().equals(nameTag.toLowerCase())){
            return false;
        }

        int numOfAffectedRows = this.tagRepository.saveTag(nameTag);
        return numOfAffectedRows == 1;
    }

    /**
     * Update tag name
     * @param id
     * @param nameTag
     * @return boolean
     */
    public boolean updateTag(long id, String nameTag){
        return this.tagRepository.updateNameTag(id, nameTag) == 1;
    }

    /**
     * Delete tag
     * @param id
     * @return boolean
     */
    public boolean deleteTag(long id){
        return this.tagRepository.deleteTag(id) == 1;
    }
}
