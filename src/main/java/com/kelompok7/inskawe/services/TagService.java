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

    public List<Tag> getTags(){
        return this.tagRepository.findAllTags();
    }

    public List<Tag> searchTag(String keyword){
        return this.tagRepository.findTagByWord(keyword);
    }

    public boolean createTag(String nameTag){
        // Search for the same name 
        Optional<Tag> tag = this.tagRepository.findTagByName(nameTag);

        if(tag.isPresent() && !tag.get().getNameTag().equals(nameTag.toLowerCase())){
            return false;
        }

        int numOfAffectedRows = this.tagRepository.saveTag(nameTag);
        return numOfAffectedRows == 1;
    }

    public boolean updateTag(long id, String nameTag){
        return this.tagRepository.updateNameTag(id, nameTag) == 1;
    }

    public boolean deleteTag(long id){
        return this.tagRepository.deleteTag(id) == 1;
    }
}
