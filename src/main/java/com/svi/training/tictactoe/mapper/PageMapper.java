package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.ResponseMessage;
import com.svi.training.tictactoe.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PageMapper {

    private static final int MAX_SIZE = 50;

    /** Takes one page out of the whole list. The first page is 0. */
    public <T> PageResponse<T> toPage(List<T> items, int page, int size) {
        checkPage(page, size);
        List<T> pageItems = items.stream()
                .skip((long) page * size)
                .limit(size)
                .toList();
        int totalPages = Math.ceilDiv(items.size(), size);
        return new PageResponse<>(pageItems, page, size, items.size(), totalPages,
                ResponseMessage.RECORDS_FOUND.getText());
    }

    private void checkPage(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException(ErrorMessage.INVALID_PAGE.format());
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new InvalidRequestException(ErrorMessage.INVALID_SIZE.format());
        }
    }
}
