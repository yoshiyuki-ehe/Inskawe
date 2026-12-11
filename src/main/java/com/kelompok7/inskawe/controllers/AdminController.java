package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kelompok7.inskawe.models.Tag;
import com.kelompok7.inskawe.services.TagService;


/**
 * @author @esevel18
 * AdminController
 */


@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired 
    private TagService tagService;

    @GetMapping("/dashboard")
    public String defaultPage(Model model) {
        List<Tag> top5MostLikedTags = tagService.getTop5MostLikedTags();
        List<Tag> top5MostUsedTags = tagService.getTop5MostUsedTags();

        model.addAttribute("top5MostLikedTags", top5MostLikedTags);
        model.addAttribute("top5MostUsedTags", top5MostUsedTags);
        model.addAttribute("dashboard", "dashboard");

        return "admin/dashboard";
    }

    @GetMapping("/profile")
    public String getProifle(Model model) {
        model.addAttribute("profile", "profile");
        model.addAttribute("username", "@bambang");
        model.addAttribute("fullName", "BAMBANG");
        model.addAttribute("email", "bambang@gmail.com");
        return "admin/profile";
    }
    
}
