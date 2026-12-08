package com.life_admin.backend.services;

import com.life_admin.backend.DTOs.response.BookingResponse;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
public class BookingEmailService {
	@Autowired
	private Resend resend;
	
	@Value("${resend.from.email}")
	private String fromEmail;
	
	@Async
	public void sendEmail(String toEmail, Instant schedule, String businessName, String header, String username, String serviceName, LocalDateTime startTime) throws ResendException {
		CreateEmailOptions params = CreateEmailOptions.builder()
				.from("Savis <" + fromEmail + ">")
				.to("udehchisom001@gmail.com")
				.subject(header)
				.scheduledAt(schedule != null ? schedule.toString() : null)
				.html(buildHtml(
						businessName,
						header,
						username,
						serviceName,
						startTime,
						"Around",
						"No Url gng"
				))
				.build();
		
		resend.emails().send(params);
	}
	
	private String buildHtml(
			String businessName,
			String header,
			String clientName,
			String serviceName,
			LocalDateTime dateTime,
			String location,
			String manageUrl
	) {
		return """
				<div style="font-family: sans-serif; max-width: 480px; margin: 0 auto; padding: 24px; color: #111;">
				    <p style="font-size: 13px; color: #666; margin: 0 0 8px 0;">%s</p>
				    <h2 style="margin: 0 0 16px 0;">%s</h2>
				    <p style="line-height: 1.5; margin: 0 0 20px 0;">
				        Hi %s, just a reminder about your upcoming appointment:
				    </p>
				    <div style="background: #f5f5f5; padding: 16px; border-radius: 8px; margin-bottom: 24px; line-height: 1.6;">
				        <div><strong>Service:</strong> %s</div>
				        <div><strong>Date & Time:</strong> %s</div>
				        <div><strong>Location:</strong> %s</div>
				    </div>
				    <a href="null" style="display: inline-block; background: #111; color: #fff; text-decoration: none; padding: 12px 20px; border-radius: 6px; font-weight: 600;">
				        Message on WhatsApp
				    </a>
				    <p style="font-size: 12px; color: #888; margin-top: 24px;">
				        Need to cancel or reschedule? <a href="%s" style="color: #555;">Manage booking</a>
				    </p>
				</div>
				""".formatted(
				businessName,
				header,
				clientName,
				serviceName,
				dateTime,
				location,
				manageUrl
		);
		
	}
}
