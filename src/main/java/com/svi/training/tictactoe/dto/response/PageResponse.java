package com.svi.training.tictactoe.dto.response;

import java.util.List;

public record PageResponse<T>(List<T> list, int page, int size, int totalItems, int totalPages, String msg) {
}
