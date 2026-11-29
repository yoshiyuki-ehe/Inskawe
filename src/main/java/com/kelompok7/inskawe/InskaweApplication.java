package com.kelompok7.inskawe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// exclude this two, because we just need the hashing function
@SpringBootApplication (exclude = { SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class })
public class InskaweApplication {

	public static void main(String[] args) {
		SpringApplication.run(InskaweApplication.class, args);
	}

}
