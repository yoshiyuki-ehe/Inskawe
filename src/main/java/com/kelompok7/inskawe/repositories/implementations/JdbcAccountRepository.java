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
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
<<<<<<< HEAD
>>>>>>> kenjo
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAccountRepository implements AccountRepository {

    private final JdbcTemplate jdbcTemplate;
=======
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.AccountRepository;

@Repository 
public class JdbcAccountRepository implements AccountRepository{
    @Autowired 
    private JdbcTemplate jdbcTemplate;
>>>>>>> cfe32f47d54e5da2e55bb8231a2ec0462cf10ecc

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
    public List<UserData> findUsers(
            String sort,
            String direction,
            String keyword,
            String searchBy,
            int limit,
            long offset) {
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

        StringBuilder sql = new StringBuilder("select id, username, full_name, role, email from account");
        List<Object> parameters = new ArrayList<>();
        appendSearchFilter(sql, parameters, keyword, searchBy);
        sql.append(" order by ").append(column).append(" ").append(order)
                .append(", id ASC limit ? offset ?");
        parameters.add(limit);
        parameters.add(offset);
        return jdbcTemplate.query(sql.toString(), this::rowToUserDataMapper, parameters.toArray());
    }

    public long countUsers(String keyword, String searchBy) {
        StringBuilder sql = new StringBuilder("select count(*) from account");
        List<Object> parameters = new ArrayList<>();
        appendSearchFilter(sql, parameters, keyword, searchBy);
        return jdbcTemplate.queryForObject(sql.toString(), Long.class, parameters.toArray());
    }

    private void appendSearchFilter(
            StringBuilder sql,
            List<Object> parameters,
            String keyword,
            String searchBy) {
        String condition = switch (searchBy) {
            case "all" -> "(username ILIKE ? OR full_name ILIKE ? OR CAST(id AS TEXT) ILIKE ?)";
            case "username" -> "username ILIKE ?";
            case "fullName" -> "full_name ILIKE ?";
            case "id" -> "CAST(id AS TEXT) ILIKE ?";
            default -> throw new IllegalArgumentException("Unsupported account search field: " + searchBy);
        };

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
<<<<<<< HEAD
        sql.append(" order by ").append(column).append(" ").append(order);
        return jdbcTemplate.query(sql.toString(), this::rowToUserDataMapper, parameters.toArray());
>>>>>>> kenjo
=======
    }

    //Delete Method
    public boolean deleteUser(String account, String deleteBy) {
        String condition = switch (deleteBy) {
            case "username" -> "username = ?";
            case "fullName" -> "full_name = ?";
            case "id" -> "CAST(id AS TEXT) = ?";
            default -> throw new IllegalArgumentException("Unsupported account search field: " + deleteBy);
        };
        String sql = "delete from account where " + condition;
        return jdbcTemplate.update(sql, account) > 0;
    }
    /**    
     * Find user by its id
     * @see com.kelompok7.inskawe.repositories.AccountRepository#findByUserId(long)
     */
    @Override
    public Optional<UserData> findByUserId(long id) {
        String sql = "SELECT role FROM account WHERE id = ?";

        UserData user = null;

        try{
            user = jdbcTemplate.queryForObject(sql, UserData.class, id);
        } catch(DataAccessException e){
            user = null;
        }

        return Optional.ofNullable(user);
    }

    public List<UserData> findUsersByFullName(String fullName){
        String sql = "select id, username, full_name, role, email from account where full_name ILIKE ?";
        return jdbcTemplate.query(sql, this::rowToUserDataMapper, fullName);
    }

    //create user
    public boolean createUser(UserData user) {
        String sql = "insert into account (username, full_name, role, email, password) values (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, user.getUsername(), user.getFull_name(), user.getRole(), user.getEmail(), user.getPassword()) > 0;
>>>>>>> cfe32f47d54e5da2e55bb8231a2ec0462cf10ecc
    }
}
