package com.kelompok7.inskawe.controllers;

import org.springframework.web.bind.annotation.GetMapping;

public class ErrorController {
    @GetMapping("/error")
    public String getError(){
        return "error";
    }
}
