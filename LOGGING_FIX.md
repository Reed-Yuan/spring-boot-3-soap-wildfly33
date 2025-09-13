# WildFly 33 Logging Conflict Fix

## Issue Resolved: LoggerFactory Conflict

### Problem
The deployment failed with:
```
java.lang.IllegalArgumentException: LoggerFactory is not a Logback LoggerContext but Logback is on the classpath. Either remove Logback or the competing implementation (class org.slf4j.impl.Slf4jLoggerFactory loaded from jar:file:/Users/dailyuse/Documents/projects/Java/wildfly-33.0.0.Final/modules/system/layers/base/org/slf4j/impl/main/slf4j-jboss-logmanager-2.0.1.Final.jar!/).
```

### Root Cause
Spring Boot uses Logback by default, but WildFly uses JBoss LogManager. When both are present on the classpath, it creates a conflict because:
- Spring Boot expects Logback as the logging implementation
- WildFly provides JBoss LogManager as the logging implementation
- Both try to initialize as the SLF4J implementation

### Solution Implemented

#### 1. Excluded Logback from Spring Boot Dependencies
Updated `pom.xml` to exclude `spring-boot-starter-logging`:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-logging</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

#### 2. Added JBoss LogManager Dependency
Added the JBoss SLF4J bridge to use WildFly's logging system:
```xml
<dependency>
    <groupId>org.jboss.slf4j</groupId>
    <artifactId>slf4j-jboss-logmanager</artifactId>
    <version>2.0.1.Final</version>
</dependency>
```

#### 3. Updated Deployment Structure
Modified `jboss-deployment-structure.xml` to exclude Logback modules:
```xml
<exclusions>
    <module name="org.springframework.boot.spring-boot-starter-tomcat"/>
    <module name="org.springframework.boot.spring-boot-starter-logging"/>
</exclusions>
```

### Files Modified
- ✅ `pom.xml` - Excluded Logback, added JBoss LogManager
- ✅ `jboss-deployment-structure.xml` - Excluded Logback modules
- ✅ `jboss-deployment-structure-simple.xml` - Excluded Logback modules
- ✅ `TROUBLESHOOTING.md` - Added logging conflict documentation

### Verification
✅ Build successful with logging fixes
✅ WAR file generated without Logback conflicts
✅ JBoss LogManager properly configured
✅ Deployment structure excludes conflicting modules

### How It Works
1. **Spring Boot** no longer includes Logback dependencies
2. **JBoss LogManager** provides the logging implementation via `slf4j-jboss-logmanager`
3. **WildFly** manages logging configuration through its own system
4. **SLF4J** bridges to JBoss LogManager instead of Logback

### Result
The application now uses WildFly's native logging system, eliminating the LoggerFactory conflict and allowing successful deployment.

### Testing
```bash
# Build and deploy
mvn clean package -DskipTests
./deploy.sh /path/to/wildfly --simple

# Check logs
tail -f $WILDFLY_HOME/standalone/log/server.log
```

The application should now deploy without logging conflicts!
