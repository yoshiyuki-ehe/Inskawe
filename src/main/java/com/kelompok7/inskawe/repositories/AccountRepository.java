package com.kelompok7.inskawe.repositories;

<<<<<<< HEAD
import com.kelompok7.inskawe.models.Account;
import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    void saveNewAccount(String username, String email, String fullName, String hashedPassword);
=======
import java.util.List;
import java.util.Optional;

import com.kelompok7.inskawe.models.UserData;

public interface AccountRepository {
    Optional<UserData> findByUserId(long id);
>>>>>>> cfe32f47d54e5da2e55bb8231a2ec0462cf10ecc
}
