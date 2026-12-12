package com.example.crud.post;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

	List<Post> findByIdLessThanOrderByIdDesc(Long id, Limit limit);

	List<Post> findTop20ByOrderByLikeCountDescIdDesc();

	@Modifying
	@Query("update Post p set p.likeCount = p.likeCount + 1 where p.id = :id")
	void incrementLikeCount(@Param("id") Long id);

}
