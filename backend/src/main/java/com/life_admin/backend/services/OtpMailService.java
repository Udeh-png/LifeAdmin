package com.life_admin.backend.services;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.core.exception.ResendException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OtpMailService {
	
	@Autowired
	private Resend resend;
	
	@Value("${resend.from.email}")
	private String fromEmail;
	
	public void sendEmail(String toEmail, String otpCode) throws ResendException {
		CreateEmailOptions params = CreateEmailOptions.builder()
				.from("Savis <" + fromEmail + ">")
				.to(toEmail)
				.subject("Verification Code")
				.html(buildOtpHtml(otpCode))
				.build();
		
		
			resend.emails().send(params);
	}
	
	private String buildOtpHtml(String otpCode) {
		return """
                <div style="font-family: sans-serif; padding: 20px;">
                    <h2>Your Verification Code</h2>
                    <p>Use the code below to complete your action:</p>
                    <h1 style="letter-spacing: 4px;">%s</h1>
                    <p>This code expires in 5 minutes. If you didn't request this, ignore this email.</p>
                </div>
                """.formatted(otpCode);
	}
}