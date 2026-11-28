terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = "ap-south-1"
}

# Security group for Medicure Kubernetes servers
resource "aws_security_group" "medicure_k8s_sg" {
  name        = "medicure-k8s-sg"
  description = "Security group for Medicure Kubernetes cluster"
  vpc_id      = "vpc-05f045fe80e4596d7"

  # SSH access from Jenkins only
  ingress {
    description = "SSH from Jenkins"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["172.31.3.210/32"]
  }

  # Kubernetes API access from Jenkins
  ingress {
    description = "Kubernetes API from Jenkins"
    from_port   = 6443
    to_port     = 6443
    protocol    = "tcp"
    cidr_blocks = ["172.31.3.210/32"]
  }

  # NodePort access from Jenkins
  ingress {
    description = "NodePort from Jenkins"
    from_port   = 30000
    to_port     = 32767
    protocol    = "tcp"
    cidr_blocks = ["172.31.3.210/32"]
  }

  # Communication between Kubernetes nodes
  ingress {
    description = "Internal Kubernetes communication"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    self        = true
  }

  # Outbound internet access
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name        = "medicure-k8s-sg"
    Project     = "Medicure"
    Environment = "DevOps"
  }
}

# Kubernetes Control Plane
resource "aws_instance" "medicure_master" {
  ami                         = "ami-032eca770b5d15e72"
  instance_type               = "m7i-flex.large"
  key_name                    = "medicure-terraform-key"
  subnet_id                   = "subnet-063fb11ef4be5e495"
  vpc_security_group_ids      = [aws_security_group.medicure_k8s_sg.id]
  associate_public_ip_address = true

  root_block_device {
    volume_size = 30
    volume_type = "gp3"
  }

  metadata_options {
    http_tokens = "required"
  }

  tags = {
    Name    = "Medicure-K8s-Master"
    Project = "Medicure"
    Role    = "ControlPlane"
  }
}

# Kubernetes Worker
resource "aws_instance" "medicure_worker" {
  ami                         = "ami-032eca770b5d15e72"
  instance_type               = "m7i-flex.large"
  key_name                    = "medicure-terraform-key"
  subnet_id                   = "subnet-0f68e8745421d5570"
  vpc_security_group_ids      = [aws_security_group.medicure_k8s_sg.id]
  associate_public_ip_address = true

  root_block_device {
    volume_size = 30
    volume_type = "gp3"
  }

  metadata_options {
    http_tokens = "required"
  }

  tags = {
    Name    = "Medicure-K8s-Worker"
    Project = "Medicure"
    Role    = "Worker"
  }
}

output "master_private_ip" {
  value = aws_instance.medicure_master.private_ip
}

output "master_public_ip" {
  value = aws_instance.medicure_master.public_ip
}

output "worker_private_ip" {
  value = aws_instance.medicure_worker.private_ip
}

output "worker_public_ip" {
  value = aws_instance.medicure_worker.public_ip
}
