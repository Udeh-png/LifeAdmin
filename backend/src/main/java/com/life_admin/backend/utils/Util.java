package com.life_admin.backend.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

public class Util {
	public static String extractClientIp(HttpServletRequest request) {
		String cfIp = request.getHeader("CF-Connecting-IP");
		if (cfIp != null && !cfIp.isBlank()) {
			return cfIp.trim();
		}
		
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			// First entry is the original client IP when trusted proxies append to the chain
			return forwardedFor.split(",")[0].trim();
		}
		
		return request.getRemoteAddr();
	}
}
