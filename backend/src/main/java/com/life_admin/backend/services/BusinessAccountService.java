package com.life_admin.backend.services;

import com.life_admin.backend.DTOs.request.*;
import com.life_admin.backend.exceptions.*;
import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.security.MyUserDetails;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.UUID;

@Service
public class BusinessAccountService {
	
	@Autowired
	BusinessAccountRepo businessRepo;
	@Autowired
	MongoTemplate mongoTemplate;
	
	public void addService(AddServicesRequest serviceReq, MyUserDetails userDetails) {
		BusinessAccount business = businessRepo.findById(userDetails.getId()).orElseThrow(BusinessNotFoundException::new);
		
		boolean existsByName = mongoTemplate.exists(
				Query.query(
						Criteria.where("id")
								.is(business.getId())
								.and("services")
								.elemMatch(Criteria.where("name").is(serviceReq.getServiceName()))
				), BusinessAccount.class
		);
		
		if (existsByName)
			throw new ServiceNameAlreadyExistsException("Can't have services with the same name");
		
		BusinessAccount.Service service = new BusinessAccount.Service();
		service.setId(UUID.randomUUID().toString());
		if (serviceReq.getServiceDuration() == null)
			throw new InvalidServiceException("");
		
		if (serviceReq.getServiceName() == null)
			throw new InvalidServiceException("");
		
		service.setName(serviceReq.getServiceName());
		
		if (serviceReq.getServiceDuration() <= 0)
			throw new InvalidServiceException("Duration must be a positive whole integer greater than zero");
		
		service.setDurationMins(serviceReq.getServiceDuration());
		
		if (!serviceReq.getWorkHours().isEmpty())
			service.setWorkHours(serviceReq.getWorkHours());
		
		Update update = new Update();
		update.set("isPublished", true);
		update.addToSet("services", service);
		
		mongoTemplate.updateFirst(
				Query.query(Criteria.where("_id").is(business.getId())),
				update,
				BusinessAccount.class
		);
	}
	
	public void profileSetting(ProfileSettingRequest req, MyUserDetails userDetails) {
		Update update = new Update();
		
		if (req.getName() != null)
			update.set("name", req.getName().trim());
		
		if (req.getCategory() != null)
			update.set("category", req.getCategory().trim());
		
		if (req.getLocation() != null)
			update.set("location", req.getLocation());
		
		if (req.getUrlSlug() != null)
			update.set("urlSlug", req.getUrlSlug().toLowerCase());
		
		if (req.getDescription() != null)
			update.set("description", req.getDescription());
		
		if (req.getEmail() != null) {
			update.set("email", req.getEmail().trim());
			update.set("emailIsVerified", false);
		}
		
		try {
			mongoTemplate.updateFirst(
					Query.query(Criteria.where("_id").is(userDetails.getId())),
					update,
					BusinessAccount.class
			);
		} catch (DuplicateKeyException dke) {
			if (dke.getMessage().contains("email"))
				throw new EmailAlreadyExistsException();
			
			throw dke;
		}
	}
	
	public void updateService(UpdateServiceRequest req, MyUserDetails userDetails) {
		Criteria criteria = new Criteria().andOperator(
				Criteria.where("_id").is(userDetails.getId()),
				Criteria.where("services").elemMatch(
						Criteria.where("id").is(req.getServiceId())
				)
		);
		
		Update update = new Update();
		
		if (req.getName() != null)
			update.set("service.$.name", req.getName().trim());
		
		if (req.getSessionDuration() != null && req.getSessionDuration() > 0)
			update.set("service.$.sessionDuration", req.getSessionDuration());
		
		mongoTemplate.updateFirst(
				Query.query(criteria),
				update,
				BusinessAccount.class
		);
	}
	
	public void updateWorkHours(MyUserDetails userDetails, UpdateWorkHoursRequest request) {
		businessRepo.findById(userDetails.getId()).orElseThrow(BusinessNotFoundException::new);
		
		Map<DayOfWeek, BusinessAccount.DayHours> workHours = request.getWorkHours();
		
		if (workHours.isEmpty())
			throw new InvalidWorkHoursException("Workhours must have at least one day");
		
		boolean isServiceUpdate = request.getServiceId() != null;
		
		Query query = Query.query(Criteria.where("_id").is(userDetails.getId()));
		Update update = new Update();
		
		if (isServiceUpdate) {
			query.addCriteria(
					Criteria.where("service").elemMatch(Criteria.where("id").is(request.getServiceId()))
			);
		}
		
		for (Map.Entry<DayOfWeek, BusinessAccount.DayHours> e : workHours.entrySet()) {
			BusinessAccount.DayHours d = e.getValue();
			
			if (!d.openTime().isBefore(d.closeTime()))
				throw new InvalidWorkHoursException(e.getKey() + ": open must be before close");
			
			if (isServiceUpdate)
				update.set("service.$.workHours."+e.getKey(), e.getValue());
			
			update.set("workHours."+e.getKey(), e.getValue());
		}

		mongoTemplate.updateFirst(query, update, BusinessAccount.class);
	}
	
	public void addExtraQuestion (AddExtraInfoRequest request, MyUserDetails userDetails) {
		BusinessAccount business = businessRepo.findById(userDetails.getId()).orElseThrow(BusinessNotFoundException::new);
		
		Query query = Query.query(
				Criteria.where("_id").is(business.getId())
						.and("services.id").is(request.getServiceId())
										.and("extraInfo.id").ne(request.getId())
						);
		
		BusinessAccount.ExtraInfo extraInfo = new BusinessAccount.ExtraInfo(
				request.getId(),
				request.getType(),
				request.getLabel(),
				request.getRequired()
		);
		
		Update update = new Update().addToSet("services.$.extraInfo").value(extraInfo);
		
		UpdateResult result = mongoTemplate.upsert(query, update, BusinessAccount.class);
		
		if (result.getMatchedCount() == 0)
			throw new InvalidServiceException("Duplicate \"Extra Info\" id: " + request.getId());
	}
}