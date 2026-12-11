package com.kelompok7.inskawe.controllers;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.repositories.GaleriRepository;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomepageController {

    private static final int GALLERY_PAGE_SIZE = 6;

    private final GaleriRepository galeriRepository;

    public HomepageController(GaleriRepository galeriRepository) {
        this.galeriRepository = galeriRepository;
    }

    @GetMapping("/")
    public String homepage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "terbaru") String sort,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        String username = (String) session.getAttribute("username");

        // Jika pengunjung belum login (Guest), tampilkan Landing Page sementara (index.html)
        if (username == null) {
            return "index";
        }

        // Jika sudah login, tampilkan Galeri Komunitas beserta perhitungan Paginasi
        List<GambarDTO> semuaGambar = galeriRepository.getFilteredGambar(keyword, tags, sort);
        List<String> daftarSemuaTag = galeriRepository.findAllTagNames();

        int totalItems = semuaGambar.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / GALLERY_PAGE_SIZE));
        int currentPage = Math.max(1, Math.min(page, totalPages));

        List<GambarDTO> daftarGambarHalaman = galeriRepository.getPaginatedGambar(
                semuaGambar, currentPage, GALLERY_PAGE_SIZE);

        model.addAttribute("username", username);
        model.addAttribute("role", session.getAttribute("role"));
        model.addAttribute("daftarGambar", daftarGambarHalaman);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("daftarSemuaTag", daftarSemuaTag);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedTags", tags != null ? tags : new ArrayList<>());
        model.addAttribute("sort", sort);

        return "homepage";
    }

    // Rute opsional jika ingin melihat halaman Landing Page kapan saja
    @GetMapping("/landing")
    public String landingPage(HttpSession session, Model model) {
        model.addAttribute("username", session.getAttribute("username"));
        return "index";
    }

    @GetMapping("/gambar/{id}")
    public ResponseEntity<byte[]> tampilkanGambar(@PathVariable Long id) {
        byte[] imageBytes = galeriRepository.findImageBytesById(id);
        if (imageBytes == null || imageBytes.length == 0) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imageBytes);
    }

    @PostMapping("/gambar/{id}/komentar")
    public String tambahKomentar(
            @PathVariable Long id,
            @RequestParam String isiComment,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login?needLogin=true";
        }
        if (isiComment != null && !isiComment.trim().isEmpty()) {
            galeriRepository.insertComment(id, userId, isiComment);
        }
        return "redirect:/";
    }

    @PostMapping("/api/gambar/{id}/komentar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> tambahKomentarAjax(
            @PathVariable Long id,
            @RequestParam String isiComment,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        if (userId == null || username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Harus login untuk mengirim komentar."));
        }

        String trimmed = isiComment != null ? isiComment.trim() : "";
        if (trimmed.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Komentar tidak boleh kosong."));
        }

        galeriRepository.insertComment(id, userId, trimmed);
        return ResponseEntity.ok(Map.of(
                "username", username,
                "isiComment", trimmed));
    }

    @GetMapping("/eksplorasi")
    public String eksplorasi(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login?needLogin=true";
        }
        model.addAttribute("username", username);
        return "eksplorasi";
    }

    @GetMapping("/gallery-saya")
    public String galleriSaya(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login?needLogin=true";
        }
        model.addAttribute("username", username);
        return "gallery-saya";
    }

    @GetMapping("/unggah")
    public String unggah(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login?needLogin=true";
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
}
