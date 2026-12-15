package com.life_admin.backend.utils;

import com.life_admin.backend.models.BusinessAccount;

import java.time.Instant;
import java.time.ZoneId;

public record BookingNotification (String toEmail, String businessName, String username,
                                   String serviceName, Instant startTime, ZoneId businessZone,
                                   BusinessAccount.Location location) {
}
