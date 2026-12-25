package com.svi.training.tictactoe.util;

import com.svi.training.tictactoe.dto.response.PageResponse;
import org.springframework.http.ResponseEntity;

public final class ResponseUtil {

    private ResponseUtil() {
    }

    /** 200 with the page, or 204 if the page is empty. */
    public static <T> ResponseEntity<PageResponse<T>> okOrNoContent(PageResponse<T> page) {
        return page.list().isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(page);
    }
}
