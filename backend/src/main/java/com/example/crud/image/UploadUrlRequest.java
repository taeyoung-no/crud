package com.example.crud.image;

import jakarta.validation.constraints.NotBlank;

public record UploadUrlRequest(@NotBlank String contentType) {
}
