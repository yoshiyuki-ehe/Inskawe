package com.kelompok7.inskawe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;

@SpringBootApplication (exclude = { SecurityAutoConfiguration.class })
public class InskaweApplication {

	public static void main(String[] args) {
		SpringApplication.run(InskaweApplication.class, args);
	}

}
