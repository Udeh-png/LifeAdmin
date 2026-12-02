package com.life_admin.backend.filters;

import com.life_admin.backend.exceptions.TooManyVerificationAttemptsException;
import com.life_admin.backend.utils.Util;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
@Component
public class RateLimitFilter extends OncePerRequestFilter {
	private final ProxyManager<String> proxyManager;
	
	public RateLimitFilter(ProxyManager<String> proxyManager) {
		this.proxyManager = proxyManager;
	}
	
	private final Supplier<BucketConfiguration> configSupplier = () -> {
		Bandwidth limit = Bandwidth.builder()
				.capacity(20)
				.refillIntervally(20, Duration.ofMinutes(10))
				.build();
		
		return BucketConfiguration.builder()
				.addLimit(limit)
				.build();
	};
	
	private Bucket resolveBucket(String key) {
		return proxyManager.builder().build(key, configSupplier);
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		
		if (request.getRequestURI().contains("/auth/otp/verify")) {
			String ip = Util.extractClientIp(request);
			ConsumptionProbe probe = resolveBucket(ip).tryConsumeAndReturnRemaining(1);
			
			if (!probe.isConsumed()) {
				throw new TooManyVerificationAttemptsException((probe.getNanosToWaitForReset() / 1_000_000_000) / 60);
			}
		}
		filterChain.doFilter(request, response);
	}
}
