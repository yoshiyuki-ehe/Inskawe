package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.implementations.JdbcAccountRepository;

@Controller
@RequestMapping("/admin")
public class AccountController {
    
    @Autowired 
    private final JdbcAccountRepository accountRepository;

    public AccountController(JdbcAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/accounts")
    public String accounts(
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {
        List<UserData> users = accountRepository.findAllUsers(sort, direction);
        model.addAttribute("users", users);
        return "admin_accounts";
    }
}
