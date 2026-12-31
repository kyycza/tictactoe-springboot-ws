package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.constant.ResponseMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PageMapper {

    public <T> PageResponse<T> toPage(List<T> items, int page, int size) {
        List<T> pageItems = items.stream()
                .skip((long) page * size)
                .limit(size)
                .toList();
        int totalPages = Math.ceilDiv(items.size(), size);
        return new PageResponse<>(pageItems, page, size, items.size(), totalPages,
                ResponseMessage.RECORDS_FOUND.getText());
    }
}
