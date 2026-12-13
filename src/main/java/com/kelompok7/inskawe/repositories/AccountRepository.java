package com.kelompok7.inskawe.repositories;

import com.kelompok7.inskawe.models.Account;
import com.kelompok7.inskawe.models.UserData;

import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    void saveNewAccount(String username, String email, String fullName, String hashedPassword);
    Optional<UserData> findByUserId(long id);
}
