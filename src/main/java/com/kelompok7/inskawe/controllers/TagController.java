package com.kelompok7.inskawe.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kelompok7.inskawe.repositories.TagRepository;

@Controller
@RequestMapping("/tag") 
public class TagController {

    @Autowired 
    private TagRepository tagRepository;

    
}
