package com.life_admin.backend.models;

import com.life_admin.backend.enums.ReminderStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("booking_reminders")
@Data
@NoArgsConstructor
@RequiredArgsConstructor
public class Reminder {
	@Id
	private String id;

	@NonNull
	private String bookingId;
	@NonNull
	private Instant remindAt;
	@NonNull
	private ReminderStatus status;
	private Instant processedAt;
	
	private String runId;
}
