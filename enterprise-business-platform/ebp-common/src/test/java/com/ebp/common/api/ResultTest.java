package com.ebp.common.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {

    @Test
    void successWrapsDataAndCode() {
        Result<String> result = Result.success("payload");

        assertEquals("SUCCESS", result.code());
        assertEquals("payload", result.data());
    }

    @Test
    void failureKeepsCodeAndMessage() {
        Result<Void> result = Result.failure(ResultCode.VALIDATION_ERROR);

        assertEquals("VALIDATION_ERROR", result.code());
        assertNull(result.data());
    }
}
