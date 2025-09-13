# Troubleshooting WildFly 33 Deployment

## Issue 1: ModuleNotFoundException: org.glassfish.jakarta.xml.soap

### Problem
When deploying to WildFly 33, you may encounter the error:
```
org.jboss.modules.ModuleNotFoundException: org.glassfish.jakarta.xml.soap
```

## Issue 2: Logging Conflict - LoggerFactory is not a Logback LoggerContext

### Problem
When deploying to WildFly 33, you may encounter the error:
```
java.lang.IllegalArgumentException: LoggerFactory is not a Logback LoggerContext but Logback is on the classpath
```

### Root Cause
Spring Boot uses Logback by default, but WildFly uses JBoss LogManager. This creates a conflict when both are present on the classpath.

### Solution
The logging conflict has been resolved by:
1. Excluding `spring-boot-starter-logging` from Spring Boot dependencies
2. Adding `org.jboss.slf4j:slf4j-jboss-logmanager` dependency
3. Excluding Logback modules in `jboss-deployment-structure.xml`

This is already configured in the current project.

## Issue 3: WSDL Processing Error - ExtensibilityElement

### Problem
When deploying to WildFly 33, you may encounter the error:
```
Failed to instantiate [org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition]: Factory method 'defaultWsdl11Definition' threw exception with message: javax/wsdl/extensions/ExtensibilityElement
```

### Root Cause
Spring Web Services requires WSDL4J library for WSDL processing, but it's not included by default. The `javax.wsdl.extensions.ExtensibilityElement` class is part of WSDL4J.

### Solution
The WSDL processing error has been resolved by adding the WSDL4J dependency:
```xml
<dependency>
    <groupId>wsdl4j</groupId>
    <artifactId>wsdl4j</artifactId>
    <version>1.6.3</version>
</dependency>
```

This is already configured in the current project.

## Issue 4: ServletContext Resource Not Found - SoapConfig

### Problem
When deploying to WildFly 33, you may encounter the error:
```
java.io.FileNotFoundException: Could not open ServletContext resource [/com.example.soap.config.SoapConfig]
```

### Root Cause
WildFly couldn't find the Spring configuration class in the servlet context. This happens when the web.xml tries to reference configuration classes directly instead of letting Spring Boot handle the configuration.

### Solution
The servlet context issue has been resolved by:
1. Simplifying `web.xml` to remove direct servlet configuration
2. Letting Spring Boot handle all servlet configuration through annotations
3. Adding `@ComponentScan` to ensure all configurations are picked up
4. Using Spring Boot's auto-configuration for SOAP services

This is already configured in the current project.

### Root Cause for Module Issue
WildFly 33 doesn't include all Jakarta EE implementation modules by default. The application is trying to reference modules that don't exist in the WildFly installation.

### Solutions

#### Solution 1: Use Simplified Deployment (Recommended)
Use the simplified deployment structure that relies on bundled dependencies:

```bash
# Deploy with simplified configuration
./deploy.sh /path/to/wildfly --simple
```

This approach:
- Uses minimal module dependencies
- Relies on JARs bundled in the WAR file
- Avoids module resolution issues

#### Solution 2: Add Missing Modules to WildFly
If you prefer to use WildFly modules, add the required modules:

1. **Create Module Directory:**
   ```bash
   mkdir -p $WILDFLY_HOME/modules/system/layers/base/org/glassfish/jakarta/xml/soap/main
   ```

2. **Download Required JARs:**
   - `jakarta.xml.soap-api-1.4.2.jar`
   - `saaj-impl-1.5.4.jar`

3. **Create module.xml:**
   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <module xmlns="urn:jboss:module:1.1" name="org.glassfish.jakarta.xml.soap">
       <resources>
           <resource-root path="jakarta.xml.soap-api-1.4.2.jar"/>
           <resource-root path="saaj-impl-1.5.4.jar"/>
       </resources>
       <dependencies>
           <module name="javax.api"/>
           <module name="jakarta.xml.soap.api"/>
       </dependencies>
   </module>
   ```

#### Solution 3: Use Different WildFly Version
Consider using WildFly 31 or 32 which may have better Jakarta EE module support.

### Verification Steps

1. **Check Available Modules:**
   ```bash
   ls $WILDFLY_HOME/modules/system/layers/base/org/glassfish/
   ```

2. **Check Deployment Logs:**
   ```bash
   tail -f $WILDFLY_HOME/standalone/log/server.log
   ```

3. **Verify WAR Contents:**
   ```bash
   jar -tf target/soap-greeting-service-1.0.0.war | grep -E "(soap|jaxb)"
   ```

### Alternative Deployment Methods

#### Method 1: Spring Boot Standalone
Run as a standalone Spring Boot application:
```bash
mvn spring-boot:run
```

#### Method 2: External Tomcat
Deploy to Tomcat instead of WildFly:
```bash
cp target/soap-greeting-service-1.0.0.war $TOMCAT_HOME/webapps/
```

### Configuration Files

- **Standard Deployment:** `src/main/webapp/WEB-INF/jboss-deployment-structure.xml`
- **Simplified Deployment:** `src/main/webapp/WEB-INF/jboss-deployment-structure-simple.xml`

### Quick Fix Commands

```bash
# Use simplified deployment
./deploy.sh /path/to/wildfly --simple

# Or manually switch to simplified config
cp src/main/webapp/WEB-INF/jboss-deployment-structure-simple.xml src/main/webapp/WEB-INF/jboss-deployment-structure.xml
mvn clean package -DskipTests
cp target/soap-greeting-service-1.0.0.war $WILDFLY_HOME/standalone/deployments/
```

### Expected Behavior After Fix

- Application deploys without module errors
- WSDL accessible at: `http://localhost:8080/soap-greeting-service/ws/greeting.wsdl`
- SOAP endpoint responds at: `http://localhost:8080/soap-greeting-service/ws`
- Web interface available at: `http://localhost:8080/soap-greeting-service/`
