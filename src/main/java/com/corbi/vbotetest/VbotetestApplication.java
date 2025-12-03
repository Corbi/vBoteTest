package com.corbi.vbotetest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class VbotetestApplication {

	public static void main(String[] args) {
		SpringApplication.run(VbotetestApplication.class, args);
	}

}
