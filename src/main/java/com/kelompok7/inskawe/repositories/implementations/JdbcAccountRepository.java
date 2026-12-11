package com.kelompok7.inskawe.repositories.implementations;

import com.kelompok7.inskawe.models.Account;
import com.kelompok7.inskawe.repositories.AccountRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAccountRepository implements AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        String sql = "SELECT id, username, role, email, full_name, password FROM account WHERE LOWER(username) = LOWER(?)";
        List<Account> results = jdbcTemplate.query(sql, this::rowToAccountMapper, username.trim());
        if (results.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM account WHERE LOWER(username) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username.trim());
        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM account WHERE LOWER(email) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email.trim());
        return count != null && count > 0;
    }

    @Override
    public void saveNewAccount(String username, String email, String fullName, String hashedPassword) {
        String sql = "INSERT INTO account (username, role, email, full_name, password) VALUES (?, 'USER', ?, ?, ?)";
        jdbcTemplate.update(sql, username.trim(), email.trim(), fullName.trim(), hashedPassword);
    }

    private Account rowToAccountMapper(ResultSet rs, int rowNum) throws SQLException {
        Account account = new Account();
        account.setId(rs.getLong("id"));
        account.setUsername(rs.getString("username"));
        account.setRole(rs.getString("role"));
        account.setEmail(rs.getString("email"));
        account.setFullName(rs.getString("full_name"));
        account.setPassword(rs.getString("password"));
        return account;
    }
}
