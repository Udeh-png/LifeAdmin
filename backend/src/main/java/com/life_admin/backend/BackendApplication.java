package com.life_admin.backend;

import com.ibm.icu.util.TimeZone;
import com.life_admin.backend.utils.CountryCodeResolver;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Arrays;

@SpringBootApplication
@EnableAsync
public class BackendApplication implements CommandLineRunner {
	
	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}
	
	@Override
	public void run(String... args) throws Exception {
		String countryCode = CountryCodeResolver.toIsoCode("ghana");
		String[] ids = TimeZone.getAvailableIDs(countryCode);
		System.out.println(Arrays.toString(ids));
	}
}
