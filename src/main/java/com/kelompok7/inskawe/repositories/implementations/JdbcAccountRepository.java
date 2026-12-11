package com.kelompok7.inskawe.repositories.implementations;

import com.kelompok7.inskawe.models.Account;
import com.kelompok7.inskawe.repositories.AccountRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
<<<<<<< HEAD
import java.util.List;
import java.util.Optional;
=======
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
>>>>>>> kenjo
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAccountRepository implements AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

<<<<<<< HEAD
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
=======
    //Get Method
    public List<UserData> findUsers(String sort, String direction, String keyword, String searchBy){
        String column = switch (sort.toLowerCase()) {
            case "id" -> "id";
            case "username" -> "username";
            case "fullname" -> "full_name";
            default -> throw new IllegalArgumentException("Unsupported account sort column: " + sort);
        };
        String order = switch (direction.toLowerCase()) {
            case "asc" -> "ASC";
            case "desc" -> "DESC";
            default -> throw new IllegalArgumentException("Unsupported sort direction: " + direction);
        };

        String condition = switch (searchBy) {
            case "all" -> "(username ILIKE ? OR full_name ILIKE ? OR CAST(id AS TEXT) ILIKE ?)";
            case "username" -> "username ILIKE ?";
            case "fullName" -> "full_name ILIKE ?";
            case "id" -> "CAST(id AS TEXT) ILIKE ?";
            default -> throw new IllegalArgumentException("Unsupported account search field: " + searchBy);
        };

        StringBuilder sql = new StringBuilder("select id, username, full_name, role, email from account");
        List<Object> parameters = new ArrayList<>();
        String searchTerm = keyword.trim();
        if (!searchTerm.isEmpty()) {
            sql.append(" where ").append(condition);
            String pattern = "%" + searchTerm + "%";
            switch (searchBy) {
                case "all" -> Collections.addAll(parameters, pattern, pattern, pattern);
                case "username", "fullName", "id" -> parameters.add(pattern);
                default -> throw new IllegalArgumentException("Unsupported account search field: " + searchBy);
            }
        }
        sql.append(" order by ").append(column).append(" ").append(order);
        return jdbcTemplate.query(sql.toString(), this::rowToUserDataMapper, parameters.toArray());
>>>>>>> kenjo
    }
}
