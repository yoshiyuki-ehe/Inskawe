package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    }
}
