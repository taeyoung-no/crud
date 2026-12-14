package com.example.crud.image;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.DeletedObject;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
@ConditionalOnProperty(name = "image.storage", havingValue = "s3")
public class S3ImageStorage implements ImageStorage {

	private static final Duration UPLOAD_URL_TTL = Duration.ofMinutes(10);

	private final S3Client s3Client;
	private final S3Presigner presigner;
	private final String bucket;
	private final String baseUrl;

	public S3ImageStorage(@Value("${image.s3.bucket}") String bucket, @Value("${image.s3.region}") String region) {
		this.s3Client = S3Client.builder().region(Region.of(region)).build();
		this.presigner = S3Presigner.builder().region(Region.of(region)).build();
		this.bucket = bucket;
		this.baseUrl = "https://" + bucket + ".s3." + region + ".amazonaws.com/";
	}

	@Override
	public String createUploadUrl(String key, String contentType) {
		PutObjectRequest request = PutObjectRequest.builder()
				.bucket(bucket)
				.key(key)
				.contentType(contentType)
				.build();
		PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
				.signatureDuration(UPLOAD_URL_TTL)
				.putObjectRequest(request)
				.build();
		return presigner.presignPutObject(presignRequest).url().toString();
	}

	@Override
	public String getUrl(String key) {
		return baseUrl + key;
	}

	@Override
	public List<String> deleteAll(List<String> keys) {
		List<ObjectIdentifier> objects = keys.stream()
				.map(key -> ObjectIdentifier.builder().key(key).build())
				.toList();
		DeleteObjectsRequest request = DeleteObjectsRequest.builder()
				.bucket(bucket)
				.delete(Delete.builder().objects(objects).build())
				.build();
		return s3Client.deleteObjects(request).deleted().stream()
				.map(DeletedObject::key)
				.toList();
	}

}
