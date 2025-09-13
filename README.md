# SOAP Greeting Service

A Spring Boot 3 SOAP Web Service application designed for deployment on WildFly 33.

## Overview

This application provides a simple SOAP web service with a `sayHello` endpoint that returns a personalized greeting message along with a timestamp.

## Features

- Spring Boot 3.2.0
- Jakarta EE 10 compatible
- SOAP 1.1/1.2 support
- WildFly 33 deployment ready
- Maven build system
- Comprehensive test coverage

## Project Structure

```
src/
├── main/
│   ├── java/com/example/soap/
│   │   ├── SoapGreetingServiceApplication.java
│   │   ├── config/
│   │   │   └── SoapConfig.java
│   │   ├── endpoint/
│   │   │   └── GreetingEndpoint.java
│   │   └── model/
│   │       ├── SayHelloRequest.java
│   │       ├── SayHelloResponse.java
│   │       └── GreetingFault.java
│   ├── resources/
│   │   ├── application.yml
│   │   ├── application.properties
│   │   ├── greeting.xsd
│   │   └── greeting.wsdl
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── web.xml
│       │   ├── jboss-web.xml
│       │   └── jboss-deployment-structure.xml
│       └── index.html
└── test/
    └── java/com/example/soap/
        └── GreetingEndpointTest.java
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- WildFly 33 (for deployment)

## Building the Application

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package as WAR
mvn clean package

# Skip tests and package
mvn clean package -DskipTests
```

## Running Locally

```bash
# Run with Spring Boot
mvn spring-boot:run

# Or run the JAR
java -jar target/soap-greeting-service-1.0.0.war
```

The service will be available at:
- **WSDL**: http://localhost:8080/soap-greeting-service/ws/greeting.wsdl
- **SOAP Endpoint**: http://localhost:8080/soap-greeting-service/ws
- **Web Interface**: http://localhost:8080/soap-greeting-service/

## WildFly 33 Deployment

### 1. Deploy the WAR file

**Recommended: Use the deployment script with simplified configuration**
```bash
# Deploy with simplified configuration (recommended)
./deploy.sh /path/to/wildfly --simple

# Or deploy with standard configuration
./deploy.sh /path/to/wildfly
```

**Manual deployment:**
```bash
# Copy WAR to WildFly deployments directory
cp target/soap-greeting-service-1.0.0.war $WILDFLY_HOME/standalone/deployments/

# Or use WildFly CLI
$WILDFLY_HOME/bin/jboss-cli.sh --connect --command="deploy target/soap-greeting-service-1.0.0.war"
```

**Note:** If you encounter deployment issues:
- `ModuleNotFoundException: org.glassfish.jakarta.xml.soap` → Use the `--simple` flag
- `LoggerFactory is not a Logback LoggerContext` → Already fixed in current version
- `javax/wsdl/extensions/ExtensibilityElement` → Already fixed in current version
- `Could not open ServletContext resource [/com.example.soap.config.SoapConfig]` → Already fixed in current version

See the [TROUBLESHOOTING.md](TROUBLESHOOTING.md) guide for detailed solutions.

### 2. Verify Deployment

```bash
# Check deployment status
$WILDFLY_HOME/bin/jboss-cli.sh --connect --command="deployment-info"

# Check logs
tail -f $WILDFLY_HOME/standalone/log/server.log
```

### 3. Access the Service

- **WSDL**: http://localhost:8080/soap-greeting-service/ws/greeting.wsdl
- **SOAP Endpoint**: http://localhost:8080/soap-greeting-service/ws
- **Web Interface**: http://localhost:8080/soap-greeting-service/

## SOAP Service Usage

### WSDL Location
```
http://localhost:8080/soap-greeting-service/ws/greeting.wsdl
```

### SOAP Request Example

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
    <soap:Body>
        <SayHelloRequest xmlns="http://example.com/soap/greeting">
            <name>John Doe</name>
        </SayHelloRequest>
    </soap:Body>
</soap:Envelope>
```

### SOAP Response Example

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
    <soap:Body>
        <SayHelloResponse xmlns="http://example.com/soap/greeting">
            <greeting>Hello, John Doe! Welcome to our SOAP service.</greeting>
            <timestamp>2024-01-15T10:30:00</timestamp>
        </SayHelloResponse>
    </soap:Body>
</soap:Envelope>
```

## Testing

### Unit Tests
```bash
mvn test
```

### SOAP Testing with SoapUI

1. Import the WSDL: `http://localhost:8080/soap-greeting-service/ws/greeting.wsdl`
2. Create a new request for the `sayHello` operation
3. Set the `name` parameter and execute

### cURL Testing

```bash
# Test SOAP endpoint
curl -X POST \
  -H "Content-Type: text/xml; charset=utf-8" \
  -H "SOAPAction: http://example.com/soap/greeting/sayHello" \
  -d '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body><SayHelloRequest xmlns="http://example.com/soap/greeting"><name>Test User</name></SayHelloRequest></soap:Body></soap:Envelope>' \
  http://localhost:8080/soap-greeting-service/ws
```

## Configuration

### Application Properties

The application can be configured using `application.properties` or `application.yml`:

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/soap-greeting-service

# Logging
logging.level.com.example.soap=DEBUG
logging.level.org.springframework.ws=DEBUG
```

### WildFly Configuration

The application includes WildFly-specific configuration files:
- `jboss-web.xml` - Context root and resource configuration
- `jboss-deployment-structure.xml` - Module dependencies and exclusions

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   - Change the port in `application.properties`
   - Or stop the conflicting service

2. **WildFly Deployment Fails**
   - Check Java version compatibility (requires Java 17+)
   - Verify WildFly 33 is running
   - Check deployment logs

3. **SOAP Service Not Accessible**
   - Verify the service is deployed successfully
   - Check firewall settings
   - Ensure correct context path

### Logs

- **Spring Boot**: Console output or `logs/` directory
- **WildFly**: `$WILDFLY_HOME/standalone/log/server.log`

## License

This project is licensed under the MIT License.
