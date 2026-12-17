#!/bin/bash
set -e

# Install Git and Docker
dnf update -y
dnf install -y git docker
systemctl enable --now docker
usermod -aG docker ec2-user

# Configure 2 GB of swap to avoid running out of RAM when compiling on t3.micro
dd if=/dev/zero of=/swapfile bs=128M count=16
chmod 600 /swapfile
mkswap /swapfile
swapon /swapfile

# Clone repository and build Docker image
cd /home/ec2-user
git clone -b main "${repo_url}" app
cd app
docker build -t franchise-catalog-api:1.0.0 .

# Detect public IP and start the container connected to RDS
EC2_IP=$(curl -s http://checkip.amazonaws.com)

docker run -d \
  --name franchise-api \
  --restart unless-stopped \
  -p 80:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://${db_endpoint}/${db_name}" \
  -e SPRING_DATASOURCE_USERNAME="${db_username}" \
  -e SPRING_DATASOURCE_PASSWORD="${db_password}" \
  -e APP_OPENAPI_SERVER_URL="http://$EC2_IP" \
  franchise-catalog-api:1.0.0
