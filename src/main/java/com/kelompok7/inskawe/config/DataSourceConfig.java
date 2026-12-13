package com.kelompok7.inskawe.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * @author @esevel18
 * DataSourceConfig
 */
@Configuration 
public class DataSourceConfig {
    
    @Value ("${spring.datasource.url}")
    private String url;

    @Value ("${spring.datasource.username}")
    private String username;

    @Value ("${spring.datasource.password}")
    private String password;

    @Bean 
    public DataSource dataSource(){
        DriverManagerDataSource dataSource = new DriverManagerDataSource(url, username, password);
        return dataSource;
    }
}
