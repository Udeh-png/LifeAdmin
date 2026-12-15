package com.life_admin.backend.services;

import com.life_admin.backend.exceptions.BookingNotFoundException;
import com.life_admin.backend.exceptions.BusinessNotFoundException;
import com.life_admin.backend.models.Booking;
import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.repositories.BookingRepo;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.utils.BookingConfirmedEvent;
import com.life_admin.backend.utils.BookingNotification;
import com.resend.core.exception.ResendException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class NotificationService {
	private final BookingRepo bookingRepo;
	private final BusinessAccountRepo businessRepo;
	private final BookingConfirmedEmailService emailService;
	
	public NotificationService(BookingRepo bookingRepo, BusinessAccountRepo businessRepo, BookingConfirmedEmailService emailService) {
		this.bookingRepo = bookingRepo;
		this.businessRepo = businessRepo;
		this.emailService = emailService;
	}
	
	@Async
	@TransactionalEventListener
	public void confirmBooking(BookingConfirmedEvent e) throws ResendException {
		Booking booking = bookingRepo.findById(e.bookingId()).orElseThrow(BookingNotFoundException::new);
		
		BusinessAccount business = businessRepo.findById(booking.getBusinessId()).orElseThrow(BusinessNotFoundException::new);
		
		emailService.sendEmail(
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
