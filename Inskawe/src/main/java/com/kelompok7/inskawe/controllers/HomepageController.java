package com.kelompok7.inskawe.controllers;

import jakarta.servlet.http.HttpSession;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.repositories.GaleriRepository;

@Controller
public class HomepageController {

    private GaleriRepository galeriRepository;

    public HomepageController(GaleriRepository galeriRepository) {
        this.galeriRepository = galeriRepository;

    }

    @GetMapping("/")
    public String homepage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "terbaru") String sort,
            HttpSession session,
            Model model) {

        String username = (String) session.getAttribute("username");
        List<GambarDTO> daftarGambar = galeriRepository.getFilteredGambar(keyword, tags, sort);
        List<String> daftarSemuaTag = galeriRepository.findAllTagNames();

        model.addAttribute("username", username);
        model.addAttribute("daftarGambar", daftarGambar);
        model.addAttribute("daftarSemuaTag", daftarSemuaTag);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedTags", tags != null ? tags : List.of());
        model.addAttribute("sort", sort);

        return "homepage";
    }

    @GetMapping("/eksplorasi")
    public String eksplorasi(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/";
        }
        model.addAttribute("username", username);
        return "eksplorasi";
    }

    @GetMapping("/gallery-saya")
    public String galleriSaya(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/";
        }
        model.addAttribute("username", username);
        return "gallery-saya";
    }

    @GetMapping("/unggah")
    public String unggah(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/";
        }
        model.addAttribute("username", username);
        return "unggah";
    }

    @GetMapping("/detail-postingan")
    public String detailPostingan(
            @RequestParam(name = "id", required = false) Long idImg,
            HttpSession session,
            Model model) {

        GambarDTO gambar = galeriRepository.findGambarById(idImg);
        if (gambar == null) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        model.addAttribute("username", username);
        model.addAttribute("gambar", gambar);

        return "detailPostingan";
    }

    @GetMapping("/gambar/{id}")
    public org.springframework.http.ResponseEntity<byte[]> tampilkanGambar(
            @org.springframework.web.bind.annotation.PathVariable Long id) {
        byte[] data = galeriRepository.findImageBytesById(id);
        if (data == null || data.length == 0) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.IMAGE_JPEG)
                .body(data);
    }

    @GetMapping("/login")
    public String simulasiLogin(HttpSession session) {
        session.setAttribute("username", "Testerxxx");
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String simulasiLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

}
