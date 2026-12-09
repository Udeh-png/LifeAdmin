package com.life_admin.backend.utils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CountryCodeResolver {
	private static final Map<String, String> COUNTRY_TO_ISO = new HashMap<>();
	
	static {
		for (String iso : Locale.getISOCountries()) {
			Locale locale = Locale.of("", iso);
			// Maps English name -> ISO code (e.g., "nigeria" -> "NG")
			COUNTRY_TO_ISO.put(locale.getDisplayCountry(Locale.ENGLISH).toLowerCase(), iso);
		}
	}
	
	public static String toIsoCode(String countryName) {
		if (countryName == null) return null;
		
		return COUNTRY_TO_ISO.get(countryName.trim().toLowerCase());
	}
}

