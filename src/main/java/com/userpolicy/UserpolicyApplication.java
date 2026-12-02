package com.userpolicy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@EnableJms
@SpringBootApplication
public class UserpolicyApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserpolicyApplication.class, args);
	}

}
