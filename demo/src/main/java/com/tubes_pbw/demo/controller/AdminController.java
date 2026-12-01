package com.tubes_pbw.demo.controller;

import com.tubes_pbw.demo.service.DummyDataService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller untuk halaman-halaman khusus Role Admin:
 * 1. User Management (/admin/users)
 * 2. Tag Management (/admin/tags)
 * 3. Grafik Statistik Tag (/admin/stats)
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private DummyDataService dummyDataService;

    // 1. Halaman Manajemen Pengguna
    @GetMapping("/users")
    public String userManagementPage(Model model, HttpSession session) {
        setAdminSession(session);
        model.addAttribute("users", dummyDataService.getUsers());
        model.addAttribute("activePage", "admin-users");
        return "admin-users";
    }

    // 2. Halaman Manajemen Tag
    @GetMapping("/tags")
    public String tagManagementPage(Model model, HttpSession session) {
        setAdminSession(session);
        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("activePage", "admin-tags");
        return "admin-tags";
    }

    // 3. Halaman Grafik Statistik Penggunaan Tag
    @GetMapping("/stats")
    public String tagStatisticsPage(Model model, HttpSession session) {
        setAdminSession(session);
        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("totalUsers", dummyDataService.getUsers().size());
        model.addAttribute("totalPictures", dummyDataService.getPictures().size());
        model.addAttribute("totalTags", dummyDataService.getTags().size());
        model.addAttribute("topTag", "sunset");
        model.addAttribute("activePage", "admin-stats");
        return "admin-stats";
    }

    private void setAdminSession(HttpSession session) {
        session.setAttribute("role", "ADMIN");
        session.setAttribute("currentUsername", "admin_inskawe");
        session.setAttribute("currentFullName", "Admin Utama Inskawe");
    }
}
