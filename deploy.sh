#!/bin/bash

# SOAP Greeting Service Deployment Script for WildFly 33
# Usage: ./deploy.sh [WILDFLY_HOME] [--simple]

set -e

# Default WildFly home directory
WILDFLY_HOME=${1:-$WILDFLY_HOME}
SIMPLE_DEPLOYMENT=${2:-""}

if [ -z "$WILDFLY_HOME" ]; then
    echo "Error: WILDFLY_HOME environment variable is not set"
    echo "Usage: ./deploy.sh [WILDFLY_HOME]"
    echo "Example: ./deploy.sh /opt/wildfly-33.0.0.Final"
    exit 1
fi

if [ ! -d "$WILDFLY_HOME" ]; then
    echo "Error: WildFly directory does not exist: $WILDFLY_HOME"
    exit 1
fi

echo "Deploying SOAP Greeting Service to WildFly 33..."
echo "WildFly Home: $WILDFLY_HOME"

# Build the project
echo "Building the project..."
mvn clean package -DskipTests

# Check if build was successful
if [ ! -f "target/soap-greeting-service-1.0.0.war" ]; then
    echo "Error: WAR file not found. Build failed."
    exit 1
fi

# Deploy to WildFly
echo "Deploying WAR file..."

# If simple deployment is requested, use the simplified deployment structure
if [ "$SIMPLE_DEPLOYMENT" = "--simple" ]; then
    echo "Using simplified deployment structure..."
    cp src/main/webapp/WEB-INF/jboss-deployment-structure-simple.xml src/main/webapp/WEB-INF/jboss-deployment-structure.xml
    mvn clean package -DskipTests
fi

cp target/soap-greeting-service-1.0.0.war "$WILDFLY_HOME/standalone/deployments/"

# Wait for deployment
echo "Waiting for deployment to complete..."
sleep 5

# Check deployment status
echo "Checking deployment status..."
"$WILDFLY_HOME/bin/jboss-cli.sh" --connect --command="deployment-info --name=soap-greeting-service-1.0.0.war"

echo ""
echo "Deployment completed!"
echo "Service URLs:"
echo "  WSDL: http://localhost:8080/soap-greeting-service/ws/greeting.wsdl"
echo "  SOAP Endpoint: http://localhost:8080/soap-greeting-service/ws"
echo "  Web Interface: http://localhost:8080/soap-greeting-service/"
echo ""
echo "To test the service:"
echo "  curl -X POST -H 'Content-Type: text/xml' -H 'SOAPAction: http://example.com/soap/greeting/sayHello' \\"
echo "    -d '<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><SayHelloRequest xmlns=\"http://example.com/soap/greeting\"><name>Test User</name></SayHelloRequest></soap:Body></soap:Envelope>' \\"
echo "    http://localhost:8080/soap-greeting-service/ws"
