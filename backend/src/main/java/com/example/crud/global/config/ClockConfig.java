package com.example.crud.global.config;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

	@Bean
	public Clock clock(@Value("${popular.fixed-now:}") String fixedNow) {
		ZoneId zone = ZoneId.systemDefault();
		if (fixedNow.isBlank()) {
			return Clock.system(zone);
		}
		return Clock.fixed(LocalDateTime.parse(fixedNow).atZone(zone).toInstant(), zone);
	}

}
