package com.kelompok7.inskawe.controllers;

import jakarta.servlet.http.HttpSession;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
        if (username == null) {
            List<GambarDTO> semuaGambar = galeriRepository.findAllGambar();
            // Ambil maksimal 5 gambar terbaru untuk slideshow
            List<GambarDTO> gambarSlideshow = semuaGambar.stream().limit(5).toList();
            model.addAttribute("gambarSlideshow", gambarSlideshow);
            return "slideShow";
        }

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

        if (idImg == null) {
            return "redirect:/";
        }

        GambarDTO gambar = galeriRepository.findGambarById(idImg);
        if (gambar == null) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        model.addAttribute("username", username);
        model.addAttribute("gambar", gambar);
        model.addAttribute("isLiked", galeriRepository.isLikedByUser(idImg, username));
        model.addAttribute("jumlahLike", galeriRepository.countLikes(idImg));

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

    @PostMapping("/detail-postingan/{idImg}/like")
    public String toggleLike(@PathVariable Long idImg, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }

        galeriRepository.toggleLike(idImg, username);
        return "redirect:/detail-postingan?id=" + idImg;
    }

    @PostMapping("/detail-postingan/{idImg}/komentar")
    public String tambahKomentarDetail(
            @PathVariable Long idImg,
            @RequestParam String isiComment,
            HttpSession session) {

        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }

        if (isiComment != null && !isiComment.trim().isEmpty() && isiComment.trim().length() <= 255) {
            galeriRepository.insertComment(idImg, username, isiComment);
        }

        return "redirect:/detail-postingan?id=" + idImg;
    }

    // ini bekas gw testing nanti kalo uda ada yang asli hapus aja
    @GetMapping("/login")
    public String simulasiLogin(HttpSession session) {
        session.setAttribute("username", "MacSherry");
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String simulasiLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

}
