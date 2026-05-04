# Output Job Tracker - Complete Deployment Guide

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Database Setup](#database-setup)
3. [Backend Deployment](#backend-deployment)
4. [Frontend Deployment](#frontend-deployment)
5. [Production Configuration](#production-configuration)
6. [Deployment Options](#deployment-options)
7. [Post-Deployment](#post-deployment)
8. [Monitoring & Maintenance](#monitoring--maintenance)
9. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software
- **Java JDK 11 or higher**
- **Maven 3.6+**
- **Node.js 16+ and npm**
- **MySQL 8.0+**
- **Git**

### Optional (for production)
- **Docker & Docker Compose**
- **Nginx** (for reverse proxy)
- **SSL Certificate** (Let's Encrypt recommended)

---

## Database Setup

### Step 1: Install MySQL

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation
```

**macOS:**
```bash
brew install mysql
brew services start mysql
```

**Windows:**
Download and install from https://dev.mysql.com/downloads/installer/

### Step 2: Create Database and User

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE output_job_tracker;

# Create user (change password!)
CREATE USER 'outputjob_user'@'localhost' IDENTIFIED BY 'your_secure_password_here';

# Grant privileges
GRANT ALL PRIVILEGES ON output_job_tracker.* TO 'outputjob_user'@'localhost';
FLUSH PRIVILEGES;

# Exit MySQL
exit;
```

### Step 3: Run Database Schema

```bash
# Download the schema file or copy from artifacts
mysql -u outputjob_user -p output_job_tracker < schema.sql
```

Alternatively, run the SQL script directly in MySQL Workbench or any MySQL client.

---

## Backend Deployment

### Step 1: Clone/Download Project

```bash
# Create project directory
mkdir output-job-tracker
cd output-job-tracker

# Create Maven project structure
mkdir -p src/main/java/com/outputjob/tracker
mkdir -p src/main/resources
mkdir -p src/test/java
```

### Step 2: Create pom.xml

Copy the Maven dependencies artifact into the root directory as `pom.xml`.

### Step 3: Add All Java Files

Place all Java files in the correct package structure:
```
src/main/java/com/outputjob/tracker/
├── OutputJobTrackerApplication.java
├── entity/
│   ├── Customer.java
│   ├── Job.java
│   ├── JobExecution.java
│   ├── ServiceLevel.java
│   ├── StatusHistory.java
│   ├── JobStatus.java
│   └── FileFrequency.java
├── repository/
│   ├── CustomerRepository.java
│   ├── JobRepository.java
│   ├── JobExecutionRepository.java
│   ├── ServiceLevelRepository.java
│   └── StatusHistoryRepository.java
├── service/
│   ├── JobExecutionService.java
│   ├── EmailService.java
│   ├── ReportingService.java
│   ├── DailySummary.java
│   ├── WeeklyReport.java
│   ├── CustomerPerformanceReport.java
│   └── SLAComplianceReport.java
├── controller/
│   ├── CustomerController.java
│   ├── JobController.java
│   ├── JobExecutionController.java
│   └── ReportingController.java
├── dto/
│   └── StatusUpdateRequest.java
└── scheduler/
    └── NotificationScheduler.java
```

### Step 4: Configure application.properties

Create `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/output_job_tracker
spring.datasource.username=outputjob_user
spring.datasource.password=your_secure_password_here
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Email Configuration - Gmail Example
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true

# Scheduling
spring.task.scheduling.pool.size=5

# Logging
logging.level.com.outputjob.tracker=INFO
logging.level.org.springframework.mail=WARN
logging.file.name=logs/output-job-tracker.log
logging.file.max-size=10MB
logging.file.max-history=30

# CORS (adjust for your frontend URL)
spring.web.cors.allowed-origins=http://localhost:3000,https://yourdomain.com
spring.web.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
spring.web.cors.allowed-headers=*
```

### Step 5: Build the Application

```bash
# Build with Maven
mvn clean package -DskipTests

# The JAR file will be in target/tracker-1.0.0.jar
```

### Step 6: Run the Application

**Development:**
```bash
mvn spring-boot:run
```

**Production:**
```bash
java -jar target/tracker-1.0.0.jar
```

**As a service (Linux):**

Create `/etc/systemd/system/output-job-tracker.service`:
```ini
[Unit]
Description=Output Job Tracker
After=syslog.target network.target

[Service]
User=outputjob
ExecStart=/usr/bin/java -jar /opt/output-job-tracker/tracker-1.0.0.jar
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Enable and start:
```bash
sudo systemctl daemon-reload
sudo systemctl enable output-job-tracker
sudo systemctl start output-job-tracker
sudo systemctl status output-job-tracker
```

---

## Frontend Deployment

### Step 1: Create React Application

```bash
npx create-react-app output-job-tracker-ui
cd output-job-tracker-ui
npm install lucide-react
```

### Step 2: Replace App.js

Copy the React dashboard artifact content into `src/App.js`.

### Step 3: Update API URL

Edit `src/App.js` and update the API_BASE_URL:

**Development:**
```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

**Production:**
```javascript
const API_BASE_URL = 'https://api.yourdomain.com/api';
// or relative path if served from same domain
const API_BASE_URL = '/api';
```

### Step 4: Build for Production

```bash
npm run build
```

This creates an optimized production build in the `build/` directory.

### Step 5: Deploy Frontend

**Option A: Serve with Node.js**
```bash
npm install -g serve
serve -s build -p 3000
```

**Option B: Deploy to Nginx**
```bash
# Copy build files
sudo cp -r build/* /var/www/output-job-tracker/

# Configure Nginx (see below)
```

**Option C: Deploy to Apache**
```bash
sudo cp -r build/* /var/www/html/output-job-tracker/
```

---

## Production Configuration

### Nginx Configuration

Create `/etc/nginx/sites-available/output-job-tracker`:

```nginx
server {
    listen 80;
    server_name yourdomain.com;

    # Frontend
    location / {
        root /var/www/output-job-tracker;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # Backend API Proxy
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Increase upload size if needed
    client_max_body_size 50M;
}
```

Enable the site:
```bash
sudo ln -s /etc/nginx/sites-available/output-job-tracker /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### SSL Certificate (Let's Encrypt)

```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx

# Get certificate
sudo certbot --nginx -d yourdomain.com

# Auto-renewal is configured automatically
# Test renewal
sudo certbot renew --dry-run
```

### Firewall Configuration

```bash
# Allow HTTP and HTTPS
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# If running backend directly (not recommended for production)
sudo ufw allow 8080/tcp

# Enable firewall
sudo ufw enable
```

---

## Deployment Options

### Option 1: Docker Deployment

**Create Dockerfile for Backend:**
```dockerfile
FROM openjdk:11-jre-slim
WORKDIR /app
COPY target/tracker-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Create Dockerfile for Frontend:**
```dockerfile
FROM node:16 as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

**Create docker-compose.yml:**
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: output-job-db
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: output_job_tracker
      MYSQL_USER: outputjob_user
      MYSQL_PASSWORD: userpassword
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./schema.sql:/docker-entrypoint-initdb.d/schema.sql

  backend:
    build: ./backend
    container_name: output-job-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/output_job_tracker
      SPRING_DATASOURCE_USERNAME: outputjob_user
      SPRING_DATASOURCE_PASSWORD: userpassword
    depends_on:
      - mysql

  frontend:
    build: ./frontend
    container_name: output-job-frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

**Deploy with Docker:**
```bash
docker-compose up -d
```

### Option 2: AWS Deployment

**Backend (Elastic Beanstalk):**
```bash
# Install EB CLI
pip install awsebcli

# Initialize
eb init -p java-11 output-job-tracker

# Create environment
eb create production-env

# Deploy
eb deploy
```

**Frontend (S3 + CloudFront):**
```bash
# Build
npm run build

# Upload to S3
aws s3 sync build/ s3://your-bucket-name

# Invalidate CloudFront cache
aws cloudfront create-invalidation --distribution-id YOUR_DIST_ID --paths "/*"
```

### Option 3: Heroku Deployment

**Backend:**
```bash
# Create app
heroku create output-job-tracker-api

# Add MySQL addon
heroku addons:create jawsdb:kitefin

# Deploy
git push heroku main
```

**Frontend:**
```bash
heroku create output-job-tracker-ui
heroku buildpacks:set mars/create-react-app
git push heroku main
```

---

## Post-Deployment

### Step 1: Verify Installation

```bash
# Check backend health
curl http://localhost:8080/actuator/health

# Test API endpoints
curl http://localhost:8080/api/customers
curl http://localhost:8080/api/service-levels
```

### Step 2: Initial Data Setup

Access the frontend at http://yourdomain.com

1. Add initial customers
2. Create service levels (or verify default ones)
3. Create jobs
4. Generate initial job executions

### Step 3: Test Email Notifications

```bash
# Trigger a status update to test emails
curl -X POST http://localhost:8080/api/job-executions/1/update-status \
  -H "Content-Type: application/json" \
  -d '{"status":"COMPLETED","stage":"Final","notes":"Test notification"}'
```

### Step 4: Configure Scheduled Tasks

Verify scheduled tasks are running:
```bash
# Check logs for scheduled task execution
tail -f logs/output-job-tracker.log | grep "Scheduled"
```

---

## Monitoring & Maintenance

### Application Monitoring

**Enable Spring Boot Actuator endpoints:**

Add to `application.properties`:
```properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.show-details=always
```

**Access metrics:**
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`
- Info: `http://localhost:8080/actuator/info`

### Log Management

**Configure log rotation:**
```bash
# Create /etc/logrotate.d/output-job-tracker
/opt/output-job-tracker/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    notifempty
    create 0640 outputjob outputjob
    sharedscripts
}
```

### Database Backup

**Automated daily backups:**
```bash
# Create backup script
cat > /opt/scripts/backup-db.sh << 'EOF'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/opt/backups/mysql"
mkdir -p $BACKUP_DIR

mysqldump -u outputjob_user -p'password' output_job_tracker | \
  gzip > $BACKUP_DIR/output_job_tracker_$DATE.sql.gz

# Keep only last 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete
EOF

chmod +x /opt/scripts/backup-db.sh

# Add to crontab
crontab -e
# Add line: 0 2 * * * /opt/scripts/backup-db.sh
```

### Performance Tuning

**MySQL optimization:**
```sql
# Add indexes for better query performance
CREATE INDEX idx_execution_date_status ON job_executions(execution_date, status);
CREATE INDEX idx_job_customer_active ON jobs(customer_id, active);
```

**JVM tuning:**
```bash
java -Xms512m -Xmx2048m -XX:+UseG1GC -jar tracker-1.0.0.jar
```

---

## Troubleshooting

### Common Issues

**1. Database Connection Errors**
```bash
# Check MySQL is running
sudo systemctl status mysql

# Verify credentials
mysql -u outputjob_user -p output_job_tracker

# Check connection from backend
telnet localhost 3306
```

**2. Email Not Sending**
```bash
# Test SMTP connection
telnet smtp.gmail.com 587

# Check application logs
grep -i "mail" logs/output-job-tracker.log

# Verify Gmail app password is correct (not regular password)
```

**3. CORS Errors**
```bash
# Update application.properties
spring.web.cors.allowed-origins=http://your-frontend-url.com

# Or add @CrossOrigin to controllers
```

**4. 404 Errors on Refresh (React Router)**

Nginx configuration:
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

**5. Out of Memory**
```bash
# Increase JVM memory
java -Xmx2048m -jar tracker-1.0.0.jar

# Check memory usage
free -h
```

### Debug Mode

**Enable debug logging:**
```properties
logging.level.com.outputjob.tracker=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

### Health Checks

```bash
# Create health check script
cat > /opt/scripts/health-check.sh << 'EOF'
#!/bin/bash
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/health)
if [ $RESPONSE -ne 200 ]; then
    echo "Health check failed! Response: $RESPONSE"
    # Restart service or send alert
    sudo systemctl restart output-job-tracker
fi
EOF

# Run every 5 minutes
crontab -e
# Add: */5 * * * * /opt/scripts/health-check.sh
```

---

## Security Checklist

- [ ] Change all default passwords
- [ ] Use HTTPS with valid SSL certificate
- [ ] Configure firewall (UFW/iptables)
- [ ] Enable database user with minimal privileges
- [ ] Set secure CORS origins
- [ ] Enable rate limiting on API endpoints
- [ ] Keep all dependencies updated
- [ ] Configure database backups
- [ ] Set up log monitoring
- [ ] Use environment variables for secrets
- [ ] Enable Spring Security (if needed)
- [ ] Regular security audits

---

## Scaling Considerations

### Horizontal Scaling

**Load Balancer Configuration:**
```nginx
upstream backend {
    least_conn;
    server backend1:8080;
    server backend2:8080;
    server backend3:8080;
}

server {
    location /api/ {
        proxy_pass http://backend;
    }
}
```

### Database Optimization

- Enable MySQL query cache
- Add read replicas for reporting queries
- Use connection pooling
- Implement caching layer (Redis)

### CDN Integration

Serve static assets through CDN:
- CloudFlare
- AWS CloudFront
- Azure CDN

---

## Support & Maintenance

### Regular Maintenance Tasks

**Weekly:**
- Review error logs
- Check disk space
- Verify backups

**Monthly:**
- Update dependencies
- Security patches
- Performance review
- Clean old logs

**Quarterly:**
- Full system audit
- Disaster recovery test
- Capacity planning

---

## Additional Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- React Documentation: https://react.dev/
- MySQL Documentation: https://dev.mysql.com/doc/
- Nginx Documentation: https://nginx.org/en/docs/

---

## Quick Reference Commands

```bash
# Start backend
java -jar tracker-1.0.0.jar

# Start frontend dev
npm start

# Build frontend
npm run build

# Check backend logs
tail -f logs/output-job-tracker.log

# Restart service
sudo systemctl restart output-job-tracker

# Check database
mysql -u outputjob_user -p output_job_tracker

# Backup database
mysqldump -u outputjob_user -p output_job_tracker > backup.sql

# Test API
curl http://localhost:8080/api/customers
```

---

**Deployment Complete! 🎉**

For issues or questions, check the troubleshooting section or review application logs.