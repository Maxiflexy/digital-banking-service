FROM amazoncorretto:21-alpine

# Install curl for health checks
RUN apk add --no-cache curl

WORKDIR /app

# Copy pre-built JAR artifact from CI workspace
COPY target/*.jar app.jar

# Expose the correct port for auth-service
EXPOSE 8085

# Set JVM options for better resource usage
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Run the application
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]