# Citi Financial Planning Tools - Test Automation Framework

A production-grade, MCP-driven test automation mono-repo for Citi's public Financial Planning Tools.

## Architecture

- **Java 21** with Maven build system
- **Cucumber BDD** with TestNG for parallel execution
- **Playwright for Java** for UI automation with strict Page Object Model
- **Rest Assured** for API testing capabilities
- **Allure Reports** for comprehensive test reporting
- **Docker** containerization for test runner and MCP server
- **AWS ECS Fargate** for distributed test execution
- **GitHub Actions** for CI/CD pipeline
- **MCP Server** exposing test operations as tools

## Modules

- `framework-core/` - Shared libraries, configuration, environment management, reporting, retry logic, test data loader
- `framework-ui/` - Playwright Java implementation with strict POM, components, waits, visual locators
- `framework-api/` - Rest Assured client with schema validators for future API testing
- `tests-bdd/` - Cucumber features & step definitions with TestNG runner for parallel execution
- `mcp-server/` - Spring Boot + Spring AI MCP server exposing test operations as tools
- `infra/` - Dockerfiles, Terraform for ECS Fargate, GitHub Actions workflows
- `docs/` - User guide with setup instructions and architecture diagrams

## Quick Start

```bash
# Local execution
mvn -q -DHEADLESS=true -DTAGS='@smoke' -Pverify test

# MCP server usage
# Build and start mcp-server, then call run_all(tags='@happy')

# ECS distributed execution
# terraform apply, then GitHub Action "Run Distributed Tests"
```

## Target Calculators

Testing 10 happy-path scenarios across Citi's public financial planning tools:
- Retirement Calculator
- Social Security Calculator  
- Protected Income/Annuity Calculator
- Long-Term Care Calculator
- Emergency Fund Calculator
- Purchase Goal Calculator
- Experience/Goal Calculator
- Navigation flows
- Disclaimer verification
- Form validation

## Key Features

- **Zero Flake Policy**: Explicit waits only, no hard sleeps
- **Accessibility Testing**: axe-core integration for WCAG compliance
- **Swappable Clients**: UI/API implementation via Strategy pattern
- **Parallel Execution**: TestNG scenarios with ECS task sharding
- **MCP Integration**: Test operations exposed as AI-consumable tools
- **Defensive Testing**: Robust locators, comprehensive error handling

## Compliance

- Respects site terms of service
- Public pages only, no personal data entry
- Low QPS with User-Agent: QE-Automation
- Educational calculator testing focused on UI/UX validation
