package com.kelompok7.inskawe.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {


    @GetMapping({ "/", "/admin" })
    public String defaultPage() {
        return "admin_accounts";
    }

    @GetMapping({ "/admin/tags", "/tags" })
    public String tags() {
        return "admin_tags";
    }
}
