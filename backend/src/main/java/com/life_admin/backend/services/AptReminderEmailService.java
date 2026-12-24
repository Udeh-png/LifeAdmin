package com.life_admin.backend.services;

import com.life_admin.backend.utils.BookingNotification;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class AptReminderEmailService {
	@Autowired
	private Resend resend;
	
	@Value("${resend.from.email}")
	private String fromEmail;
	
	public void sendEmail(BookingNotification notification) throws ResendException {
		CreateEmailOptions params = CreateEmailOptions.builder()
				.from("Savis <" + fromEmail + ">")
				.to("udehchisom001@gmail.com")
				.subject("Booking Confirmation")
				.html(buildHtml(notification))
				.build();
		
		resend.emails().send(params);
		
	}
	
	private String buildHtml(BookingNotification notification) {
		final DateTimeFormatter FMT =
				DateTimeFormatter.ofPattern("EEE, dd MMM yyyy 'at' h:mm a", Locale.ENGLISH);
		
		String startTime = FMT.withZone(notification.businessZone()).format(notification.startTime());
		
		String location = notification.location().getAddress();
		return """
        <div style="font-family: sans-serif; max-width: 480px; margin: 0 auto; padding: 24px; color: #111;">
            <p style="font-size: 13px; color: #666; margin: 0 0 8px 0;">%s</p>
            <h2 style="margin: 0 0 16px 0;">Your appointment is coming up!</h2>
            <p style="line-height: 1.5; margin: 0 0 20px 0;">
                Hi %s, this is a friendly reminder about your upcoming appointment. We look forward to seeing you!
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
                Plans changed? <a href="%s" style="color: #555;">Manage booking</a>
            </p>
        </div>
        """.formatted(
				notification.businessName(),
				notification.username(),
				notification.serviceName(),
				startTime,
				location,
				"manage Url"
		);
	}
}
