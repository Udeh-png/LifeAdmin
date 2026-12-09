package com.life_admin.backend.services;

import com.life_admin.backend.DTOs.response.BusinessResponse;

import com.life_admin.backend.exceptions.BusinessNotFoundException;
import com.life_admin.backend.exceptions.ServiceNotFoundException;
import com.life_admin.backend.models.Booking;
import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.utils.Interval;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;

@Service
public class BusinessService {
	private final BusinessAccountRepo businessRepo;
	private final MongoTemplate mongoTemplate;
	
	public BusinessService(BusinessAccountRepo businessRepo, MongoTemplate mongoTemplate) {
		this.businessRepo = businessRepo;
		this.mongoTemplate = mongoTemplate;
	}
	
	public List<BusinessResponse> search(String name, String category, String country, String state, String area, List<String> services, String operator) {
		List<Criteria> criteriaList = new ArrayList<>();
		if (name != null)
			criteriaList.add(Criteria.where("name").regex(name, "i"));
		
		if (category != null)
			criteriaList.add(Criteria.where("category").is(category));
		
		if (country != null)
			criteriaList.add(Criteria.where("location.country").regex(country, "i"));
		
		if (state != null)
			criteriaList.add(Criteria.where("location.state").regex(state, "i"));
		
		if (area != null)
			criteriaList.add(Criteria.where("location.area").regex(area, "i"));
		
		if (services != null && !services.isEmpty()) {
			if ("AND".equalsIgnoreCase(operator))
				services.forEach((s) -> criteriaList.add(Criteria.where("services.name").regex(s, "i")));
			else if ("OR".equalsIgnoreCase(operator)) {
				List<Criteria> serviceList = new ArrayList<>();
				services.forEach((s) -> serviceList.add(Criteria.where("service.name").regex(s, "i")));
				
				criteriaList.add(new Criteria().orOperator(serviceList));
			}
		}
		
		if (criteriaList.isEmpty())
			return businessRepo.findAll().stream().map(BusinessResponse::new).toList();
		
		Criteria criteria = new Criteria().andOperator(criteriaList);
		return mongoTemplate.find(
						Query.query(criteria),
						BusinessAccount.class,
						"businesses"
				)
				.stream()
				.map(BusinessResponse::new)
				.toList();
		
	}
	
	public BusinessResponse findWithId(String id) {
		BusinessAccount account = businessRepo.findById(id).orElseThrow(BusinessNotFoundException::new);
		return new BusinessResponse(account);
	}
	
	public List<Interval> getAvailableSlots(String businessId, String serviceId, LocalDate date) {
		BusinessAccount business = businessRepo.findById(businessId).orElseThrow(BusinessNotFoundException::new);
		
		BusinessAccount.Service service = business.getServices()
				.stream()
				.filter(s -> s.getId().equals(serviceId)).findFirst().orElseThrow(ServiceNotFoundException::new);
		
		Map<DayOfWeek, BusinessAccount.DayHours> workhours = service.getWorkTime() != null ? service.getWorkTime() : business.getWorkingTime();
		
		LocalTime openTime = workhours.get(date.getDayOfWeek()).openTime();
		LocalTime closeTime = workhours.get(date.getDayOfWeek()).closeTime();
		
		List<Interval> intervals = new ArrayList<>();
		
		LocalTime time = openTime;
		while (!time.equals(closeTime)) {
			Instant startTimeInst = time.atDate(date).atZone(business.zone()).toInstant();
			Instant endTimeInst = time.atDate(date).atZone(business.zone()).toInstant().plus(service.getSessionDuration());
			
			Query query = Query.query(
					new Criteria().andOperator(
							Criteria.where("businessId").is(business.getId()),
							Criteria.where("appointmentStartTime").lte(endTimeInst),
							Criteria.where("appointmentEndTime").gt(startTimeInst)
					)
			);
			
			if (!mongoTemplate.exists(query, Booking.class))
				intervals.add(new Interval(time, time.plusMinutes(service.getSessionDuration().toMinutes())));
			
			time = time.plusMinutes(service.getSessionDuration().toMinutes());
		}
		
		return intervals;
	}
}


// service.getAvailableStartTimes("6b15ffff64e5dcaab17ebc2e", "svc-clinic1-consult", 2026-12-08);