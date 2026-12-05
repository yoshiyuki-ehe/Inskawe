package com.kelompok7.inskawe.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.models.TagStatistic;
import com.kelompok7.inskawe.repositories.TagRepository;

@Service 
public class TagService {
    @Autowired 
    private TagRepository tagRepository;

    public List<TagStatistic> getTags(){
        return this.tagRepository.findAllTags();
    }
}
