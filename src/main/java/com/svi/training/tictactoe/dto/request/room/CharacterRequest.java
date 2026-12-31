package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CharacterRequest(
        @NotNull(message = "character is required.")
        @Pattern(regexp = "[a-z]{1,20}", message = "character can only have lowercase letters.")
        String character) {
}
