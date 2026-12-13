package com.kelompok7.inskawe.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserData {
    private int id;
    private String username;
    private String full_name;
    private String role;
    private String email;
    private String password;
}