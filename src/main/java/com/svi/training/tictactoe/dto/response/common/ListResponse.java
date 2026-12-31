package com.svi.training.tictactoe.dto.response.common;

import java.util.List;

public record ListResponse<T>(List<T> list, String msg) {
}
