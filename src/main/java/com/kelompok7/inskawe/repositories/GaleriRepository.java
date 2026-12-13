package com.kelompok7.inskawe.repositories;

import com.kelompok7.inskawe.models.GambarDTO;
import java.util.List;

public interface GaleriRepository {

    List<String> findAllTagNames();

    List<GambarDTO> getFilteredGambar(String keyword, List<String> tags, String sort);

    List<GambarDTO> findAllGambar();

    List<GambarDTO> findByKeyword(String keyword);

    List<GambarDTO> findByTags(List<String> tags);

    List<GambarDTO> findByKeywordAndTags(String keyword, List<String> tags);

    List<GambarDTO> sortGambar(List<GambarDTO> list, String sort);

    GambarDTO findGambarById(Long idImg);

    List<String> findTagsByImageId(Long idImg);

    byte[] findImageBytesById(Long idImg);

    void toggleLike(Long idImg, String username);

    boolean isLikedByUser(Long idImg, String username);

    int countLikes(Long idImg);

    // dari sini kebawah bikinan cavel
    List<GambarDTO> getPaginatedGambar(List<GambarDTO> daftarGambar, int currentPage, int galleryPageSize);

    List<GambarDTO> findGambarByUserId(Long userId);

    GambarDTO findGambarByIdAndUserId(Long idImg, Long userId);

    void saveNewImage(Long userId, byte[] imageBytes, String description, List<String> tagNames);

    boolean updateImageByUser(Long idImg, Long userId, byte[] newImageBytes, String description, List<String> tagNames);

    boolean deleteImageByUser(Long idImg, Long userId);
}
