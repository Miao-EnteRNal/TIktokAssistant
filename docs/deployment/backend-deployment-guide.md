# Backend Deployment Guide

This guide covers deploying the Spring Boot backend application to the Tencent Cloud Lighthouse server.

## 1. Prepare Configuration Files

### 1.1 application-prod.yml Configuration

Create `application-prod.yml` in the backend resources folder:

```yaml
server:
  port: 8080

spring:
  application:
    name: drama-platform
  
  # MySQL Configuration
  datasource:
    url: jdbc:mysql://localhost:3306/drama_platform?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: drama_user
    password: ${MYSQL_PASSWORD:drama_secure_password}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
      connection-timeout: 20000
      pool-name: DramaHikariPool
  
  # Redis Configuration
  data:
    redis:
      host: localhost
      port: 6379
      password: ${REDIS_PASSWORD:your_redis_password}
      database: 0
      lettuce:
        pool:
          max-active: 16
          max-idle: 8
          min-idle: 2
          max-wait: 30000ms
  
  # JPA Configuration
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQL8Dialect
  
  # Jackson Configuration
  jackson:
    time-zone: Asia/Shanghai
    date-format: yyyy-MM-dd HH:mm:ss

# Claude AI Configuration
claude:
  api-key: ${CLAUDE_API_KEY:your_claude_api_key}
  base-url: https://api.anthropic.com
  model: claude-sonnet-4-20250514
  max-tokens: 1024

# Logging Configuration
logging:
  level:
    root: INFO
    com.drama.platform: DEBUG
  file:
    name: /var/log/drama-platform/application.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

# Actuator Configuration
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when_authorized

# SSE Configuration
sse:
  timeout: 86400000
  reconnect-interval: 5000
```

### 1.2 Environment Variables Setup

Create environment file `/etc/drama-platform/env`:

```bash
# MySQL Configuration
MYSQL_PASSWORD=your_mysql_password

# Redis Configuration
REDIS_PASSWORD=your_redis_password

# Claude API Configuration
CLAUDE_API_KEY=sk-ant-api03-your-claude-api-key

# Application Environment
SPRING_PROFILES_ACTIVE=prod
```

Set proper permissions:

```bash
sudo chmod 600 /etc/drama-platform/env
sudo chown drama:drama /etc/drama-platform/env
```

## 2. Build the Application

### 2.1 Build JAR Locally

On your development machine:

```bash
# Navigate to backend directory
cd backend

# Clean and build
mvn clean package -DskipTests

# The JAR file will be at:
# target/drama-platform-0.0.1-SNAPSHOT.jar
```

### 2.2 Alternative: Build with Tests

```bash
# Run tests during build
mvn clean package

# If tests fail, fix issues before deployment
```

## 3. Deploy to Server

### 3.1 Create Application Directory

On the server:

```bash
# Create application directory
sudo mkdir -p /opt/drama-platform
sudo mkdir -p /var/log/drama-platform

# Create drama user (if not exists)
sudo useradd -r -s /bin/false drama
sudo chown -drama:drama /opt/drama-platform
sudo chown -drama:drama /var/log/drama-platform
```

### 3.2 Upload JAR File

From your local machine:

```bash
# Upload JAR via SCP
scp target/drama-platform-0.0.1-SNAPSHOT.jar \
    ubuntu@<server-ip>:/tmp/drama-platform.jar

# SSH into server and move file
ssh ubuntu@<server-ip>
sudo mv /tmp/drama-platform.jar /opt/drama-platform/
sudo chown drama:drama /opt/drama-platform/drama-platform.jar
```

### 3.3 Upload Configuration

```bash
# Upload production configuration
scp src/main/resources/application-prod.yml \
    ubuntu@<server-ip>:/tmp/

ssh ubuntu@<server-ip>
sudo mv /tmp/application-prod.yml /opt/drama-platform/
sudo chown drama:drama /opt/drama-platform/application-prod.yml
```

## 4. Create Systemd Service

### 4.1 Service File

Create `/etc/systemd/system/drama-platform.service`:

```ini
[Unit]
Description=Drama Platform Spring Boot Application
After=syslog.target network.target mysql.service redis.service
Wants=mysql.service redis.service

[Service]
User=drama
Group=drama
Type=simple
WorkingDirectory=/opt/drama-platform
EnvironmentFile=/etc/drama-platform/env
ExecStart=/usr/bin/java \
    -Xms512m \
    -Xmx1024m \
    -XX:+UseG1GC \
    -XX:MaxGCPauseMillis=200 \
    -Dspring.profiles.active=prod \
    -Dspring.config.location=classpath:/,file:/opt/drama-platform/ \
    -jar /opt/drama-platform/drama-platform.jar
ExecStop=/bin/kill -15 $MAINPID
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=drama-platform

# Security settings
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/var/log/drama-platform

[Install]
WantedBy=multi-user.target
```

### 4.2 Enable and Start Service

```bash
# Reload systemd daemon
sudo systemctl daemon-reload

# Enable service to start on boot
sudo systemctl enable drama-platform

# Start the service
sudo systemctl start drama-platform

# Check status
sudo systemctl status drama-platform
```

## 5. Manage the Application

### 5.1 Common systemctl Commands

```bash
# Start application
sudo systemctl start drama-platform

# Stop application
sudo systemctl stop drama-platform

# Restart application
sudo systemctl restart drama-platform

# Check status
sudo systemctl status drama-platform

# View logs (last 100 lines)
sudo journalctl -u drama-platform -n 100

# Follow logs in real-time
sudo journalctl -u drama-platform -f

# View logs from today
sudo journalctl -u drama-platform --since today

# Check if enabled on boot
sudo systemctl is-enabled drama-platform
```

### 5.2 View Application Logs

```bash
# View application log file
sudo tail -f /var/log/drama-platform/application.log

# View last 200 lines
sudo tail -n 200 /var/log/drama-platform/application.log

# Search for errors
sudo grep -i error /var/log/drama-platform/application.log

# View logs by date
sudo grep "2024-01-15" /var/log/drama-platform/application.log
```

## 6. Health Check

### 6.1 Actuator Health Endpoint

```bash
# Check application health
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP","groups":["liveness","readiness"]...}
```

### 6.2 Database Connection Check

```bash
# Check MySQL connectivity
curl http://localhost:8080/actuator/health | jq '.components.db'

# Expected: {"status":"UP",...}
```

### 6.3 Redis Connection Check

```bash
# Check Redis connectivity
curl http://localhost:8080/actuator/health | jq '.components.redis'

# Expected: {"status":"UP",...}
```

## 7. Database Initialization

### 7.1 Import Sample Data

```bash
# Upload sample data SQL
scp docs/deployment/sample-data.sql ubuntu@<server-ip>:/tmp/

# Import into database
ssh ubuntu@<server-ip>
mysql -u drama_user -p drama_platform < /tmp/sample-data.sql
```

### 7.2 Verify Data

```bash
mysql -u drama_user -p drama_platform -e "
SELECT COUNT(*) as series_count FROM series;
SELECT COUNT(*) as videos_count FROM videos;
SELECT COUNT(*) as highlights_count FROM highlights;
SELECT COUNT(*) as branches_count FROM branches;
"
```

## 8. Update Application

### 8.1 Standard Update Process

```bash
# 1. Build new version locally
mvn clean package -DskipTests

# 2. Stop service on server
ssh ubuntu@<server-ip> "sudo systemctl stop drama-platform"

# 3. Upload new JAR
scp target/drama-platform-0.0.1-SNAPSHOT.jar \
    ubuntu@<server-ip>:/tmp/drama-platform.jar

# 4. Replace old JAR
ssh ubuntu@<server-ip> "
    sudo mv /tmp/drama-platform.jar /opt/drama-platform/drama-platform.jar
    sudo chown drama:drama /opt/drama-platform/drama-platform.jar
"

# 5. Start service
ssh ubuntu@<server-ip> "sudo systemctl start drama-platform"

# 6. Verify
ssh ubuntu@<server-ip> "curl -s localhost:8080/actuator/health"
```

### 8.2 Rollback

```bash
# Keep backup of previous version
ssh ubuntu@<server-ip> "
    sudo cp /opt/drama-platform/drama-platform.jar \
           /opt/drama-platform/drama-platform.jar.backup
"

# If rollback needed:
ssh ubuntu@<server-ip> "
    sudo systemctl stop drama-platform
    sudo cp /opt/drama-platform/drama-platform.jar.backup \
           /opt/drama-platform/drama-platform.jar
    sudo systemctl start drama-platform
"
```

## 9. Troubleshooting

### 9.1 Application Won't Start

```bash
# Check logs
sudo journalctl -u drama-platform -n 100 --no-pager

# Common issues:
# 1. MySQL not running
sudo systemctl status mysql

# 2. Redis not running
sudo systemctl status redis-server

# 3. Port already in use
sudo netstat -tlnp | grep 8080
```

### 9.2 Memory Issues

```bash
# Check memory usage
free -h

# Check Java process memory
ps aux | grep java

# Adjust JVM settings in systemd service file:
# -Xms256m -Xmx512m for smaller servers
```

### 9.3 Database Connection Issues

```bash
# Test MySQL connection
mysql -u drama_user -p -h localhost drama_platform

# Check MySQL status
sudo systemctl status mysql

# Check error logs
sudo tail -f /var/log/mysql/error.log
```

## 10. Performance Tuning

### 10.1 JVM Settings

Adjust based on server resources:

```bash
# For 4GB RAM server
-Xms1024m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200

# For 2GB RAM server
-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

### 10.2 Connection Pool

Adjust in `application-prod.yml`:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20    # Increase for high traffic
      minimum-idle: 5          # Adjust based on baseline load
```

## 11. Security Checklist

- [ ] MySQL password is strong and stored in environment file
- [ ] Redis password is set and stored in environment file
- [ ] Claude API key is stored securely (not in code)
- [ ] Application runs as non-root user (drama)
- [ ] Log files have proper permissions
- [ ] Only necessary ports are open (22, 80, 443)
- [ ] SSL/TLS is configured (see Nginx guide)

## 12. Next Steps

- Configure Nginx reverse proxy: [Nginx Configuration Guide](./nginx-configuration.md)
- Build Android APK: [Android Production Build Guide](./android-production-build.md)
