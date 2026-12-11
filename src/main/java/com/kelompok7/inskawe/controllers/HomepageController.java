package com.kelompok7.inskawe.controllers;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.repositories.GaleriRepository;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        if (userId == null || username == null) {
            return "redirect:/login?needLogin=true";
        }

        List<GambarDTO> gambarSaya = galeriRepository.findGambarByUserId(userId);
        model.addAttribute("username", username);
        model.addAttribute("daftarGambar", gambarSaya);
        return "gallery-saya";
    }

    @GetMapping("/unggah")
    public String unggah(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        if (userId == null || username == null) {
            return "redirect:/login?needLogin=true";
        }

        model.addAttribute("username", username);
        model.addAttribute("daftarSemuaTag", galeriRepository.findAllTagNames());
        return "unggah";
    }

    @PostMapping("/unggah")
    public String prosesUnggah(
            @RequestParam("fileGambar") MultipartFile fileGambar,
            @RequestParam("deskripsi") String deskripsi,
            @RequestParam(value = "tags", required = false) List<String> tags,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login?needLogin=true";
        }

        if (fileGambar == null || fileGambar.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Pilih file gambar terlebih dahulu.");
            return "redirect:/unggah";
        }

        String contentType = fileGambar.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            redirectAttributes.addFlashAttribute("error", "File yang diunggah harus berupa gambar.");
            return "redirect:/unggah";
        }

        String deskripsiBersih = deskripsi != null ? deskripsi.trim() : "";
        if (deskripsiBersih.isEmpty() || deskripsiBersih.length() > 120) {
            redirectAttributes.addFlashAttribute("error", "Deskripsi wajib diisi (maksimal 120 karakter).");
            return "redirect:/unggah";
        }

        if (tags == null || tags.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Pilih minimal satu tag untuk gambar ini.");
            return "redirect:/unggah";
        }

        try {
            galeriRepository.saveNewImage(userId, fileGambar.getBytes(), deskripsiBersih, tags);
            redirectAttributes.addFlashAttribute("success", "Gambar berhasil diunggah.");
            return "redirect:/gallery-saya";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Gagal membaca file gambar.");
            return "redirect:/unggah";
        }
    }

    @GetMapping("/gallery-saya/ganti/{id}")
    public String formGantiGambar(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        if (userId == null || username == null) {
            return "redirect:/login?needLogin=true";
        }

        GambarDTO gambar = galeriRepository.findGambarByIdAndUserId(id, userId);
        if (gambar == null) {
            redirectAttributes.addFlashAttribute("error", "Gambar tidak ditemukan atau bukan milik Anda.");
            return "redirect:/gallery-saya";
        }

        model.addAttribute("username", username);
        model.addAttribute("gambar", gambar);
        model.addAttribute("daftarSemuaTag", galeriRepository.findAllTagNames());
        return "ganti-gambar";
    }

    @PostMapping("/gallery-saya/ganti/{id}")
    public String prosesGantiGambar(
            @PathVariable Long id,
            @RequestParam(value = "fileGambar", required = false) MultipartFile fileGambar,
            @RequestParam("deskripsi") String deskripsi,
            @RequestParam(value = "tags", required = false) List<String> tags,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login?needLogin=true";
        }

        String deskripsiBersih = deskripsi != null ? deskripsi.trim() : "";
        if (deskripsiBersih.isEmpty() || deskripsiBersih.length() > 120) {
            redirectAttributes.addFlashAttribute("error", "Deskripsi wajib diisi (maksimal 120 karakter).");
            return "redirect:/gallery-saya/ganti/" + id;
        }

        if (tags == null || tags.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Pilih minimal satu tag untuk gambar ini.");
            return "redirect:/gallery-saya/ganti/" + id;
        }

        byte[] newBytes = null;
        if (fileGambar != null && !fileGambar.isEmpty()) {
            String contentType = fileGambar.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                redirectAttributes.addFlashAttribute("error", "File pengganti harus berupa gambar.");
                return "redirect:/gallery-saya/ganti/" + id;
            }
            try {
                newBytes = fileGambar.getBytes();
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error", "Gagal membaca file gambar baru.");
                return "redirect:/gallery-saya/ganti/" + id;
            }
        }

        boolean berhasil = galeriRepository.updateImageByUser(id, userId, newBytes, deskripsiBersih, tags);
        if (!berhasil) {
            redirectAttributes.addFlashAttribute("error", "Gambar tidak ditemukan atau bukan milik Anda.");
            return "redirect:/gallery-saya";
        }

        redirectAttributes.addFlashAttribute("success", "Gambar berhasil diperbarui.");
        return "redirect:/gallery-saya";
    }

    @PostMapping("/gallery-saya/hapus/{id}")
    public String hapusGambar(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login?needLogin=true";
        }

        boolean terhapus = galeriRepository.deleteImageByUser(id, userId);
        if (terhapus) {
            redirectAttributes.addFlashAttribute("success", "Gambar berhasil dihapus.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Gambar tidak ditemukan atau bukan milik Anda.");
        }
        return "redirect:/gallery-saya";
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
