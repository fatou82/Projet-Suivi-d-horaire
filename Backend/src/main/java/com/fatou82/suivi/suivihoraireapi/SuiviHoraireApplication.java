package com.fatou82.suivi.suivihoraireapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SuiviHoraireApplication {

	public static void main(String[] args) {
		SpringApplication.run(SuiviHoraireApplication.class, args);
	}

}
