package com.example.soap.service;

import org.springframework.stereotype.Service;

/**
 * Service component for string processing operations
 */
@Service
public class StringProcessorService {

    /**
     * Converts the input string to uppercase
     * 
     * @param input the input string to convert
     * @return the uppercase version of the input string
     */
    public String toUpperCase(String input) {
        if (input == null) {
            return null;
        }
        return input.toUpperCase();
    }

    /**
     * Converts the input string to uppercase and adds a prefix
     * 
     * @param input the input string to convert
     * @param prefix the prefix to add
     * @return the prefixed uppercase version of the input string
     */
    public String toUpperCaseWithPrefix(String input, String prefix) {
        if (input == null) {
            return null;
        }
        if (prefix == null) {
            prefix = "";
        }
        return prefix + input.toUpperCase();
    }
}
