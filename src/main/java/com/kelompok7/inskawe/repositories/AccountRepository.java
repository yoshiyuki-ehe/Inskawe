package com.kelompok7.inskawe.repositories;

import java.util.List;
import java.util.Optional;

import com.kelompok7.inskawe.models.UserData;

public interface AccountRepository {
    Optional<UserData> findByUserId(long id);
}
