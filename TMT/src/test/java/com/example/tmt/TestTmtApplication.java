package com.example.tmt;

import org.springframework.boot.SpringApplication;

public class TestTmtApplication {

	public static void main(String[] args) {
		SpringApplication.from(TmtApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
