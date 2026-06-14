package com.dxm.contentai.user;

import java.util.Arrays;

public enum CreatorType {
    PERSONAL_CREATOR,
    STUDENT_CREATOR,
    MERCHANT_OPERATOR,
    AGENCY_OPERATOR;

    public static CreatorType fromNullable(String value) {
        if (value == null || value.isBlank()) {
            return PERSONAL_CREATOR;
        }
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElse(PERSONAL_CREATOR);
    }
}
