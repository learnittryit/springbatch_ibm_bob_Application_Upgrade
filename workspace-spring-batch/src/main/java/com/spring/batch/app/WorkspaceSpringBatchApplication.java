package com.spring.batch.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.spring.batch.app.*")
public class WorkspaceSpringBatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(WorkspaceSpringBatchApplication.class, args);
	}

}
