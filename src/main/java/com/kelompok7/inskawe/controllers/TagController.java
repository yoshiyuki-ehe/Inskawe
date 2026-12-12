package com.kelompok7.inskawe.controllers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.services.TagService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author @esevel18
 * TagController
 */
@Controller
@RequestMapping("/admin/tag")                                                                              
public class TagController {

    @Autowired 
    private TagService tagService;

    @GetMapping 
    public String tags(
        @RequestParam(required = false, defaultValue = "") String keyword,
        @RequestParam(required = false, defaultValue = "") String name,
        @RequestParam(required = false, defaultValue = "") String totalLikes,
        @RequestParam(required = false, defaultValue = "") String totalUsed,
        @RequestParam(defaultValue = "1") int page,
        Model model) {

        int totalPages = tagService.getTotalPages();
        
        if(keyword.trim().isBlank()) keyword = null;
        if(name.trim().isBlank()) name = null;
        if(totalLikes.trim().isBlank()) totalLikes = null;
        if(totalUsed.trim().isBlank()) totalUsed = null;

        if(page < 0 || page > totalPages) return "redirect:/error";

        if(totalLikes != null && !(totalLikes.trim().equals("asc") || totalLikes.trim().equals("desc"))) 
            return "redirect:/error";

        if(totalUsed != null && !(totalUsed.trim().equals("asc") || totalUsed.trim().equals("desc"))) 
            return "redirect:/error";

        List<Tag> tags = tagService.getTags(keyword, name, totalLikes, totalUsed, page);
        
        model.addAttribute("tags", tags);
        model.addAttribute("keyword", keyword);
        model.addAttribute("name", name);
        model.addAttribute("totalLikes", totalLikes);
        model.addAttribute("totalUsed", totalUsed);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("tag", "tag");
        return "admin/tags";
    }

    @PostMapping("/save")
    public String createTag(String nameTag, Model model){
        boolean isSuccess = this.tagService.createTag(nameTag);

        if(!isSuccess) { // handle error ini nanti
            model.addAttribute("isSuccess", isSuccess);
        }

        return "redirect:/admin/tag";
    }

    @PostMapping("/edit") 
    public String updateTag(long id, String nameTag, Model model){
        if(nameTag == null || nameTag.trim().isBlank())
            return "redirect:/error";
        
        boolean isSuccess = this.tagService.updateTag(id, nameTag.toLowerCase());

        if(!isSuccess) 
            return "redirect:/error";

        return "redirect:/admin/tag";
    }

    @PostMapping("/delete")
    public String deleteTag(long id){
        boolean isSuccess = this.tagService.deleteTag(id);

        if(!isSuccess)
            return "redirect:/error";
        
        return "redirect:/admin/tag";
    }
}