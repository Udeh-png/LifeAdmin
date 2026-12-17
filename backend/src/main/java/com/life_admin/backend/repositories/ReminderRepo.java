package com.life_admin.backend.repositories;

import com.life_admin.backend.models.Reminder;
import org.springframework.data.mongodb.repository.MongoRepository;

@SuppressWarnings("NullableProblems")
public interface ReminderRepo extends MongoRepository<Reminder, String> {
}
