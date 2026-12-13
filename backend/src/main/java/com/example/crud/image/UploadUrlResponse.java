package com.example.crud.image;

import jakarta.validation.constraints.NotNull;

public record UploadUrlResponse(@NotNull String key, @NotNull String uploadUrl) {
}
