package com.life_admin.backend.services;

import com.life_admin.backend.enums.ReminderStatus;
import com.life_admin.backend.exceptions.BookingNotFoundException;
import com.life_admin.backend.exceptions.BusinessNotFoundException;
import com.life_admin.backend.models.Booking;
import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.models.Reminder;
import com.life_admin.backend.repositories.BookingRepo;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.utils.BookingConfirmedEvent;
import com.life_admin.backend.utils.BookingNotification;
import com.resend.core.exception.ResendException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {
	private final BookingRepo bookingRepo;
	private final BusinessAccountRepo businessRepo;
	private final BookingConfirmedEmailService confirmationEmailService;
	private final AptReminderEmailService aptReminder;
	private final MongoTemplate mongoTemplate;
	
	public NotificationService(BookingRepo bookingRepo, BusinessAccountRepo businessRepo, BookingConfirmedEmailService confirmationEmailService, AptReminderEmailService aptReminder, MongoTemplate mongoTemplate) {
		this.bookingRepo = bookingRepo;
		this.businessRepo = businessRepo;
		this.confirmationEmailService = confirmationEmailService;
		this.aptReminder = aptReminder;
		this.mongoTemplate = mongoTemplate;
	}
	
	@Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
	public void reminderScheduleJob () {
		updateStaleReminders();
		
		String runId = UUID.randomUUID().toString();
		Query famQuery = Query.query(new Criteria().andOperator(
				Criteria.where("status").is(ReminderStatus.PENDING),
				Criteria.where("remindAt").lte(Instant.now())
		));
		Update famUpdate = new Update().set("status", ReminderStatus.PROCESSING).set("processedAt", Instant.now()).set("runId", runId);
		mongoTemplate.updateMulti(famQuery, famUpdate, Reminder.class);
		
		Query findQuery = Query.query(
				Criteria.where("status")
						.is(ReminderStatus.PROCESSING)
						.and("runId").is(runId)
		);
		
		List<Reminder> reminders = mongoTemplate.find(findQuery, Reminder.class);
		
		for (Reminder r : reminders) {
			try {
				sendBookingReminder(r.getBookingId());
				setStatus(r.getId(), ReminderStatus.SENT);
			} catch (Exception e) {
				setStatus(r.getId(), ReminderStatus.PENDING);
			}
			
			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
	}
	
	private void setStatus (String id, ReminderStatus status) {
		Query query = Query.query(Criteria.where("_id").is(id));
		Update update = new Update().set("status", status);
		mongoTemplate.updateFirst(query, update, Reminder.class);
	}
	
	private void updateStaleReminders () {
		Query query = Query.query(new Criteria().andOperator(
				Criteria.where("processedAt").lt(Instant.now().minus(10, ChronoUnit.MINUTES)),
				Criteria.where("status").is(ReminderStatus.PROCESSING)
		));
		
		Update update = new Update().set("status",ReminderStatus.PENDING);
		
		mongoTemplate.updateFirst(query, update, Reminder.class);
	}
	
	public void sendBookingReminder (String bookingId) throws ResendException {
		Booking booking = bookingRepo.findById(bookingId).orElseThrow(BookingNotFoundException::new);
		
		BusinessAccount business = businessRepo.findById(booking.getBusinessId()).orElseThrow(BusinessNotFoundException::new);
		
		aptReminder.sendEmail(new BookingNotification(
				booking.getUserInfo().getEmail(),
				booking.getBusinessName(),
				booking.getUserInfo().getUserName(),
				booking.getServiceName(),
				booking.getAppointmentStartTime(),
				business.zone(),
				business.getLocation()
		));
	}
	
	@Async
	@TransactionalEventListener
	public void sendBookingConfirmation(BookingConfirmedEvent e) throws ResendException {
		Booking booking = bookingRepo.findById(e.bookingId()).orElseThrow(BookingNotFoundException::new);
		
		BusinessAccount business = businessRepo.findById(booking.getBusinessId()).orElseThrow(BusinessNotFoundException::new);
		
		confirmationEmailService.sendEmail(
				new BookingNotification(
						booking.getUserInfo().getEmail(),
						booking.getBusinessName(),
						booking.getUserInfo().getUserName(),
						booking.getServiceName(),
						booking.getAppointmentStartTime(),
						business.getLocation().getZoneId(),
						business.getLocation()
				)
		);
	}
}
