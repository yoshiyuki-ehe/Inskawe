package com.kelompok7.inskawe.controllers;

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

        System.out.println("\n ============= tags() ============= ");
        System.out.println("Keyword: " + keyword);
        System.out.println("Name: " + name);
        System.out.println("TotalLikes: " + totalLikes);
        System.out.println("TotalUsed: " + totalUsed);
        System.out.println("Current page: " + page);
        
        List<Tag> tags = tagService.getTags(keyword, name, totalLikes, totalUsed, page);
        
        int totalPages = tagService.getTotalPages();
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

        System.out.println(isSuccess ? "Tag was created successfully" : "something went wrong with CREATION");
        return "redirect:/admin/tag";
    }

    @PostMapping("/edit") 
    public String updateTag(long id, String nameTag){
        boolean isSuccess = this.tagService.updateTag(id, nameTag.toLowerCase());
        System.out.println(isSuccess ? "Tag: " + id + " was updated successfully" : "something went wrong with UPDATE");
        return "redirect:/admin/tag";
    }

    @PostMapping("/delete")
    public String deleteTag(long id){
        boolean isSuccess = this.tagService.deleteTag(id);
        System.out.println(isSuccess ? "Tag: " + id + " was deleted successfully" : "something went wrong with DELETEION");
        return "redirect:/admin/tag";
    }
}