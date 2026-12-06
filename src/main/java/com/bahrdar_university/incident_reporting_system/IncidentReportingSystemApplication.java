package com.bahrdar_university.incident_reporting_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class IncidentReportingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(IncidentReportingSystemApplication.class, args);
	}

}
