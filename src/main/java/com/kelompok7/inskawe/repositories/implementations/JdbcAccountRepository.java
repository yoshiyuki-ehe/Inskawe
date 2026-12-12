package com.kelompok7.inskawe.repositories.implementations;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.AccountRepository;

@Repository 
public class JdbcAccountRepository implements AccountRepository{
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
    public List<UserData> findAllUsers(){
        String sql =  "select id, username, full_name, role, email from account"; 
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
}
