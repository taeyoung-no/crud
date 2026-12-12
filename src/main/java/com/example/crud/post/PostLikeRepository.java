package com.example.crud.post;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

	boolean existsByPostIdAndUserId(Long postId, Long userId);

	long countByPostId(Long postId);

	@Query("""
			select new com.example.crud.post.PostLikeCount(pl.post.id, count(pl))
			from PostLike pl
			where pl.post.id in :postIds
			group by pl.post.id
			""")
	List<PostLikeCount> countByPostIds(@Param("postIds") List<Long> postIds);

}
