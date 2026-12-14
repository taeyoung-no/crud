package com.example.crud.image;

import java.util.List;

public interface ImageStorage {

	String createUploadUrl(String key, String contentType);

	String getUrl(String key);

	List<String> deleteAll(List<String> keys);

}
