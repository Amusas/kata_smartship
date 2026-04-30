package com.smartship.backend.shared.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponseTest {
    @Test
    void recordTest() {
        ErrorResponse er = new ErrorResponse("e");
        assertEquals("e", er.error());
    }
}
