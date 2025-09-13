package com.example.soap;

import com.example.soap.endpoint.GreetingEndpoint;
import com.example.soap.model.SayHelloRequest;
import com.example.soap.model.SayHelloResponse;
import com.example.soap.service.StringProcessorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GreetingEndpoint
 */
class GreetingEndpointTest {

    private GreetingEndpoint greetingEndpoint;
    private StringProcessorService stringProcessorService;

    @BeforeEach
    void setUp() {
        stringProcessorService = new StringProcessorService();
        greetingEndpoint = new GreetingEndpoint(stringProcessorService);
    }

    @Test
    void testSayHelloWithValidNameReturnsGreeting() {
        // Arrange
        SayHelloRequest request = new SayHelloRequest();
        request.setName("john doe");

        // Act
        SayHelloResponse response = greetingEndpoint.sayHello(request);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getGreeting());
        assertTrue(response.getGreeting().contains("JOHN DOE"));
        assertNotNull(response.getTimestamp());
    }

    @Test
    void testSayHelloWithEmptyNameThrowsException() {
        // Arrange
        SayHelloRequest request = new SayHelloRequest();
        request.setName("");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            greetingEndpoint.sayHello(request)
        );
    }

    @Test
    void testSayHelloWithNullNameThrowsException() {
        // Arrange
        SayHelloRequest request = new SayHelloRequest();
        request.setName(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            greetingEndpoint.sayHello(request)
        );
    }
}
