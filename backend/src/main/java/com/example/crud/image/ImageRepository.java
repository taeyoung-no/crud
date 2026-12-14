package com.example.crud.image;

import com.example.crud.post.Post;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ImageRepository extends JpaRepository<Image, Long> {

	@Modifying
	@Query("""
			update Image i
			set i.post = :post, i.status = com.example.crud.image.ImageStatus.ATTACHED, i.statusChangedAt = :now
			where i.imageKey in :keys and i.ownerId = :ownerId and i.status = com.example.crud.image.ImageStatus.PENDING
			""")
	int attach(@Param("post") Post post, @Param("keys") List<String> keys, @Param("ownerId") Long ownerId,
			@Param("now") LocalDateTime now);

	@Modifying
	@Query("""
			update Image i
			set i.post = null, i.status = com.example.crud.image.ImageStatus.DELETED, i.statusChangedAt = :now
			where i.post.id = :postId
			""")
	void detachAllByPostId(@Param("postId") Long postId, @Param("now") LocalDateTime now);

	@Modifying
	@Query("""
			update Image i
			set i.post = null, i.status = com.example.crud.image.ImageStatus.DELETED, i.statusChangedAt = :now
			where i.post.id = :postId and i.imageKey not in :keys
			""")
	void detachByPostIdExcept(@Param("postId") Long postId, @Param("keys") List<String> keys,
			@Param("now") LocalDateTime now);

	@Query("select i.imageKey from Image i where i.post.id = :postId order by i.id")
	List<String> findImageKeysByPostId(@Param("postId") Long postId);

	@Modifying
	@Query("""
			update Image i
			set i.status = com.example.crud.image.ImageStatus.DELETED, i.statusChangedAt = :now
			where i.status = com.example.crud.image.ImageStatus.PENDING and i.statusChangedAt < :before
			""")
	int expirePending(@Param("before") LocalDateTime before, @Param("now") LocalDateTime now);

	@Query("select i.imageKey from Image i where i.status = com.example.crud.image.ImageStatus.DELETED order by i.id")
	List<String> findDeletedImageKeys(Limit limit);

	@Modifying
	@Query("delete from Image i where i.imageKey in :keys and i.status = com.example.crud.image.ImageStatus.DELETED")
	void deleteDeletedByImageKeys(@Param("keys") List<String> keys);

}
