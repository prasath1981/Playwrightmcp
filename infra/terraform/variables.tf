variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "us-east-1"
}

variable "project_name" {
  description = "Name of the project"
  type        = string
  default     = "citi-financial-planning-automation"
}

variable "test_runner_cpu" {
  description = "CPU units for test runner task (1024 = 1 vCPU)"
  type        = number
  default     = 2048
}

variable "test_runner_memory" {
  description = "Memory for test runner task in MB"
  type        = number
  default     = 4096
}

variable "mcp_server_cpu" {
  description = "CPU units for MCP server task (1024 = 1 vCPU)"
  type        = number
  default     = 1024
}

variable "mcp_server_memory" {
  description = "Memory for MCP server task in MB"
  type        = number
  default     = 2048
}

variable "parallelism" {
  description = "Number of parallel test threads"
  type        = number
  default     = 4
}

variable "shard_count" {
  description = "Number of test shards for distributed execution"
  type        = number
  default     = 1
}
