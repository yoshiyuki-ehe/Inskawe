package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.implementations.JdbcAccountRepository;

@Controller
@RequestMapping("/admin/account")
public class AccountController {
    
    @Autowired 
    private final JdbcAccountRepository accountRepository;

    public AccountController(JdbcAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping
    public String accounts(Model model) {
        List<UserData> users = accountRepository.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("account", "account");
        return "admin/accounts";
    }
}
