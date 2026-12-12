package com.kelompok7.inskawe.repositories;

import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.models.KomentarDTO;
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

    List<KomentarDTO> findCommentsByImageId(Long idImg);

    void insertComment(Long idImg, String username, String isiComment);

    byte[] findImageBytesById(Long idImg);

    void toggleLike(Long idImg, String username);

    boolean isLikedByUser(Long idImg, String username);

    int countLikes(Long idImg);
}