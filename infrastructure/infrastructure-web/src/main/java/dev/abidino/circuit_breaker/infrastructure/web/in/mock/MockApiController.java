package dev.abidino.circuit_breaker.infrastructure.web.in.mock;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mocks")
public class MockApiController {

    @GetMapping
    public ResponseEntity<MockResponse> getMockResponse(@RequestParam(value = "status", defaultValue = "success") String status) {
        if ("fail".equalsIgnoreCase(status)) {
            MockResponse response = new MockResponse("External API call failed.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
        MockResponse response = new MockResponse("This is a mock response from the external API.");
        return ResponseEntity.ok(response);
    }
}
