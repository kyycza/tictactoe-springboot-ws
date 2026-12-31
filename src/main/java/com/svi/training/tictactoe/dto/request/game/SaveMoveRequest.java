package com.svi.training.tictactoe.dto.request.game;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SaveMoveRequest(
        @NotNull(message = "gameid is required.")
        UUID gameid,

        @NotNull(message = "playerid is required.")
        UUID playerid,

        @NotBlank(message = "playerName is required.")
        @Size(max = 12, message = "playerName can have at most 12 characters.")
        @Pattern(regexp = "[^,\\r\\n]*", message = "playerName cannot contain commas or line breaks.")
        String playerName,

        @NotNull(message = "symbol is required.")
        @Pattern(regexp = "[XO]", message = "symbol must be X or O.")
        String symbol,

        @NotNull(message = "location is required.")
        @Min(value = 0, message = "location must be a number from 0 to 8.")
        @Max(value = 8, message = "location must be a number from 0 to 8.")
        Integer location,

        @NotNull(message = "datesave is required.")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}",
                message = "datesave must use the format yyyy-MM-dd HH:mm:ss.")
        String datesave
) {
}
