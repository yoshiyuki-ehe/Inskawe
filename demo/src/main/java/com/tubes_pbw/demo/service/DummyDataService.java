package com.tubes_pbw.demo.service;

import com.tubes_pbw.demo.model.Picture;
import com.tubes_pbw.demo.model.SlideItem;
import com.tubes_pbw.demo.model.Tag;
import com.tubes_pbw.demo.model.User;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service penyedia data dummy sementara agar halaman Thymeleaf bersifat dinamis
 * sebelum database PostgreSQL dan ERD selesai dibuat.
 */
@Service
public class DummyDataService {

    public List<SlideItem> getSlides() {
        List<SlideItem> slides = new ArrayList<>();
        slides.add(new SlideItem(
                "/images/slide-sunset.svg",
                "Senja di Pantai Selatan",
                "Abadikan momen matahari terbenam terbaikmu dan bagikan ke seluruh komunitas.",
                "@cavell_g"
        ));
        slides.add(new SlideItem(
                "/images/slide-mountain.svg",
                "Petualangan Puncak Pegunungan",
                "Temukan ribuan inspirasi fotografi alam menggunakan fitur pencarian multi-tag.",
                "@nadia_putri"
        ));
        slides.add(new SlideItem(
                "/images/slide-city.svg",
                "Gemerlap Sudut Kota Malam",
                "Eksplorasi karya fotografi jalanan dari kreator berbakat di sekitar kampus.",
                "@kevin_pratama"
        ));
        return slides;
    }

    public List<Tag> getTags() {
        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag(1, "sunset", 18, 90));
        tags.add(new Tag(2, "vacation", 15, 75));
        tags.add(new Tag(3, "nature", 12, 60));
        tags.add(new Tag(4, "cityscape", 9, 45));
        tags.add(new Tag(5, "campus", 7, 35));
        tags.add(new Tag(6, "culinary", 4, 20));
        return tags;
    }

    public List<User> getUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User(1, "admin_inskawe", "Admin Utama Inskawe", "$2a$10$hashDummyAdmin123", "ADMIN", 0, "01-09-2026"));
        users.add(new User(2, "cavell_g", "Cavell Gunawan", "$2a$10$hashDummyCavell123", "USER", 3, "05-09-2026"));
        users.add(new User(3, "nadia_putri", "Nadia Putri Maharani", "$2a$10$hashDummyNadia123", "USER", 2, "10-09-2026"));
        users.add(new User(4, "kevin_pratama", "Kevin Pratama Wijaya", "$2a$10$hashDummyKevin123", "USER", 1, "14-09-2026"));
        users.add(new User(5, "rina_wijaya", "Rina Kartika Wijaya", "$2a$10$hashDummyRina123", "USER", 2, "20-09-2026"));
        return users;
    }

    public List<Picture> getPictures() {
        List<Picture> pictures = new ArrayList<>();
        pictures.add(new Picture(
                1,
                "/images/slide-sunset.svg",
                "Langit jingga sore hari saat liburan akhir pekan di tepi pantai bersama teman-teman.",
                "cavell_g",
                "Cavell Gunawan",
                Arrays.asList("sunset", "vacation", "nature"),
                24,
                "20-11-2026"
        ));
        pictures.add(new Picture(
                2,
                "/images/slide-mountain.svg",
                "Kabut pagi menyelimuti lembah hijau setelah pendakian dua jam yang sangat menyegarkan.",
                "nadia_putri",
                "Nadia Putri Maharani",
                Arrays.asList("nature", "vacation"),
                19,
                "21-11-2026"
        ));
        pictures.add(new Picture(
                3,
                "/images/slide-city.svg",
                "Lampu jalanan dan gedung tinggi menciptakan pantulan warna indah sesudah hujan reda.",
                "kevin_pratama",
                "Kevin Pratama Wijaya",
                Arrays.asList("cityscape"),
                15,
                "22-11-2026"
        ));
        pictures.add(new Picture(
                4,
                "/images/pic-campus.svg",
                "Suasana sore di taman kampus sambil mengerjakan tugas besar pemrograman web.",
                "cavell_g",
                "Cavell Gunawan",
                Arrays.asList("campus", "sunset"),
                31,
                "23-11-2026"
        ));
        pictures.add(new Picture(
                5,
                "/images/pic-coffee.svg",
                "Secangkir kopi hangat menemani sesi diskusi kelompok di sore yang tenang.",
                "rina_wijaya",
                "Rina Kartika Wijaya",
                Arrays.asList("culinary", "campus"),
                12,
                "24-11-2026"
        ));
        pictures.add(new Picture(
                6,
                "/images/pic-ocean.svg",
                "Ombak biru jernih dan angin pantai membuat liburan semester ini terasa sempurna.",
                "cavell_g",
                "Cavell Gunawan",
                Arrays.asList("vacation", "sunset"),
                27,
                "25-11-2026"
        ));
        return pictures;
    }

    public List<Picture> getPicturesByUsername(String username) {
        List<Picture> result = new ArrayList<>();
        for (Picture pic : getPictures()) {
            if (pic.getUploaderUsername().equals(username)) {
                result.add(pic);
            }
        }
        return result;
    }

    public Picture getPictureById(Integer id) {
        for (Picture pic : getPictures()) {
            if (pic.getId().equals(id)) {
                return pic;
            }
        }
        return getPictures().get(0);
    }
}
