package com.example.crud.post;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {

	List<Post> findByIdLessThanOrderByIdDesc(Long id, Limit limit);

	List<Post> findTop20ByOrderByLikeCountDescIdDesc();

}
