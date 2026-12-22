package com.life_admin.backend.data;

import static java.time.DayOfWeek.*;

import com.life_admin.backend.models.BusinessAccount;
import com.life_admin.backend.models.BusinessAccount.DayHours;
import com.life_admin.backend.models.BusinessAccount.Service;
import com.life_admin.backend.models.UserAccount;
import com.life_admin.backend.repositories.BusinessAccountRepo;
import com.life_admin.backend.repositories.UserRepository;
import jakarta.annotation.PostConstruct;
import java.time.*;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class DataSeeder {
	
	private final BusinessAccountRepo businessRepo;
	private final UserRepository userRepo;
	private final PasswordEncoder passwordEncoder;
	
	private static final ZoneId LAGOS = ZoneId.of("Africa/Lagos");
	private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
	
	private static final DayOfWeek[] MON_FRI = {MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY};
	private static final DayOfWeek[] MON_SAT = {MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY};
	private static final DayOfWeek[] TUE_SAT = {TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY};
	private static final DayOfWeek[] EVERY_DAY = DayOfWeek.values();
	
	private String encodedPassword;
	
	DataSeeder(BusinessAccountRepo businessRepo, UserRepository userRepo, PasswordEncoder passwordEncoder) {
		this.businessRepo = businessRepo;
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
	}
	
	@PostConstruct
	public void seed() {
		if (businessRepo.count() > 0 || userRepo.count() > 0) return;
		encodedPassword = passwordEncoder.encode("password123");
		
		// Gyms
		businessRepo.save(business("fithub@savis.test", "FitHub Lagos", "gym",
				"Personal training, spin and yoga in the heart of Ikeja.",
				location("Lagos", "Ikeja", "Allen Avenue", "12 Allen Avenue, Ikeja", "100271"),
				plus(hours("06:00", "21:00", MON_FRI), "08:00", "16:00", SATURDAY),
				services(
						service("svc-fithub-pt", "Personal Training", 60),
						service("svc-fithub-spin", "Spin Class", 45),
						service("svc-fithub-yoga", "Yoga", 60))));
		
		businessRepo.save(business("sosogym@savis.test", "Soso Gym", "gym",
				"Swimming lessons and boxing coaching with a full-size pool.",
				location("Oyo", "Ibadan", "Bodija", "6 Awolowo Avenue, Bodija", "200221"),
				hours("07:00", "20:00", MON_SAT),
				services(
						service("svc-soso-swim", "Swimming Lessons", 45),
						service("svc-soso-box", "Boxing", 60))));
		
		businessRepo.save(business("strengthlab@savis.test", "Lekki Strength Lab", "gym",
				"Open every day for strength training and pilates.",
				location("Lagos", "Lekki", "Lekki Phase 1", "5 Admiralty Way, Lekki Phase 1", "106104"),
				hours("06:00", "22:00", EVERY_DAY),
				services(
						service("svc-strength-session", "Strength Session", 60),
						service("svc-strength-pilates", "Pilates", 45))));
		
		businessRepo.save(business("islandflow@savis.test", "Island Flow Studio", "gym",
				"Boutique studio for yoga flow and spin classes.",
				location("Lagos", "Lagos Island", "Victoria Island", "8 Adeola Odeku Street, Victoria Island", "101241"),
				plus(hours("07:00", "20:30", MON_FRI), "09:00", "14:00", SATURDAY),
				services(
						service("svc-flow-yoga", "Yoga Flow", 60),
						service("svc-flow-spin", "Spin", 45))));
		
		// Restaurants
		businessRepo.save(business("mamaput@savis.test", "Mama Put Kitchen", "restaurant",
				"Home-style Nigerian cooking with private dining available.",
				location("FCT", "Abuja", "Wuse 2", "14 Aminu Kano Crescent, Wuse 2", "900288"),
				hours("12:00", "23:00", EVERY_DAY),
				services(
						service("svc-mama-2", "Table for 2", 90),
						service("svc-mama-4", "Table for 4", 90),
						service("svc-mama-private", "Private Dining", 120))));
		
		businessRepo.save(business("yabagrill@savis.test", "Yaba Grill House", "restaurant",
				"Grilled meats and seafood, popular with the Yaba crowd.",
				location("Lagos", "Yaba", "Herbert Macaulay Way", "27 Herbert Macaulay Way, Yaba", "101212"),
				hours("12:00", "22:00", MON_SAT),
				services(
						service("svc-yaba-2", "Table for 2", 60),
						service("svc-yaba-6", "Table for 6", 90))));
		
		// Salons
		businessRepo.save(business("glowlekki@savis.test", "Glow Lekki Salon", "salon",
				"Cuts, braids and grooming by appointment.",
				location("Lagos", "Lekki", "Lekki Phase 1", "19 Fola Osibo Street, Lekki Phase 1", "106104"),
				hours("09:00", "19:00", TUE_SAT),
				services(
						service("svc-glow-cut", "Haircut", 45),
						service("svc-glow-braids", "Braids", 180),
						service("svc-glow-beard", "Beard Trim", 20))));
		
		businessRepo.save(business("ikejacrown@savis.test", "Ikeja Crown Barbers", "salon",
				"Sharp cuts, clean shaves and hair colour.",
				location("Lagos", "Ikeja", "Opebi", "33 Opebi Road, Ikeja", "100271"),
				hours("08:00", "20:00", MON_SAT),
				services(
						service("svc-crown-cut", "Haircut", 30),
						service("svc-crown-shave", "Shave", 20),
						service("svc-crown-colour", "Hair Colour", 90))));
		
		// Clinics
		businessRepo.save(business("lagosmedical@savis.test", "Lagos Medical Clinic", "clinic",
				"General consultations, vaccinations and lab tests.",
				location("Lagos", "Ikoyi", "Awolowo Road", "21 Awolowo Road, Ikoyi", "101233"),
				plus(hours("09:00", "19:00", MON_FRI), "10:00", "14:00", SATURDAY),
				services(
						service("svc-clinic1-consult", "Consultation", 30),
						service("svc-clinic1-vacc", "Vaccination", 15),
						service("svc-clinic1-lab", "Lab Test", 30))));
		
		businessRepo.save(business("mainlandhealth@savis.test", "Mainland Health Center", "clinic",
				"Community clinic offering consultations, lab tests and antenatal care.",
				location("Lagos", "Surulere", "Adeniran Ogunsanya", "10 Adeniran Ogunsanya Street, Surulere", "101283"),
				hours("08:00", "17:00", MON_FRI),
				services(
						service("svc-clinic2-consult", "Consultation", 30),
						service("svc-clinic2-lab", "Lab Test", 45),
						service("svc-clinic2-antenatal", "Antenatal Visit", 45))));
		
		// Users (amaka is in New York)
		userRepo.save(user("amaka", "amaka@savis.test", "+12125550100", NEW_YORK));
		userRepo.save(user("tunde", "tunde@savis.test", "+2348012345678", LAGOS));
	}
	
	private BusinessAccount business(String email, String name, String category, String description,
	                                 BusinessAccount.Location location,
	                                 Map<DayOfWeek, DayHours> hours, List<Service> services) {
		BusinessAccount b = new BusinessAccount();
		b.setEmail(email);
		b.setPassword(encodedPassword);
		b.setName(name);
		b.setCategory(category);
		b.setDescription(description);
		b.setLocation(location);
		b.setUrlSlug(slugify(name));
		b.setWorkHours(hours);
		b.setServices(services);
		b.setSocials(new ArrayList<>());
		b.setEmailIsVerified(true);
		b.setPublished(true);
		b.setBookingSequence(0L);
		return b;
	}
	
	// Location(country, state, city, area, address, postalCode, zoneId)
	private static BusinessAccount.Location location(String state, String city, String area,
	                                                 String address, String postalCode) {
		return new BusinessAccount.Location("Nigeria", state, city, area, address, postalCode, LAGOS);
	}
	
	// "Lekki Strength Lab" -> "lekki-strength-lab"
	private static String slugify(String name) {
		return name.toLowerCase()
				.replaceAll("[^a-z0-9]+", "-")
				.replaceAll("(^-|-$)", "");
	}
	
	private UserAccount user(String username, String email, String phone, ZoneId zone) {
		UserAccount u = new UserAccount();
		u.setUsername(username);
		u.setEmail(email);
		u.setPassword(encodedPassword);
		u.setPhoneNumber(phone);
		u.setZoneId(zone);
		return u;
	}
	
	// A missing day means closed
	private static Map<DayOfWeek, DayHours> hours(String open, String close, DayOfWeek... days) {
		Map<DayOfWeek, DayHours> map = new HashMap<>();
		for (DayOfWeek d : days)
			map.put(d, new DayHours(open, close, d));
		return map;
	}
	
	private static Map<DayOfWeek, DayHours> plus(Map<DayOfWeek, DayHours> base, String open, String close,
	                                             DayOfWeek... days) {
		base.putAll(hours(open, close, days));
		return base;
	}
	
	private static Service service(String id, String name, int minutes) {
		Service s = new Service();
		s.setId(id);
		s.setName(name);
		s.setSessionDuration(Duration.ofMinutes(minutes));
		return s;
	}
	
	// Mutable on purpose, so addService can still add to it
	private static List<Service> services(Service... list) {
		return new ArrayList<>(Arrays.asList(list));
	}
}