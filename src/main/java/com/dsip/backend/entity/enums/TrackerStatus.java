package com.dsip.backend.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum TrackerStatus {
    ACTIVE(1),
    PAUSED(2);

    private final int value;

    public static TrackerStatus fromValue(int value) {
        return Arrays.stream(values())
                .filter(status -> status.value == value)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown TrackerStatus value: " + value));
    }
}
