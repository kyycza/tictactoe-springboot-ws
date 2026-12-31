package com.svi.training.tictactoe.util;

import com.svi.training.tictactoe.dto.response.common.PageResponse;
import org.springframework.http.ResponseEntity;

public final class ResponseUtil {

    private ResponseUtil() {
    }

    public static <T> ResponseEntity<PageResponse<T>> okOrNoContent(PageResponse<T> page) {
        return page.list().isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(page);
    }
}
