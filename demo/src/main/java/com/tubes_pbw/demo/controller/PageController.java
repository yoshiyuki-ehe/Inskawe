package com.tubes_pbw.demo.controller;

import com.tubes_pbw.demo.model.Picture;
import com.tubes_pbw.demo.service.DummyDataService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller untuk menangani perpindahan halaman Guest dan Pengguna (User).
 * Fokus saat ini hanya untuk merender tampilan Thymeleaf dan navigasi halaman.
 */
@Controller
public class PageController {

    @Autowired
    private DummyDataService dummyDataService;

    // 1. Halaman Utama Guest (tanpa perlu login)
    @GetMapping("/")
    public String homePage(Model model, HttpSession session) {
        ensureDefaultSession(session);
        model.addAttribute("slides", dummyDataService.getSlides());
        model.addAttribute("featuredPictures", dummyDataService.getPictures().subList(0, 3));
        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("activePage", "home");
        return "index";
    }

    // 2. Halaman Login
    @GetMapping("/login")
    public String loginPage(Model model, HttpSession session) {
        ensureDefaultSession(session);
        model.addAttribute("activePage", "login");
        return "login";
    }

    // Simulasi pindah halaman saat form login dikirim
    @PostMapping("/login")
    public String processDummyLogin(
            @RequestParam(defaultValue = "cavell_g") String username,
            HttpSession session) {
        if (username.toLowerCase().contains("admin")) {
            session.setAttribute("role", "ADMIN");
            session.setAttribute("currentUsername", "admin_inskawe");
            session.setAttribute("currentFullName", "Admin Utama Inskawe");
            return "redirect:/admin/users";
        }
        session.setAttribute("role", "USER");
        session.setAttribute("currentUsername", "cavell_g");
        session.setAttribute("currentFullName", "Cavell Gunawan");
        return "redirect:/gallery";
    }

    // 3. Halaman Registrasi Akun Baru
    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        ensureDefaultSession(session);
        model.addAttribute("activePage", "register");
        return "register";
    }

    // 4. Logout / Kembali ke Guest
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // Tombol bantu di bar atas untuk pindah tampilan role dengan cepat saat demo frontend
    @GetMapping("/switch-role")
    public String switchDemoRole(@RequestParam String role, HttpSession session) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            session.setAttribute("role", "ADMIN");
            session.setAttribute("currentUsername", "admin_inskawe");
            session.setAttribute("currentFullName", "Admin Utama Inskawe");
            return "redirect:/admin/users";
        } else if ("USER".equalsIgnoreCase(role)) {
            session.setAttribute("role", "USER");
            session.setAttribute("currentUsername", "cavell_g");
            session.setAttribute("currentFullName", "Cavell Gunawan");
            return "redirect:/gallery";
        } else {
            session.invalidate();
            return "redirect:/";
        }
    }

    // 5. Halaman Gallery Grid Pengguna
    @GetMapping("/gallery")
    public String galleryPage(Model model, HttpSession session) {
        if (session.getAttribute("role") == null || "GUEST".equals(session.getAttribute("role"))) {
            session.setAttribute("role", "USER");
            session.setAttribute("currentUsername", "cavell_g");
            session.setAttribute("currentFullName", "Cavell Gunawan");
        }
        model.addAttribute("pictures", dummyDataService.getPictures());
        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("activePage", "gallery");
        return "gallery";
    }

    // 6. Halaman Kreasi Tim: Galeri Saya (Foto milik pengguna sendiri)
    @GetMapping("/my-gallery")
    public String myGalleryPage(Model model, HttpSession session) {
        session.setAttribute("role", "USER");
        session.setAttribute("currentUsername", "cavell_g");
        session.setAttribute("currentFullName", "Cavell Gunawan");

        List<Picture> myPictures = dummyDataService.getPicturesByUsername("cavell_g");
        model.addAttribute("myPictures", myPictures);
        model.addAttribute("totalLikes", 82);
        model.addAttribute("activePage", "my-gallery");
        return "my-gallery";
    }

    // 7. Halaman Unggah Gambar Baru
    @GetMapping("/gallery/upload")
    public String uploadPage(Model model, HttpSession session) {
        session.setAttribute("role", "USER");
        session.setAttribute("currentUsername", "cavell_g");
        session.setAttribute("currentFullName", "Cavell Gunawan");

        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("activePage", "upload");
        return "upload";
    }

    // 8. Halaman Edit / Ganti Gambar
    @GetMapping("/gallery/edit/{id}")
    public String editPicturePage(@PathVariable Integer id, Model model, HttpSession session) {
        session.setAttribute("role", "USER");
        session.setAttribute("currentUsername", "cavell_g");
        session.setAttribute("currentFullName", "Cavell Gunawan");

        Picture picture = dummyDataService.getPictureById(id);
        model.addAttribute("picture", picture);
        model.addAttribute("tags", dummyDataService.getTags());
        model.addAttribute("activePage", "gallery");
        return "edit-picture";
    }

    private void ensureDefaultSession(HttpSession session) {
        if (session.getAttribute("role") == null) {
            session.setAttribute("role", "GUEST");
        }
    }
}
