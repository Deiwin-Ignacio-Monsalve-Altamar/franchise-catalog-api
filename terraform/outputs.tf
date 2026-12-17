output "swagger_ui_url" {
  description = "URL de Swagger UI desplegada"
  value       = "http://${aws_instance.api_server.public_ip}/swagger-ui.html"
}

output "api_base_url" {
  description = "URL base for request cURL"
  value       = "http://${aws_instance.api_server.public_ip}/api/v1/franchises"
}

output "rds_endpoint" {
  description = "MySQL's Endpoint in RDS"
  value       = aws_db_instance.mysql.endpoint
}