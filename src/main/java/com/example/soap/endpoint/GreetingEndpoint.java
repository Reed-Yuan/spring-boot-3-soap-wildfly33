package com.example.soap.endpoint;

import com.example.soap.model.GreetingFault;
import com.example.soap.model.SayHelloRequest;
import com.example.soap.model.SayHelloResponse;
import com.example.soap.service.StringProcessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.SoapFault;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

/**
 * SOAP endpoint for greeting service
 */
@Endpoint
public class GreetingEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/soap/greeting";

    private final StringProcessorService stringProcessorService;

    /**
     * Constructor with dependency injection
     * 
     * @param stringProcessorService the string processor service
     */
    @Autowired
    public GreetingEndpoint(StringProcessorService stringProcessorService) {
        this.stringProcessorService = stringProcessorService;
    }

    /**
     * Handles the sayHello SOAP request
     * 
     * @param request the sayHello request
     * @return the sayHello response
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "SayHelloRequest")
    @ResponsePayload
    public SayHelloResponse sayHello(@RequestPayload SayHelloRequest request) {
        // Validate input
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }

        // Process the name using the string processor service
        String processedName = stringProcessorService.toUpperCase(request.getName());
        
        // Create response
        SayHelloResponse response = new SayHelloResponse();
        response.setGreeting("Hello, " + processedName + "! Welcome to our SOAP service.");
        
        // Convert LocalDateTime to XMLGregorianCalendar
        try {
            LocalDateTime now = LocalDateTime.now();
            ZonedDateTime zonedDateTime = now.atZone(ZoneId.systemDefault());
            java.util.GregorianCalendar gregorianCalendar = java.util.GregorianCalendar
                .from(zonedDateTime);
            XMLGregorianCalendar xmlGregorianCalendar = DatatypeFactory.newInstance()
                .newXMLGregorianCalendar(gregorianCalendar);
            response.setTimestamp(xmlGregorianCalendar);
        } catch (Exception e) {
            throw new RuntimeException("Error creating timestamp", e);
        }

        return response;
    }
}