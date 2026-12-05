package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.models.TagStatistic;
import com.kelompok7.inskawe.services.TagService;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
@RequestMapping("/admin/tag") 
public class TagController {

    @Autowired 
    private TagService tagService;


    @GetMapping 
    public String tags(Model model) {
        List<TagStatistic> tags = tagService.getTags();
        model.addAttribute("tags", tags);
        return "admin/tags";
    }
}
