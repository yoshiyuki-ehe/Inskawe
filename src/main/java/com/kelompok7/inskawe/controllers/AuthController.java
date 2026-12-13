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
    public String halamanLogin(HttpSession session) {
        if (session.getAttribute("username") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String password,
            HttpSession session,
            Model model) {

        String usernameBersih = username.trim();

        if (usernameBersih.isEmpty() || password.isEmpty()) {
            model.addAttribute("serverError", "Username dan password wajib diisi.");
            model.addAttribute("enteredUsername", usernameBersih);
            return "login";
        }

        Optional<Account> hasilAkun = accountRepository.findByUsername(usernameBersih);
        if (hasilAkun.isEmpty() || !passwordEncoder.matches(password, hasilAkun.get().getPassword())) {
            model.addAttribute("serverError", "Username atau password tidak sesuai.");
            model.addAttribute("enteredUsername", usernameBersih);
            return "login";
        }

        Account akun = hasilAkun.get();
        session.setAttribute("userId", akun.getId());
        session.setAttribute("username", akun.getUsername());
        session.setAttribute("role", akun.getRole());

        return "redirect:/";
    }

    @GetMapping("/register")
    public String halamanRegister(HttpSession session) {
        if (session.getAttribute("username") != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String prosesRegister(
            @RequestParam(defaultValue = "") String fullName,
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmPassword,
            Model model) {

        String namaLengkapBersih = fullName.trim();
        String usernameBersih = username.trim();
        String emailBersih = email.trim();

        if (namaLengkapBersih.isEmpty() || usernameBersih.isEmpty() || emailBersih.isEmpty() || password.isEmpty()) {
            return tampilkanErrorRegister(model, "Semua kolom wajib diisi.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (usernameBersih.contains(" ") || usernameBersih.length() < 3 || usernameBersih.length() > 50) {
            return tampilkanErrorRegister(model, "Username harus 3-50 karakter dan tanpa spasi.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (!emailBersih.contains("@") || !emailBersih.contains(".")) {
            return tampilkanErrorRegister(model, "Format email tidak valid.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (password.length() < 6) {
            return tampilkanErrorRegister(model, "Password minimal 6 karakter.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (!password.equals(confirmPassword)) {
            return tampilkanErrorRegister(model, "Konfirmasi password tidak sama.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (accountRepository.existsByUsername(usernameBersih)) {
            return tampilkanErrorRegister(model, "Username '" + usernameBersih + "' sudah terdaftar.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        if (accountRepository.existsByEmail(emailBersih)) {
            return tampilkanErrorRegister(model, "Email '" + emailBersih + "' sudah digunakan.", namaLengkapBersih, usernameBersih, emailBersih);
        }

        String passwordHash = passwordEncoder.encode(password);
        accountRepository.saveNewAccount(usernameBersih, emailBersih, namaLengkapBersih, passwordHash);

        return "redirect:/login?registered=true";
    }

    @PostMapping("/logout")
    public String prosesLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private String tampilkanErrorRegister(Model model, String pesanError, String namaLengkap, String username, String email) {
        model.addAttribute("serverError", pesanError);
        model.addAttribute("enteredFullName", namaLengkap);
        model.addAttribute("enteredUsername", username);
        model.addAttribute("enteredEmail", email);
        return "register";
    }
}
