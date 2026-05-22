# Tencent Cloud Lighthouse Server Setup Guide

This guide provides step-by-step instructions for setting up a Tencent Cloud Lighthouse server for the Drama Interactive Platform.

## 1. Create Lighthouse Instance

### 1.1 Instance Configuration

1. Log in to [Tencent Cloud Console](https://console.cloud.tencent.com/)
2. Navigate to **Lighthouse** > **Instances**
3. Click **Create Instance**
4. Select the following configuration:
   - **Region**: Choose based on your target users (e.g., Guangzhou for China)
   - **Image**: Ubuntu 22.04 LTS
   - **Package**: 2 vCPU, 4GB RAM, 80GB SSD (minimum recommended)
   - **Instance Name**: drama-platform-server

### 1.2 Security Group Configuration

Configure the following inbound rules:

| Port | Protocol | Source | Description |
|------|----------|--------|-------------|
| 22 | TCP | 0.0.0.0/0 (or your IP) | SSH |
| 80 | TCP | 0.0.0.0/0 | HTTP |
| 443 | TCP | 0.0.0.0/0 | HTTPS |
| 8080 | TCP | 127.0.0.1 only | Backend API |

### 1.3 Connect to Server

```bash
# Connect via SSH
ssh ubuntu@<your-server-ip>

# Or using the root user
ssh root@<your-server-ip>
```

## 2. Install JDK 17

```bash
# Update package index
sudo apt update

# Install OpenJDK 17
sudo apt install -y openjdk-17-jdk

# Verify installation
java -version
# Expected output: openjdk version "17.x.x"

# Set JAVA_HOME environment variable
echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64' | sudo tee -a /etc/profile
echo 'export PATH=$JAVA_HOME/bin:$PATH' | sudo tee -a /etc/profile
source /etc/profile
```

## 3. Install MySQL 8.0

### 3.1 Install MySQL Server

```bash
# Install MySQL 8.0
sudo apt install -y mysql-server

# Start MySQL service
sudo systemctl start mysql
sudo systemctl enable mysql

# Check status
sudo systemctl status mysql
```

### 3.2 Secure MySQL Installation

```bash
# Run security script
sudo mysql_secure_installation

# Follow prompts:
# - Set root password (use strong password)
# - Remove anonymous users: Y
# - Disallow root login remotely: Y
# - Remove test database: Y
# - Reload privilege tables: Y
```

### 3.3 Create Application Database and User

```bash
# Login to MySQL
sudo mysql -u root -p

# Execute the following SQL commands
CREATE DATABASE drama_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'drama_user'@'localhost' IDENTIFIED BY 'your_strong_password';

GRANT ALL PRIVILEGES ON drama_platform.* TO 'drama_user'@'localhost';

FLUSH PRIVILEGES;

EXIT;
```

### 3.4 MySQL Configuration for Performance

Edit `/etc/mysql/mysql.conf.d/mysqld.cnf`:

```ini
[mysqld]
# Basic settings
bind-address = 127.0.0.1
port = 3306

# Character set
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# Performance tuning (adjust based on your server specs)
innodb_buffer_pool_size = 1G
innodb_log_file_size = 256M
innodb_flush_log_at_trx_commit = 2
innodb_flush_method = O_DIRECT

# Connection settings
max_connections = 200
max_connect_errors = 100

# Query cache (disabled in MySQL 8.0 by default, but good to note)
# query_cache_type = 0
# query_cache_size = 0
```

Restart MySQL after configuration:

```bash
sudo systemctl restart mysql
```

## 4. Install Redis

### 4.1 Install Redis Server

```bash
# Install Redis
sudo apt install -y redis-server

# Enable Redis to start on boot
sudo systemctl enable redis-server
```

### 4.2 Configure Redis

Edit `/etc/redis/redis.conf`:

```ini
# Bind to localhost only for security
bind 127.0.0.1

# Set password (uncomment and set)
requirepass your_redis_password

# Memory management
maxmemory 256mb
maxmemory-policy allkeys-lru

# Persistence
appendonly yes
appendfsync everysec

# Disable dangerous commands
rename-command FLUSHDB ""
rename-command FLUSHALL ""
rename-command DEBUG ""
```

### 4.3 Start Redis

```bash
sudo systemctl restart redis-server
sudo systemctl status redis-server
```

### 4.4 Verify Redis Connection

```bash
# Test connection
redis-cli -a your_redis_password ping
# Expected output: PONG
```

## 5. TencentDB MySQL (Alternative Option)

If you prefer a managed database solution:

### 5.1 Create TencentDB Instance

1. Navigate to **TencentDB** > **MySQL**
2. Click **Create Instance**
3. Select:
   - **Region**: Same as your Lighthouse instance
   - **Version**: MySQL 8.0
   - **Architecture**: High Availability (recommended for production)
   - **Spec**: 2 vCPU, 4GB RAM minimum
4. Set root password
5. Create the instance

### 5.2 Configure Security Group

Add inbound rule:
- Port: 3306
- Source: Lighthouse instance's private IP

### 5.3 Create Database and User

```sql
CREATE DATABASE drama_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'drama_user'@'%' IDENTIFIED BY 'your_strong_password';
GRANT ALL PRIVILEGES ON drama_platform.* TO 'drama_user'@'%';
FLUSH PRIVILEGES;
```

## 6. Tencent Cloud COS (Object Storage)

### 6.1 Create COS Bucket

1. Navigate to **Object Storage** > **Bucket List**
2. Click **Create Bucket**
3. Configure:
   - **Name**: drama-platform-videos
   - **Region**: Same as your Lighthouse instance
   - **Access Permission**: Private read/write
4. Click **OK** to create

### 6.2 Configure CORS (for video playback)

Add CORS rule:
- **Origin**: `https://drama-app.com` or `*` for development
- **Operation**: GET, HEAD
- **Allow Headers**: `*`
- **Expose Headers**: `ETag`, `Content-Length`, `Content-Type`
- **Max Age**: 3600

### 6.3 Upload Sample Videos

Using the console:
1. Navigate to your bucket
2. Click **Upload Files**
3. Create folder structure: `videos/series-1/`
4. Upload sample MP4 files:
   - `episode-1.mp4`
   - `episode-2.mp4`
   - `episode-3.mp4`

Using COSCMD (CLI tool):

```bash
# Install COSCMD
pip install coscmd

# Configure credentials
coscmd config -a <SecretId> -s <SecretKey> -b drama-platform-videos-<appid>

# Upload files
coscmd upload -r ./local-videos/ videos/

# Get CDN URL for uploaded files
# https://drama-platform-videos-<appid>.cos.<region>.myqcloud.com/videos/series-1/episode-1.mp4
```

### 6.4 Enable CDN Acceleration (Optional)

1. Navigate to **CDN** > **Domain Management**
2. Add acceleration domain: `cdn.drama-app.com`
3. Origin type: COS bucket
4. Configure caching rules:
   - Video files: Cache for 7 days
   - Other files: Cache for 1 day

## 7. Verify Installation

Run the following commands to verify all services:

```bash
# Check Java
java -version

# Check MySQL
sudo systemctl status mysql
mysql -u drama_user -p -e "SELECT VERSION();"

# Check Redis
sudo systemctl status redis-server
redis-cli -a your_redis_password ping

# Check ports
sudo netstat -tlnp | grep -E '3306|6379|8080'
```

## 8. Next Steps

After completing this setup:
1. Proceed to [Backend Deployment Guide](./backend-deployment-guide.md)
2. Configure Nginx reverse proxy
3. Set up SSL certificates

## Troubleshooting

### MySQL Connection Issues

```bash
# Check MySQL error log
sudo tail -f /var/log/mysql/error.log

# Verify MySQL is listening
sudo netstat -tlnp | grep 3306
```

### Redis Connection Issues

```bash
# Check Redis log
sudo tail -f /var/log/redis/redis-server.log

# Test connection
redis-cli -a your_redis_password INFO
```

### Firewall Issues

```bash
# Check UFW status
sudo ufw status

# Allow necessary ports
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 22/tcp
```
