# VULNERABILITY: No provider version constraints
provider "aws" {
  region = "us-east-1"
  # VULNERABILITY: Hardcoded AWS credentials
  access_key = "AKIAIOSFODNN7EXAMPLE"
  secret_key = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY"
}

# VULNERABILITY: S3 bucket with public access
resource "aws_s3_bucket" "banking_data" {
  bucket = "banking-customer-data-prod"
  
  # VULNERABILITY: Public read access to sensitive data
  acl = "public-read"
  
  versioning {
    enabled = false
  }
  
  # COMPLIANCE ISSUE: No encryption at rest
  server_side_encryption_configuration {
    rule {
      apply_server_side_encryption_by_default {
        sse_algorithm = "AES256"
      }
    }
  }
}

# VULNERABILITY: RDS instance with weak security
resource "aws_db_instance" "banking_db" {
  identifier = "banking-production-db"
  engine     = "mysql"
  engine_version = "5.7"  # VULNERABILITY: Outdated MySQL version
  
  allocated_storage = 100
  instance_class    = "db.t3.micro"
  
  # VULNERABILITY: Hardcoded database credentials
  name     = "banking_production"
  username = "root"
  password = "BankAdmin2024!@#$"
  
  # VULNERABILITY: Database accessible from internet
  publicly_accessible = true
  
  # VULNERABILITY: No encryption
  storage_encrypted = false
  
  # VULNERABILITY: Backup retention too short for compliance
  backup_retention_period = 1
  
  # VULNERABILITY: No deletion protection
  deletion_protection = false
  
  # COMPLIANCE ISSUE: No audit logging
  enabled_cloudwatch_logs_exports = []
  
  # VULNERABILITY: Default security group (too permissive)
  vpc_security_group_ids = [aws_security_group.default.id]
}

# VULNERABILITY: Overly permissive security group
resource "aws_security_group" "default" {
  name = "banking-sg"
  
  # VULNERABILITY: Allow all inbound traffic
  ingress {
    from_port   = 0
    to_port     = 65535
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }
  
  # VULNERABILITY: Allow all outbound traffic
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}