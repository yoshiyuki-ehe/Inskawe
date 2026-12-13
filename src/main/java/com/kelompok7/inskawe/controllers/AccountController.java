package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.implementations.JdbcAccountRepository;

@Controller
@RequestMapping("/admin/accounts")
public class AccountController {
    private static final int PAGE_SIZE = 10;
    
    @Autowired 
    private JdbcAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

<<<<<<< HEAD
    @GetMapping("/accounts")
=======

    @GetMapping
>>>>>>> cfe32f47d54e5da2e55bb8231a2ec0462cf10ecc
    public String accounts(
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "all") String searchBy,
            @RequestParam(defaultValue = "1") int page,
            Model model) {
        long totalUsers = accountRepository.countUsers(keyword, searchBy);
        int totalPages = (int) Math.max(1L, (totalUsers + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        long offset = (long) (currentPage - 1) * PAGE_SIZE;
        List<UserData> users = accountRepository.findUsers(
                sort, direction, keyword, searchBy, PAGE_SIZE, offset);

        model.addAttribute("users", users);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("keyword", keyword);
        model.addAttribute("searchBy", searchBy);
<<<<<<< HEAD
        return "admin_accounts";
=======
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("account", "account");
        return "admin/accounts";
    }

    @PostMapping("/delete")
    public String deleteUser(
        @RequestParam(defaultValue = "id") String deleteBy,
        @RequestParam("account") String account,
        RedirectAttributes redirectAttributes) {
        if (accountRepository.deleteUser(account, deleteBy)) {
            redirectAttributes.addFlashAttribute("successMessage", "Akun berhasil dihapus dengan " + deleteBy + ": " + account);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Akun tidak ditemukan; tidak ada akun yang dihapus.");
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/create")
    public String createUser(
        @RequestParam("username") String username,
        @RequestParam("full_name") String fullName,
        @RequestParam("role") String role,
        @RequestParam("email") String email,
        @RequestParam("password") String password,
        RedirectAttributes redirectAttributes) {
        UserData newUser = new UserData();
        newUser.setUsername(username);
        newUser.setFull_name(fullName);
        newUser.setRole(role);
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(password));

        if (accountRepository.createUser(newUser)) {
            redirectAttributes.addFlashAttribute("successMessage", "Akun berhasil dibuat: " + username);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal membuat akun; mungkin username sudah ada.");
        }
        return "redirect:/admin/accounts";
>>>>>>> cfe32f47d54e5da2e55bb8231a2ec0462cf10ecc
    }
}

