package com.example.crud.comment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	List<Comment> findAllByPostIdOrderByIdAsc(Long postId);

	@Modifying
	@Query("delete from Comment c where c.post.id = :postId")
	void deleteAllByPostId(@Param("postId") Long postId);

}
