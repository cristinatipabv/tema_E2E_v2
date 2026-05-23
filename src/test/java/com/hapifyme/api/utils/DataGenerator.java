package com.hapifyme.api.utils;

import java.util.UUID;

public class DataGenerator {

    public static String generateRandomEmail() {
        return "test_" + UUID.randomUUID() + "@mail.com";
    }

    public static String generateRandomName() {
        return "User_" + UUID.randomUUID()
                .toString()
                .substring(0, 8);
    }
}