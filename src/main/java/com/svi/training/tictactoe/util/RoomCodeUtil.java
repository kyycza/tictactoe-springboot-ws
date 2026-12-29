package com.svi.training.tictactoe.util;

import java.security.SecureRandom;

public final class RoomCodeUtil {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String FORMAT = "[A-Z2-9]{5}";
    private static final int LENGTH = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private RoomCodeUtil() {
    }

    public static String generate() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            code.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    public static boolean isValid(String code) {
        return code.matches(FORMAT);
    }
}
