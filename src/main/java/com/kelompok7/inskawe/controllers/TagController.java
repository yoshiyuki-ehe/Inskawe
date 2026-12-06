package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.services.TagService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;


@Controller
@RequestMapping("/admin/tag")                                                                              
public class TagController {

    @Autowired 
    private TagService tagService;

    @GetMapping 
    public String tags(
        @RequestParam(required = false, name = "keyword") String keyword, 
        Model model) {

        List<Tag> tags;
        if(keyword == null || keyword.isBlank())
            tags = tagService.getTags();
        else 
            tags = tagService.searchTag(keyword);
        
        model.addAttribute("tags", tags);
        model.addAttribute("keyword", keyword);
        return "admin/tags";
    }

    @GetMapping("/filter")
    public String filterTags(
        @RequestParam(required = false, name = "name") String name, 
        @RequestParam(required = false, name = "total-likes") String totalLikes, 
        @RequestParam(required = false, name = "total-used") String totalUsed,
        Model model){

        if(name != null){
            
        }

        if(totalLikes != null){

        }

        if(totalUsed != null){

        }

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