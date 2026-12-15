package com.example.crud.image;

import jakarta.validation.constraints.NotNull;

public record ImageResponse(@NotNull String key, @NotNull String url) {
}
