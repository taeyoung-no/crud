package com.example.crud.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
		@NotBlank @Size(min = 4, max = 20) String username,
		@NotBlank @Size(min = 8, max = 64) String password) {
}
