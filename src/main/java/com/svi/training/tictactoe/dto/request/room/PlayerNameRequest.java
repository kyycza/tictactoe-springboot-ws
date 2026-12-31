package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlayerNameRequest(
        @NotBlank(message = "playerName is required.")
        @Size(max = 12, message = "playerName can have at most 12 characters.")
        @Pattern(regexp = "[^,\\r\\n]*", message = "playerName cannot contain commas or line breaks.")
        String playerName
) {
}
