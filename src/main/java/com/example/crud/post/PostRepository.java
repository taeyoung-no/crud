package com.example.crud.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PostRepository extends JpaRepository<Post, Long> {

	@Query(value = "select p from Post p join fetch p.author order by p.id desc",
			countQuery = "select count(p) from Post p")
	Page<Post> findAllByOrderByIdDesc(Pageable pageable);

}
