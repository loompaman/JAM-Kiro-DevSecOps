FROM openjdk:11-jre-slim

# VULNERABILITY: Running as root user
USER root

# VULNERABILITY: Installing unnecessary packages
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    vim \
    net-tools \
    telnet \
    && rm -rf /var/lib/apt/lists/*

# VULNERABILITY: Copying sensitive files
COPY secrets/ /app/secrets/
COPY application.properties /app/config/

# VULNERABILITY: Hardcoded credentials in Dockerfile
ENV DB_PASSWORD=BankAdmin2024!@#$
ENV API_KEY=sk-live_1234567890abcdef
ENV ADMIN_USER=bank_admin
ENV ADMIN_PASS=AdminPassword123!

# VULNERABILITY: Exposing internal ports
EXPOSE 8080 8081 3306 6379

WORKDIR /app

# VULNERABILITY: Copying all files including sensitive ones
COPY . /app/

# VULNERABILITY: Setting overly permissive file permissions
RUN chmod 777 /app -R

# VULNERABILITY: No health check or security scanning
# COMPLIANCE ISSUE: No vulnerability scanning in build process

# VULNERABILITY: Running application as root
CMD ["java", "-jar", "banking-app.jar"]