package com.life_admin.backend.services;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

@Service
public class MultizoneDatasetService {
	@Getter
	private Map<String, String> timezoneMap;
	private final ObjectMapper objectMapper;
	
	public MultizoneDatasetService(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}
	
	@PostConstruct
	public void init() throws IOException {
		ClassPathResource resource = new ClassPathResource("static/MultizoneCountryDataset.json");
		try (InputStream inputStream = resource.getInputStream()) {
			Map<String, String> loaded = objectMapper.readValue(
					inputStream,
					new TypeReference<>() {}
			);
			this.timezoneMap = Collections.unmodifiableMap(loaded);
		}
	}
}
