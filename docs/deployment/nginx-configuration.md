# Nginx Configuration Guide

This guide covers setting up Nginx as a reverse proxy for the Drama Platform backend, including SSL/TLS configuration and SSE support.

## 1. Install Nginx

```bash
# Update package index
sudo apt update

# Install Nginx
sudo apt install -y nginx

# Enable Nginx to start on boot
sudo systemctl enable nginx

# Start Nginx
sudo systemctl start nginx

# Verify installation
nginx -v
# Expected: nginx version: nginx/x.x.x
```

## 2. Basic Configuration

### 2.1 Remove Default Site

```bash
# Remove default Nginx site
sudo rm /etc/nginx/sites-enabled/default
```

### 2.2 Create Drama Platform Configuration

Create `/etc/nginx/sites-available/drama-app.com`:

```nginx
# HTTP to HTTPS redirect
server {
    listen 80;
    listen [::]:80;
    server_name drama-app.com www.drama-app.com;
    
    # Redirect all HTTP traffic to HTTPS
    return 301 https://$server_name$request_uri;
}

# HTTPS server
server {
    listen 443 ssl http2;
    listen [::]:443 ssl http2;
    server_name drama-app.com www.drama-app.com;

    # SSL Certificate Configuration (configured in step 4)
    ssl_certificate /etc/letsencrypt/live/drama-app.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/drama-app.com/privkey.pem;
    
    # SSL Security Settings
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_prefer_server_ciphers on;
    ssl_ciphers ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 1d;
    ssl_session_tickets off;
    
    # HSTS (uncomment after confirming HTTPS works)
    # add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

    # Security Headers
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;

    # Logs
    access_log /var/log/nginx/drama-app.access.log;
    error_log /var/log/nginx/drama-app.error.log;

    # Gzip Compression
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_proxied any;
    gzip_types application/json application/javascript text/css text/plain text/xml;
    gzip_comp_level 6;

    # Backend Proxy - Main API
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_http_version 1.1;
        
        # Headers
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header X-Forwarded-Host $host;
        proxy_set_header X-Forwarded-Port $server_port;
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        
        # Buffer settings
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
        proxy_busy_buffers_size 8k;
    }

    # SSE Endpoint - Special configuration for streaming
    location ~ ^/api/.*/sse(/.*)?$ {
        proxy_pass http://127.0.0.1:8080;
        proxy_http_version 1.1;
        
        # SSE-specific headers
        proxy_set_header Connection '';
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Disable buffering for SSE (CRITICAL)
        proxy_buffering off;
        proxy_cache off;
        
        # Long timeout for SSE connections (24 hours)
        proxy_read_timeout 86400s;
        proxy_send_timeout 86400s;
        
        # Chunked transfer encoding
        proxy_set_header Transfer-Encoding '';
        chunked_transfer_encoding on;
        
        # HTTP/1.1 keep-alive
        proxy_set_header Connection '';
    }

    # Actuator Health Endpoint (restrict access)
    location /actuator/ {
        proxy_pass http://127.0.0.1:8080/actuator/;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        
        # Restrict to localhost only for security
        allow 127.0.0.1;
        deny all;
    }

    # Static files (for future web client)
    location /static/ {
        alias /var/www/drama-app/static/;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # Default location
    location / {
        return 404;
    }
}
```

## 3. SSE Configuration Details

### 3.1 Why Special SSE Configuration?

Server-Sent Events require special Nginx configuration because:

1. **Proxy Buffering**: Must be disabled to allow real-time streaming
2. **Timeout**: Must be long enough for long-lived connections
3. **HTTP Version**: Must use HTTP/1.1 for persistent connections

### 3.2 SSE Location Patterns

```nginx
# Match all SSE endpoints
location ~ ^/api/.*/sse(/.*)?$ {
    # SSE configuration
}

# Or be specific for each SSE endpoint
location /api/highlights/sse {
    proxy_pass http://127.0.0.1:8080/api/highlights/sse;
    proxy_buffering off;
    proxy_read_timeout 86400s;
}

location /api/branches/sse {
    proxy_pass http://127.0.0.1:8080/api/branches/sse;
    proxy_buffering off;
    proxy_read_timeout 86400s;
}
```

### 3.3 Testing SSE Through Nginx

```bash
# Test SSE connection
curl -N -H "Accept: text/event-stream" \
    https://drama-app.com/api/highlights/sse/series/1

# Expected: Stream of events
# data: {"id":1,"type":"conflict","title":"冲突点"...}
```

## 4. SSL Certificate with Let's Encrypt

### 4.1 Install Certbot

```bash
# Install Certbot
sudo apt install -y certbot python3-certbot-nginx

# Verify installation
certbot --version
```

### 4.2 Obtain SSL Certificate

```bash
# Obtain certificate (Nginx must be running)
sudo certbot --nginx -d drama-app.com -d www.drama-app.com

# Follow the prompts:
# 1. Enter email address for renewal notifications
# 2. Agree to Terms of Service
# 3. Choose to redirect HTTP to HTTPS (recommended)
```

### 4.3 Manual Certificate Installation

If automatic installation fails:

```bash
# Obtain certificate only (no auto-config)
sudo certbot certonly --nginx -d drama-app.com -d www.drama-app.com

# Certificates will be stored at:
# /etc/letsencrypt/live/drama-app.com/fullchain.pem
# /etc/letsencrypt/live/drama-app.com/privkey.pem
```

### 4.4 Auto-Renewal

```bash
# Test renewal
sudo certbot renew --dry-run

# Certbot sets up automatic renewal via systemd timer
# Check status
sudo systemctl status certbot.timer

# Manual renewal
sudo certbot renew
```

### 4.5 Post-Renewal Hook

Create `/etc/letsencrypt/renewal-hooks/post/nginx-reload.sh`:

```bash
#!/bin/bash
systemctl reload nginx
```

```bash
sudo chmod +x /etc/letsencrypt/renewal-hooks/post/nginx-reload.sh
```

## 5. Enable and Test Configuration

### 5.1 Enable Site

```bash
# Create symbolic link
sudo ln -s /etc/nginx/sites-available/drama-app.com /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Expected output:
# nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
# nginx: configuration file /etc/nginx/nginx.conf test is successful
```

### 5.2 Reload Nginx

```bash
# Reload configuration
sudo systemctl reload nginx

# Check status
sudo systemctl status nginx
```

### 5.3 Verify SSL

```bash
# Test SSL certificate
sudo certbot certificates

# Test HTTPS
curl -I https://drama-app.com

# Check SSL Labs grade (optional)
# Visit: https://www.ssllabs.com/ssltest/analyze.html?d=drama-app.com
```

## 6. Rate Limiting Configuration

### 6.1 Add Rate Limiting Zone

Add to `/etc/nginx/nginx.conf` in the `http` block:

```nginx
http {
    # ... existing config ...
    
    # Rate limiting for API
    limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;
    limit_req_zone $binary_remote_addr zone=sse_limit:10m rate=2r/s;
}
```

### 6.2 Apply Rate Limiting

Update location blocks:

```nginx
location /api/ {
    limit_req zone=api_limit burst=20 nodelay;
    # ... rest of config ...
}

location ~ ^/api/.*/sse(/.*)?$ {
    limit_req zone=sse_limit burst=5 nodelay;
    # ... rest of config ...
}
```

## 7. Logging Configuration

### 7.1 Custom Log Format

Add to `/etc/nginx/nginx.conf`:

```nginx
http {
    # ... existing config ...
    
    log_format drama_app_format 
        '$remote_addr - $remote_user [$time_local] '
        '"$request" $status $body_bytes_sent '
        '"$http_referer" "$http_user_agent" '
        'rt=$request_time uct="$upstream_connect_time" '
        'uht="$upstream_header_time" urt="$upstream_response_time"';
}
```

### 7.2 Log Rotation

Nginx logs are automatically rotated. Check configuration:

```bash
cat /etc/logrotate.d/nginx
```

## 8. Monitoring and Debugging

### 8.1 Check Access Logs

```bash
# View recent access logs
sudo tail -f /var/log/nginx/drama-app.access.log

# Count requests by status
sudo awk '{print $9}' /var/log/nginx/drama-app.access.log | sort | uniq -c | sort -rn
```

### 8.2 Check Error Logs

```bash
# View error logs
sudo tail -f /var/log/nginx/drama-app.error.log

# Check for specific errors
sudo grep -i "upstream" /var/log/nginx/drama-app.error.log
```

### 8.3 Test Backend Connectivity

```bash
# Test if backend is reachable
curl -v http://127.0.0.1:8080/actuator/health

# Test through Nginx (should redirect to HTTPS)
curl -v http://drama-app.com/api/series
```

## 9. Performance Tuning

### 9.1 Worker Processes

Edit `/etc/nginx/nginx.conf`:

```nginx
worker_processes auto;  # Auto-detect number of CPUs
worker_connections 1024;
multi_accept on;
```

### 9.2 Buffer Sizes

```nginx
http {
    client_body_buffer_size 16k;
    client_header_buffer_size 1k;
    client_max_body_size 8m;
    large_client_header_buffers 4 8k;
}
```

### 9.3 Keep-Alive

```nginx
http {
    keepalive_timeout 65;
    keepalive_requests 100;
}
```

## 10. Security Hardening

### 10.1 Hide Nginx Version

```nginx
http {
    server_tokens off;
}
```

### 10.2 Limit Request Methods

```nginx
location /api/ {
    limit_except GET POST PUT DELETE {
        deny all;
    }
    # ... rest of config ...
}
```

### 10.3 IP Whitelist for Admin Endpoints

```nginx
location /actuator/ {
    allow 10.0.0.0/8;     # Internal network
    allow 127.0.0.1;      # Localhost
    deny all;
    # ... rest of config ...
}
```

## 11. Troubleshooting

### 11.1 502 Bad Gateway

```bash
# Check if backend is running
sudo systemctl status drama-platform

# Check Nginx error logs
sudo tail -f /var/log/nginx/drama-app.error.log
```

### 11.2 504 Gateway Timeout

Increase timeouts:

```nginx
proxy_connect_timeout 300s;
proxy_send_timeout 300s;
proxy_read_timeout 300s;
```

### 11.3 SSE Not Working

```bash
# Verify proxy_buffering is off
sudo nginx -T | grep -A 20 "location.*sse"

# Check for buffering headers in response
curl -v https://drama-app.com/api/highlights/sse/series/1
```

## 12. Complete Configuration Checklist

- [ ] Nginx installed and running
- [ ] SSL certificate obtained and configured
- [ ] HTTP to HTTPS redirect working
- [ ] Backend proxy configured
- [ ] SSE endpoint configured with proper buffering settings
- [ ] Security headers added
- [ ] Rate limiting configured
- [ ] Logging configured
- [ ] Configuration tested with `nginx -t`
- [ ] SSL auto-renewal configured

## 13. Next Steps

- Test API endpoints through Nginx
- Configure Android app to use production URL
- Set up monitoring for Nginx
