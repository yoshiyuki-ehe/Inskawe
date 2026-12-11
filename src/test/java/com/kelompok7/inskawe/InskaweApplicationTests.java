package com.kelompok7.inskawe;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.kelompok7.inskawe.config.SecurityConfig;
import com.kelompok7.inskawe.controllers.AuthController;
import com.kelompok7.inskawe.controllers.HomepageController;
import com.kelompok7.inskawe.models.Account;
import com.kelompok7.inskawe.models.GambarDTO;
import com.kelompok7.inskawe.repositories.AccountRepository;
import com.kelompok7.inskawe.repositories.GaleriRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({HomepageController.class, AuthController.class})
@Import(SecurityConfig.class)
class InskaweApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private GaleriRepository galeriRepository;

    @Test
    void testLandingRegisterLoginAndPaginationFlow() throws Exception {
        // 1. Guest membuka "/" -> tampil Landing Page sementara (index.html)
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        // 2. Buka halaman Login & Register
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));

        // 3. Proses Register -> simpan akun dengan BCrypt lalu redirect ke /login?registered=true
        when(accountRepository.existsByUsername("cavell_g")).thenReturn(false);
        when(accountRepository.existsByEmail("cavell@unpar.ac.id")).thenReturn(false);

        mockMvc.perform(post("/register")
                .param("fullName", "Cavell Gunawan")
                .param("username", "cavell_g")
                .param("email", "cavell@unpar.ac.id")
                .param("password", "rahasia123")
                .param("confirmPassword", "rahasia123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        verify(accountRepository).saveNewAccount(anyString(), anyString(), anyString(), anyString());

        // 4. Proses Login dengan akun yang ter-hash BCrypt -> set session & redirect ke "/"
        String bcryptHash = passwordEncoder.encode("rahasia123");
        Account dummyAcc = new Account(1L, "cavell_g", "USER", "cavell@unpar.ac.id", "Cavell Gunawan", bcryptHash);
        when(accountRepository.findByUsername("cavell_g")).thenReturn(Optional.of(dummyAcc));

        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/login")
                .param("username", "cavell_g")
                .param("password", "rahasia123")
                .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // 5. Setelah login, membuka "/?page=2" -> tampil homepage.html dengan Paginasi aktif
        List<GambarDTO> delapanGambar = new ArrayList<>();
        for (long i = 1; i <= 8; i++) {
            delapanGambar.add(new GambarDTO(i, "cavell_g", "Deskripsi foto ke-" + i, List.of("Alam"), List.of()));
        }
        when(galeriRepository.getFilteredGambar(any(), any(), anyString())).thenReturn(delapanGambar);
        when(galeriRepository.findAllTagNames()).thenReturn(List.of("Alam", "Pantai"));
        when(galeriRepository.getPaginatedGambar(any(), anyInt(), anyInt()))
                .thenReturn(delapanGambar.subList(6, 8));

        mockMvc.perform(get("/").param("page", "2").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("homepage"))
                .andExpect(model().attribute("currentPage", 2))
                .andExpect(model().attribute("totalPages", 2));
    }
}
