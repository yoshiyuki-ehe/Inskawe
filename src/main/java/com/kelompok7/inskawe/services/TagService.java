package com.kelompok7.inskawe.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.repositories.TagRepository;

@Service 
public class TagService {
    @Autowired 
    private TagRepository tagRepository;

    /**
     * 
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
     * 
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
     * 
     * @param id
     * @param nameTag
     * @return boolean
     */
    public boolean updateTag(long id, String nameTag){
        return this.tagRepository.updateNameTag(id, nameTag) == 1;
    }

    /**
     * 
     * @param id
     * @return boolean
     */
    public boolean deleteTag(long id){
        return this.tagRepository.deleteTag(id) == 1;
    }
}
