package com.example.crud.global.page;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

// TODO: 댓글에도 페이지네이션 적용하기
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

	public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
		return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
				page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}

}
