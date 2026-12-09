package com.kelompok7.inskawe.controllers;

import com.kelompok7.inskawe.models.Account;
import com.kelompok7.inskawe.repositories.AccountRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("username") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String password,
            HttpSession session,
            Model model) {

        String cleanUsername = username.trim();

        if (cleanUsername.isEmpty() || password.isEmpty()) {
            model.addAttribute("serverError", "Username dan password wajib diisi!");
            model.addAttribute("enteredUsername", cleanUsername);
            return "login";
        }

        Optional<Account> accountOpt = accountRepository.findByUsername(cleanUsername);
        if (accountOpt.isEmpty() || !passwordEncoder.matches(password, accountOpt.get().getPassword())) {
            model.addAttribute("serverError", "Username atau password tidak sesuai!");
            model.addAttribute("enteredUsername", cleanUsername);
            return "login";
        }

        Account account = accountOpt.get();
        session.setAttribute("userId", account.getId());
        session.setAttribute("username", account.getUsername());
        session.setAttribute("fullName", account.getFullName());
        session.setAttribute("role", account.getRole());

        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("username") != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @RequestParam(defaultValue = "") String fullName,
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmPassword,
            Model model) {

        String cleanFullName = fullName.trim();
        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        if (cleanFullName.isEmpty() || cleanUsername.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            return sendRegisterError(model, "Semua kolom pendaftaran wajib diisi!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (cleanUsername.contains(" ") || cleanUsername.length() < 3 || cleanUsername.length() > 50) {
            return sendRegisterError(model, "Username harus 3-50 karakter dan tidak boleh mengandung spasi!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return sendRegisterError(model, "Format alamat email tidak valid!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (password.length() < 6) {
            return sendRegisterError(model, "Password minimal harus terdiri dari 6 karakter!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (!password.equals(confirmPassword)) {
            return sendRegisterError(model, "Konfirmasi password tidak sama dengan password!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (accountRepository.existsByUsername(cleanUsername)) {
            return sendRegisterError(model, "Username '" + cleanUsername + "' sudah terdaftar!", cleanFullName, cleanUsername, cleanEmail);
        }

        if (accountRepository.existsByEmail(cleanEmail)) {
            return sendRegisterError(model, "Email '" + cleanEmail + "' sudah digunakan akun lain!", cleanFullName, cleanUsername, cleanEmail);
        }

        String hashedPassword = passwordEncoder.encode(password);
        accountRepository.saveNewAccount(cleanUsername, cleanEmail, cleanFullName, hashedPassword);

        return "redirect:/login?registered=true";
    }

    @PostMapping("/logout")
    public String processLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String processLogoutGet(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private String sendRegisterError(Model model, String errorMessage, String fullName, String username, String email) {
        model.addAttribute("serverError", errorMessage);
        model.addAttribute("enteredFullName", fullName);
        model.addAttribute("enteredUsername", username);
        model.addAttribute("enteredEmail", email);
        return "register";
    }
}
