package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.kelompok7.inskawe.models.UserData;

@Repository 
public class JdbcAccountRepository {
    @Autowired 
    private JdbcTemplate jdbcTemplate;

    //Mapper for UserData
    private UserData rowToUserDataMapper(ResultSet rs, int rowNum) throws SQLException{
        UserData userData = new UserData();
        userData.setId(rs.getInt("id"));
        userData.setUsername(rs.getString("username"));
        userData.setFull_name(rs.getString("full_name"));
        userData.setRole(rs.getString("role"));
        userData.setEmail(rs.getString("email"));
        return userData;
    }

    //Get Method
    public List<UserData> findAllUsers(String sort, String direction){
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

        String sql = "select id, username, full_name, role, email from account order by "
                + column + " " + order;
        return jdbcTemplate.query(sql, this::rowToUserDataMapper);
    }

    public Optional<UserData> findUserByUsername(String username){
        String sql = "select id, username, full_name, role, email from account where username = ?";
        List<UserData> users = jdbcTemplate.query(sql, this::rowToUserDataMapper, username);
        if(users.isEmpty()){
            return Optional.empty();
        } else {
            return Optional.of(users.get(0));
        }
    }

    public List<UserData> findUsersByFullName(String fullName){
        String sql = "select id, username, full_name, role, email from account where full_name ILIKE ?";
        return jdbcTemplate.query(sql, this::rowToUserDataMapper, fullName);
    }
}
