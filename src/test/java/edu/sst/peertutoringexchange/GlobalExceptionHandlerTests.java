package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.dto.ErrorResponse;
import edu.sst.peertutoringexchange.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTests {

    @Test
    void unexpectedErrorGivesSafe500() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles");

        ResponseEntity<ErrorResponse> response = new GlobalExceptionHandler()
                .catchAll(new RuntimeException("secret detail"), request);

        assertEquals(500, response.getStatusCode().value());
        assertEquals(new ErrorResponse(500, "Internal server error", "/api/profiles", Map.of()),
                response.getBody());
    }
}
