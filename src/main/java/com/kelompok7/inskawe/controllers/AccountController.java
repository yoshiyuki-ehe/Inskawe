package com.kelompok7.inskawe.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/admin/account")
public class AccountController {
    private static final int PAGE_SIZE = 10;
    
    @Autowired 
    private JdbcAccountRepository accountRepository;


    @GetMapping("/accounts")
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
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        return "admin_accounts";
    }
    @GetMapping
    public String accounts(Model model) {
        List<UserData> users = accountRepository.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("account", "account");
        return "admin/accounts";
    }

    @PostMapping("/accounts/delete")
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
}

