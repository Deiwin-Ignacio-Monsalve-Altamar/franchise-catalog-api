variable "aws_region" {
  description = "Región de AWS"
  type        = string
  default     = "us-east-1"
}

variable "repo_url" {
  description = "URL HTTPS public about your GITHUB"
  type        = string
  default     = "https://github.com/Deiwin-Ignacio-Monsalve-Altamar/franchise-catalog-api.git"
}

variable "db_name" {
  description = "Name MySQL's databse"
  type        = string
  default     = "franchise_catalog"
}

variable "db_username" {
  description = "User MySQL'databse"
  type        = string
  default     = "admin"
}

variable "db_password" {
  description = "Password RDS(minimun 8 characters)"
  type        = string
  sensitive   = true
}
