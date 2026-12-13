package com.example.crud.user;

import jakarta.validation.constraints.NotNull;

public record UserResponse(@NotNull Long id, @NotNull String username) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getUsername());
	}

}
