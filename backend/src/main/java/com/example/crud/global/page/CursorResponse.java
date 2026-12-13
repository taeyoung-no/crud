package com.example.crud.global.page;

import java.util.List;

// TODO: 댓글에도 페이지네이션 적용하기
public record CursorResponse<T>(List<T> content, Long nextCursor, boolean hasNext) {
}
