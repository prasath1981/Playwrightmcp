output "ecr_test_runner_repository_url" {
  description = "URL of the ECR repository for test runner"
  value       = aws_ecr_repository.test_runner.repository_url
}

output "ecr_mcp_server_repository_url" {
  description = "URL of the ECR repository for MCP server"
  value       = aws_ecr_repository.mcp_server.repository_url
}

output "ecs_cluster_name" {
  description = "Name of the ECS cluster"
  value       = aws_ecs_cluster.main.name
}

output "ecs_cluster_arn" {
  description = "ARN of the ECS cluster"
  value       = aws_ecs_cluster.main.arn
}

output "test_runner_task_definition_arn" {
  description = "ARN of the test runner task definition"
  value       = aws_ecs_task_definition.test_runner.arn
}

output "mcp_server_task_definition_arn" {
  description = "ARN of the MCP server task definition"
  value       = aws_ecs_task_definition.mcp_server.arn
}

output "mcp_server_service_name" {
  description = "Name of the MCP server ECS service"
  value       = aws_ecs_service.mcp_server.name
}

output "cloudwatch_log_group_name" {
  description = "Name of the CloudWatch log group"
  value       = aws_cloudwatch_log_group.ecs.name
}
