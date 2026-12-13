package com.example.crud.image;

public interface ImageStorage {

	String createUploadUrl(String key, String contentType);

	String getUrl(String key);

}
