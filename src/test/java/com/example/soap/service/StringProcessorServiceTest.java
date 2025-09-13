package com.example.soap.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StringProcessorService
 */
@SpringBootTest
@ActiveProfiles("test")
class StringProcessorServiceTest {

    private StringProcessorService stringProcessorService;

    @BeforeEach
    void setUp() {
        stringProcessorService = new StringProcessorService();
    }

    @Test
    void testToUpperCaseWithValidInput() {
        // Arrange
        String input = "hello world";

        // Act
        String result = stringProcessorService.toUpperCase(input);

        // Assert
        assertEquals("HELLO WORLD", result);
    }

    @Test
    void testToUpperCaseWithNullInput() {
        // Arrange
        String input = null;

        // Act
        String result = stringProcessorService.toUpperCase(input);

        // Assert
        assertNull(result);
    }

    @Test
    void testToUpperCaseWithEmptyString() {
        // Arrange
        String input = "";

        // Act
        String result = stringProcessorService.toUpperCase(input);

        // Assert
        assertEquals("", result);
    }

    @Test
    void testToUpperCaseWithMixedCase() {
        // Arrange
        String input = "HeLLo WoRLd";

        // Act
        String result = stringProcessorService.toUpperCase(input);

        // Assert
        assertEquals("HELLO WORLD", result);
    }

    @Test
    void testToUpperCaseWithPrefixValidInput() {
        // Arrange
        String input = "test";
        String prefix = "USER: ";

        // Act
        String result = stringProcessorService.toUpperCaseWithPrefix(input, prefix);

        // Assert
        assertEquals("USER: TEST", result);
    }

    @Test
    void testToUpperCaseWithPrefixNullInput() {
        // Arrange
        String input = null;
        String prefix = "USER: ";

        // Act
        String result = stringProcessorService.toUpperCaseWithPrefix(input, prefix);

        // Assert
        assertNull(result);
    }

    @Test
    void testToUpperCaseWithPrefixNullPrefix() {
        // Arrange
        String input = "test";
        String prefix = null;

        // Act
        String result = stringProcessorService.toUpperCaseWithPrefix(input, prefix);

        // Assert
        assertEquals("TEST", result);
    }
}
