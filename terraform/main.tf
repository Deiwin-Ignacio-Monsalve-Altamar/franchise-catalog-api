terraform {
  required_version = ">= 1.5.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

data "aws_vpc" "default" {
  default = true
}

data "aws_ami" "al2023" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-2023.*-x86_64"]
  }
}

# Security Group for EC2 (HTTP 80 and SSH 22)
resource "aws_security_group" "ec2_sg" {
  name        = "franchise-ec2-tf-sg"
  description = "Allow HTTP and SSH for API"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "HTTP API and Swagger UI"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "SSH"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

# Security Group for RDS (port 3306 open only to EC2)
resource "aws_security_group" "rds_sg" {
  name        = "franchise-rds-tf-sg"
  description = "Allow MySQL only from EC2"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description     = "MySQL from EC2"
    from_port       = 3306
    to_port         = 3306
    protocol        = "tcp"
    security_groups = [aws_security_group.ec2_sg.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

# RDS MySQL's Data base
resource "aws_db_instance" "mysql" {
  identifier             = "franchise-catalog-tf-db"
  engine                 = "mysql"
  engine_version         = "8.0"
  instance_class         = "db.t4g.micro"
  allocated_storage      = 20
  storage_type           = "gp2"
  db_name                = var.db_name
  username               = var.db_username
  password               = var.db_password
  vpc_security_group_ids = [aws_security_group.rds_sg.id]
  publicly_accessible    = false
  skip_final_snapshot    = true
}

# Instance EC2 that deploy Docker
resource "aws_instance" "api_server" {
  ami                         = data.aws_ami.al2023.id
  instance_type               = "t3.micro"
  vpc_security_group_ids      = [aws_security_group.ec2_sg.id]
  associate_public_ip_address = true

  user_data = templatefile("${path.module}/user_data.sh", {
    repo_url    = var.repo_url
    db_endpoint = aws_db_instance.mysql.endpoint
    db_name     = var.db_name
    db_username = var.db_username
    db_password = var.db_password
  })

  depends_on = [aws_db_instance.mysql]

  tags = {
    Name = "franchise-catalog-api-tf"
  }
}
