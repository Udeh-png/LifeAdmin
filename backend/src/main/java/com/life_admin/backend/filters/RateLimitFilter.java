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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {
	private final ProxyManager<String> proxyManager;
	private final HandlerExceptionResolver handlerResolver;
	
	public RateLimitFilter(ProxyManager<String> proxyManager, @Qualifier("handlerExceptionResolver")HandlerExceptionResolver handlerResolver) {
		this.proxyManager = proxyManager;
		this.handlerResolver = handlerResolver;
	}
	
	private final BiFunction<Long, Long, BucketConfiguration> configFunction = (Long capacity, Long duration) -> {
		Bandwidth limit = Bandwidth.builder()
				.capacity(capacity)
				.refillIntervally(capacity, Duration.ofMinutes(duration))
				.build();
		
		return BucketConfiguration.builder()
				.addLimit(limit)
				.build();
	};
	
	private Bucket resolveLengthyBucket(String key) {
		return proxyManager.builder().build(key, () -> configFunction.apply(20L, 10L));
	}
	
	private Bucket resolveShortBucket(String key) {
		return proxyManager.builder().build(key, () -> configFunction.apply(3L, 1L));
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			if (request.getRequestURI().contains("/auth/otp/verify")) {
				String ip = Util.extractClientIp(request);
				ConsumptionProbe shortProbe = resolveShortBucket("short:bucket:" + ip).tryConsumeAndReturnRemaining(1);
				ConsumptionProbe lengthyProbe = resolveLengthyBucket("lengthy:bucket:" + ip).tryConsumeAndReturnRemaining(1);
				
				if (!shortProbe.isConsumed())
					throw new TooManyVerificationAttemptsException((shortProbe.getNanosToWaitForReset() / 1_000_000_000), TimeUnit.SECONDS);
				if (!lengthyProbe.isConsumed()) {
					throw new TooManyVerificationAttemptsException((lengthyProbe.getNanosToWaitForReset() / 1_000_000_000), TimeUnit.MINUTES);
				}
			}
			filterChain.doFilter(request, response);
		} catch (Exception ex) {
			ModelAndView mav = handlerResolver.resolveException(request, response, null, ex);
			if (mav == null) {
				log.error("String does not know how to handle this exception: {}", ex.getMessage(), ex);
				throw ex;
			}
		}
	}
}
