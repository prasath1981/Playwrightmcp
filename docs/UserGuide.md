# Citi Financial Planning Tools - Test Automation User Guide

## Overview

This is a production-grade, MCP-driven test automation mono-repo for Citi's public Financial Planning Tools. The framework supports both UI testing (via Playwright) and future API testing (via Rest Assured) with a swappable client architecture.

## Architecture

```mermaid
graph TB
    A[BDD Tests] --> B[PlanningToolsClient Interface]
    B --> C[UiPlanningToolsClient]
    B --> D[ApiPlanningToolsClient]
    C --> E[Playwright + Page Objects]
    D --> F[Rest Assured + Schema Validation]
    
    G[MCP Server] --> H[TestNG Runner]
    H --> A
    
    I[GitHub Actions] --> J[ECS Fargate]
    J --> K[Docker Containers]
    K --> L[Test Shards]
```

### Module Structure

- **framework-core**: Shared libraries, configuration, environment management, reporting, retry logic
- **framework-ui**: Playwright Java implementation with strict POM, components, waits, visual locators
- **framework-api**: Rest Assured client with schema validators for future API testing
- **tests-bdd**: Cucumber features and step definitions with TestNG runner for parallel execution
- **mcp-server**: Spring Boot + Spring AI MCP server exposing test operations as tools
- **infra**: Docker files, Terraform for ECS Fargate, GitHub Actions workflows
- **docs**: This user guide and documentation

## Prerequisites

- **JDK 21** (required)
- **Maven 3.8+** (required)
- **Docker** (for containerization)
- **AWS CLI** (for ECS deployment)
- **Terraform** (for infrastructure)
- **Node.js** (only for Playwright browser installation)

## Local Setup

### 1. Clone and Build

```bash
git clone <repository-url>
cd citi-financial-planning-automation
mvn clean compile
```

### 2. Install Playwright Browsers

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install --with-deps chromium" -f framework-ui/pom.xml
```

### 3. Configuration

Create `config.properties` in the root directory:

```properties
BASE_URL=https://www.citi.com/invest/financial-planning-tools/home
HEADLESS=true
RETRIES=2
PARALLELISM=4
TAGS=@smoke
REPORT_DIR=target/allure-results
TIMEOUT_SECONDS=30
CLIENT_TYPE=ui
USER_AGENT=QE-Automation
```

Or use environment variables:
```bash
export BASE_URL=https://www.citi.com/invest/financial-planning-tools/home
export HEADLESS=true
export CLIENT_TYPE=ui
```

## Running Tests

### Local Execution

#### Run all smoke tests (headless)
```bash
mvn -q -DHEADLESS=true -DTAGS='@smoke' -Pverify test
```

#### Run specific feature
```bash
mvn test -Dtest=TestRunner -Dcucumber.features=src/test/resources/features/retirement_calculator.feature
```

#### Run with specific tags
```bash
mvn test -Dtest=TestRunner -Dcucumber.filter.tags="@retirement and @happy"
```

#### Run in headed mode (for debugging)
```bash
mvn test -Dtest=TestRunner -DHEADLESS=false -DTAGS='@smoke'
```

#### Run with API client (future)
```bash
mvn test -Dtest=TestRunner -DCLIENT_TYPE=api -DTAGS='@smoke'
```

### Parallel Execution

Tests run in parallel by default using TestNG. Configure parallelism:

```bash
mvn test -Dtest=TestRunner -DPARALLELISM=8 -DTAGS='@happy'
```

### Sharded Execution

For distributed testing:

```bash
# Shard 1 of 4
mvn test -Dtest=TestRunner -DSHARD_INDEX=1 -DSHARD_TOTAL=4 -DTAGS='@happy'

# Shard 2 of 4
mvn test -Dtest=TestRunner -DSHARD_INDEX=2 -DSHARD_TOTAL=4 -DTAGS='@happy'
```

## Available Test Scenarios

### Calculator Tests
- **@retirement**: Retirement calculator scenarios
- **@social-security**: Social Security benefit estimation
- **@protected-income**: Protected income/annuity calculations
- **@long-term-care**: Long-term care cost estimation
- **@emergency-fund**: Emergency fund planning
- **@purchase-goal**: Purchase goal timeline calculation
- **@experience-goal**: Experience/goal planning

### System Tests
- **@navigation**: Navigation flow between calculators
- **@disclaimer**: Disclaimer verification
- **@validation**: Form validation testing

### Tag Combinations
- **@happy**: All happy-path scenarios
- **@smoke**: Critical smoke tests
- **@happy and @retirement**: Retirement happy-path tests only

## MCP Server Usage

### Starting the MCP Server

```bash
# Start MCP server
mvn spring-boot:run -f mcp-server/pom.xml

# Or with Docker
docker build -f infra/docker/Dockerfile.mcp -t mcp-server .
docker run -p 8080:8080 mcp-server
```

### Available MCP Tools

#### 1. List Tests
```bash
curl http://localhost:8080/mcp/tools/list_tests
```

Returns:
```json
{
  "success": true,
  "features": ["retirement_calculator.feature", "social_security_calculator.feature", ...],
  "totalFeatures": 10,
  "availableTags": ["@happy", "@smoke", "@retirement", ...]
}
```

#### 2. Run All Tests
```bash
curl -X POST "http://localhost:8080/mcp/tools/run_all?tags=@smoke"
```

#### 3. Run Specific Feature
```bash
curl -X POST "http://localhost:8080/mcp/tools/run_feature?path=retirement_calculator.feature"
```

#### 4. Run Specific Scenario
```bash
curl -X POST "http://localhost:8080/mcp/tools/run_scenario?name=Retirement basic projection"
```

#### 5. Debug Last Failure
```bash
curl http://localhost:8080/mcp/tools/debug_last_failure
```

#### 6. Open Report
```bash
curl http://localhost:8080/mcp/tools/open_report
```

#### 7. Take Page Screenshot
```bash
curl -X POST "http://localhost:8080/mcp/tools/open_page_screenshot?url=https://www.citi.com/invest/financial-planning-tools/home"
```

#### 8. Check Accessibility
```bash
curl -X POST "http://localhost:8080/mcp/tools/get_accessibility_violations?url=https://www.citi.com/invest/financial-planning-tools/home"
```

## Reports

### Allure Reports

Generate and view Allure reports:

```bash
# Generate report
mvn allure:report

# Serve report (opens browser)
mvn allure:serve

# Or manually
allure serve target/allure-results
```

### Cucumber Reports

Cucumber HTML reports are generated automatically in `target/cucumber-reports/`.

### Screenshots and Traces

- Screenshots are captured on test failures
- Playwright traces are attached to Allure reports
- All artifacts are uploaded in CI/CD pipeline

## Adding a New Calculator

### 1. Create Feature File

Create `tests-bdd/src/test/resources/features/new_calculator.feature`:

```gherkin
@happy @smoke @new-calculator
Feature: New Calculator
  As a user planning finances
  I want to use the new calculator
  So that I can estimate my financial needs

  Background:
    Given I am on the Financial Planning Tools homepage
    And the page loads successfully

  @new-calculator-basic
  Scenario: New calculator basic calculation
    Given I open the New Calculator
    When I enter valid input data
    Then I see calculation results
    And the result contains non-empty values
    And accessibility violations are not critical
```

### 2. Add Input Class

Add to `PlanningToolsClient.java`:

```java
public static class NewCalculatorInput {
    private final String inputField1;
    private final double inputField2;
    
    public NewCalculatorInput(String inputField1, double inputField2) {
        this.inputField1 = inputField1;
        this.inputField2 = inputField2;
    }
    
    // getters...
}
```

### 3. Add Method to Client Interface

```java
CalculationResult calculateNewCalculator(NewCalculatorInput input);
```

### 4. Implement in UI Client

Add navigation and calculation logic to `UiPlanningToolsClient.java`.

### 5. Add Step Definitions

Create step definitions in `CalculatorSteps.java`:

```java
@Given("I open the New Calculator")
public void i_open_the_new_calculator() {
    // implementation
}

@When("I enter valid input data")
public void i_enter_valid_input_data() {
    // implementation
}
```

### 6. Update Homepage Navigation

Add navigation method to `FinancialPlanningHomePage.java`.

## Debugging

### Local Debugging

1. **Run in headed mode**: Set `HEADLESS=false`
2. **Add breakpoints**: Use your IDE's debugging features
3. **View screenshots**: Check `target/screenshots/` directory
4. **Check logs**: Review console output and log files

### Playwright Debugging

```bash
# Run with Playwright inspector
mvn test -Dtest=TestRunner -DHEADLESS=false -DPWDEBUG=1

# View trace files
playwright show-trace target/traces/trace.zip
```

### Allure Debugging

1. **View test timeline**: Check Allure timeline view
2. **Check attachments**: Screenshots, traces, and logs
3. **Review step details**: Detailed step execution information

## CI/CD Pipeline

### GitHub Actions Workflows

#### 1. CI Pipeline (`.github/workflows/ci.yml`)
- Runs on every push and PR
- Executes tests in 4 parallel shards
- Builds and pushes Docker images
- Deploys to ECS on main branch

#### 2. Distributed Tests (`.github/workflows/distributed-tests.yml`)
- Manual trigger workflow
- Configurable shard count and tags
- Runs tests on ECS Fargate

### Required Secrets

Set these in GitHub repository secrets:

```
AWS_ACCESS_KEY_ID=<your-aws-access-key>
AWS_SECRET_ACCESS_KEY=<your-aws-secret-key>
AWS_ACCOUNT_ID=<your-aws-account-id>
```

## ECS Deployment

### Infrastructure Setup

```bash
cd infra/terraform
terraform init
terraform plan
terraform apply
```

### Manual Deployment

```bash
# Build and push images
docker build -f infra/docker/Dockerfile.runner -t test-runner .
docker build -f infra/docker/Dockerfile.mcp -t mcp-server .

# Tag and push to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com
docker tag test-runner:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/citi-financial-planning-automation-test-runner:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/citi-financial-planning-automation-test-runner:latest
```

### Running Distributed Tests

```bash
# Via GitHub Actions
gh workflow run distributed-tests.yml -f shard_count=8 -f tags="@happy"

# Via AWS CLI
aws ecs run-task \
  --cluster citi-financial-planning-automation-cluster \
  --task-definition citi-financial-planning-automation-test-runner \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxx],securityGroups=[sg-xxx],assignPublicIp=ENABLED}"
```

## Switching to API Client

When API endpoints become available:

### 1. Update Configuration

```bash
export CLIENT_TYPE=api
# or
mvn test -Dtest=TestRunner -DCLIENT_TYPE=api
```

### 2. Implement API Endpoints

Update `ApiPlanningToolsClient.java` with actual API endpoints:

```java
@Override
public CalculationResult calculateRetirement(RetirementInput input) {
    Response response = RestAssured.given()
        .body(input)
        .post("/api/retirement/calculate");
    
    // Process response...
}
```

### 3. Add Schema Validation

```java
response.then()
    .assertThat()
    .body(matchesJsonSchemaInClasspath("schemas/retirement-response.json"));
```

### 4. Update Feature Files (if needed)

Gherkin scenarios remain the same - only the implementation changes.

## Performance and Scaling

### Cost Optimization

- **ECS Fargate**: Pay only for running tasks
- **Spot instances**: Use for non-critical test runs
- **Auto-scaling**: Scale based on test queue length

### Concurrency Settings

```bash
# Local parallelism
export PARALLELISM=8

# ECS task sizing
terraform apply -var="test_runner_cpu=4096" -var="test_runner_memory=8192"

# Shard distribution
gh workflow run distributed-tests.yml -f shard_count=16
```

### Monitoring

- **CloudWatch Logs**: ECS task logs
- **Allure Reports**: Test execution metrics
- **ECS Metrics**: Task performance monitoring

## Governance

### Coding Standards

- **Java 21** features and best practices
- **Page Object Model** with composition over inheritance
- **Explicit waits** only - no hard sleeps
- **Defensive locators** using roles and labels
- **Comprehensive logging** with Allure steps

### Review Process

1. **Automated checks**: Lint, format, compile
2. **Test execution**: All scenarios must pass
3. **Code review**: Focus on maintainability
4. **Accessibility**: No critical violations
5. **Performance**: Reasonable execution times

### Safe Testing Guidelines

- **Public pages only**: No personal data entry
- **Low QPS**: Respect Citi's servers
- **User-Agent**: Always use "QE-Automation"
- **Educational focus**: Verify UI/UX, not financial advice
- **Throttled execution**: Built-in delays and retries

## Troubleshooting

### Common Issues

#### 1. Playwright Browser Installation
```bash
# If browsers fail to install
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install --with-deps chromium" -f framework-ui/pom.xml
```

#### 2. Memory Issues
```bash
# Increase Maven memory
export MAVEN_OPTS="-Xmx4g -XX:MaxPermSize=512m"
```

#### 3. Network Timeouts
```bash
# Increase timeout
export TIMEOUT_SECONDS=60
```

#### 4. ECS Task Failures
```bash
# Check logs
aws logs tail /ecs/citi-financial-planning-automation --follow
```

### Getting Help

1. **Check logs**: Console output and log files
2. **Review reports**: Allure and Cucumber reports
3. **Verify configuration**: Environment variables and properties
4. **Test connectivity**: Network access to Citi's servers
5. **Check resources**: Memory and CPU usage

## Future Enhancements

### Planned Features

- **API client implementation**: When endpoints are available
- **Visual regression testing**: Screenshot comparisons
- **Performance testing**: Load and stress testing
- **Mobile testing**: Responsive design validation
- **Cross-browser testing**: Firefox and Safari support

### Extensibility

The framework is designed for easy extension:

- **New calculators**: Follow the established patterns
- **Additional clients**: Implement `PlanningToolsClient` interface
- **Custom reporters**: Extend Allure reporting
- **New environments**: Update configuration management
- **Integration testing**: Add API and database testing

---

For questions or support, please refer to the project documentation or contact the development team.
