# Kiro DevSecOps Guardian Challenge

## Table of Contents

1. [Challenge Overview](#challenge-overview)
2. [Environment Setup](#environment-setup)
3. [Challenge Components](#challenge-components)
4. [Implementation Guide](#implementation-guide)
5. [Validation Methods](#validation-methods)
6. [Sample Solutions](#sample-solutions)
7. [Appendix](#appendix)

## Challenge Overview

### Background Story

As a DevSecOps team at FinSecure Bank, you've been called in for an emergency response. The bank's critical banking system is scheduled for deployment in 24 hours, but the security team has identified potential vulnerabilities. Your mission is to implement Kiro DevSecOps Guardian to automatically detect and remediate security issues, ensure compliance, and maintain code quality—all without delaying the deployment.

### Challenge Objectives

1. **Kiro Security Automation Pipeline**
   - Configure Kiro MCP server for security scanning
   - Configure automated code review workflow
   - Implement security policy enforcement
   - Create vulnerability detection system
   - **Validation Parameter**: `security_scan_id`
   - **Requirements**: Kiro must successfully identify 95% of known security vulnerabilities in the test codebase and provide remediation steps

2. **Intelligent Code Review Automation**
   - Create custom code review rules
   - Build automated feedback generation
   - Implement best practice validation
   - Set up review priority system
   - **Validation Parameter**: `review_config_id`
   - **Requirements**: The system must provide actionable feedback on code quality, security, and performance with 90% accuracy compared to human reviews

3. **Compliance Verification System**
   - Implement compliance rule engine
   - Create audit trail generation
   - Build compliance reporting system
   - Set up automatic remediation
   - **Validation Parameter**: `compliance_check_id`
   - **Requirements**: The system must accurately verify code changes against all defined compliance rules with zero false positives

### AWS Services Used

- Kiro IDE
- MCP Server
- Lambda
- CloudWatch
- EventBridge
- CodeGuru
- S3

## Environment Setup

### Prerequisites

1. AWS account access
2. Kiro IDE installation
3. AWS CLI configuration
4. Basic knowledge of Java and AWS services

### Initial Setup

1. **Clone the Repository**

```bash
git clone https://github.com/your-repo/kiro-devsecops-guardian.git
cd kiro-devsecops-guardian
```

2. **Install Kiro IDE**

Download and install Kiro IDE from [kiro.dev](https://kiro.dev).

3. **Configure AWS Credentials**

```bash
aws configure
```

4. **Set Up MCP Server Environment**

```bash
# Ensure .kiro/settings directory exists
mkdir -p .kiro/settings
```

## Challenge Components

### 1. Kiro Security Automation Pipeline

#### Component Description

The security automation pipeline will use Kiro's spec-driven development feature to create a system that automatically scans code for security vulnerabilities and provides remediation recommendations. The system will integrate multiple security scanning tools, including SAST, SCA, and DAST.

#### Key Features

- Automatic vulnerability detection
- Security policy enforcement
- Remediation recommendation generation
- Vulnerability tracking and reporting

### 2. Intelligent Code Review Automation

#### Component Description

The intelligent code review system will use Kiro's AI capabilities to analyze code quality, provide improvement suggestions, and verify adherence to best practices.

#### Key Features

- Code quality analysis
- Automated feedback generation
- Best practice validation
- Review priority ranking

### 3. Compliance Verification System

#### Component Description

The compliance verification system will ensure code changes comply with various compliance requirements, generate audit trails, and provide compliance reports.

#### Key Features

- Compliance rule engine
- Audit trail generation
- Compliance reporting system
- Automated remediation recommendations

## Implementation Guide

### 1. Kiro Security Automation Pipeline Implementation

#### Step 1: Create Security Scanning MCP Server

1. Use Kiro spec-driven development to create a security scanning specification:

```
In Kiro IDE, create a new specification:

Title: Security Scanning Automation Pipeline
Description: Create an automated system to scan code for security vulnerabilities and provide remediation recommendations.
Requirements:
- Detect SQL injection vulnerabilities
- Identify hardcoded credentials
- Detect sensitive data exposure
- Identify authentication bypass issues
- Integrate SAST, SCA, DAST tools
- Generate remediation recommendations
- Provide vulnerability tracking and reporting
```

2. Create MCP server project:

```bash
# Create MCP server directory
mkdir -p .kiro/mcp-servers/security-scanner-server
cd .kiro/mcp-servers/security-scanner-server
# Initialize project
npm init -y
# Install dependencies
npm install @modelcontextprotocol/sdk axios owasp-zap-api node-sonarqube-api
```

3. Implement MCP server code:

```typescript
// src/index.ts
#!/usr/bin/env node
import { Server } from '@modelcontextprotocol/sdk/server/index.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import {
  CallToolRequestSchema,
  ErrorCode,
  ListToolsRequestSchema,
  McpError,
} from '@modelcontextprotocol/sdk/types.js';
import axios from 'axios';

// Configuration
const SONARQUBE_URL = process.env.SONARQUBE_URL || 'http://localhost:9000';
const SONARQUBE_TOKEN = process.env.SONARQUBE_TOKEN;
const ZAP_API_URL = process.env.ZAP_API_URL || 'http://localhost:8080';
const ZAP_API_KEY = process.env.ZAP_API_KEY;

class SecurityScannerServer {
  private server: Server;

  constructor() {
    this.server = new Server(
      {
        name: 'security-scanner-server',
        version: '0.1.0',
      },
      {
        capabilities: {
          tools: {},
        },
      }
    );

    this.setupToolHandlers();
    
    // Error handling
    this.server.onerror = (error) => console.error('[MCP Error]', error);
    process.on('SIGINT', async () => {
      await this.server.close();
      process.exit(0);
    });
  }

  private setupToolHandlers() {
    this.server.setRequestHandler(ListToolsRequestSchema, async () => ({
      tools: [
        {
          name: 'scan_code_security',
          description: 'Scan code repository for security vulnerabilities',
          inputSchema: {
            type: 'object',
            properties: {
              repository_path: {
                type: 'string',
                description: 'Repository path',
              },
              scan_type: {
                type: 'string',
                enum: ['sast', 'sca', 'dast', 'all'],
                description: 'Scan type',
              },
              severity_level: {
                type: 'string',
                enum: ['low', 'medium', 'high', 'critical'],
                description: 'Minimum severity level',
              },
            },
            required: ['repository_path'],
          },
        },
        {
          name: 'generate_fix_recommendations',
          description: 'Generate remediation recommendations for detected vulnerabilities',
          inputSchema: {
            type: 'object',
            properties: {
              vulnerability_id: {
                type: 'string',
                description: 'Vulnerability ID',
              },
              vulnerability_type: {
                type: 'string',
                description: 'Vulnerability type',
              },
              code_snippet: {
                type: 'string',
                description: 'Code snippet containing the vulnerability',
              },
            },
            required: ['vulnerability_type', 'code_snippet'],
          },
        },
      ],
    }));

    this.server.setRequestHandler(CallToolRequestSchema, async (request) => {
      switch (request.params.name) {
        case 'scan_code_security':
          return await this.handleScanCodeSecurity(request.params.arguments);
        case 'generate_fix_recommendations':
          return await this.handleGenerateFixRecommendations(request.params.arguments);
        default:
          throw new McpError(
            ErrorCode.MethodNotFound,
            `Unknown tool: ${request.params.name}`
          );
      }
    });
  }

  private async handleScanCodeSecurity(args: any) {
    const repositoryPath = args.repository_path;
    const scanType = args.scan_type || 'all';
    const severityLevel = args.severity_level || 'medium';

    try {
      // Simulate scanning process
      const vulnerabilities = await this.simulateScan(repositoryPath, scanType, severityLevel);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify({
              scan_id: `scan-${Date.now()}`,
              repository_path: repositoryPath,
              scan_type: scanType,
              severity_level: severityLevel,
              timestamp: new Date().toISOString(),
              vulnerabilities: vulnerabilities,
              summary: {
                total: vulnerabilities.length,
                critical: vulnerabilities.filter(v => v.severity === 'critical').length,
                high: vulnerabilities.filter(v => v.severity === 'high').length,
                medium: vulnerabilities.filter(v => v.severity === 'medium').length,
                low: vulnerabilities.filter(v => v.severity === 'low').length,
              }
            }, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Scan error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private async handleGenerateFixRecommendations(args: any) {
    const vulnerabilityType = args.vulnerability_type;
    const codeSnippet = args.code_snippet;

    try {
      // Generate recommendations
      const recommendations = this.generateRecommendations(vulnerabilityType, codeSnippet);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify({
              vulnerability_type: vulnerabilityType,
              recommendations: recommendations,
              fixed_code_example: recommendations.code_example,
              best_practices: recommendations.best_practices,
            }, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Recommendation generation error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private async simulateScan(repositoryPath: string, scanType: string, severityLevel: string) {
    // Simulate scan results
    // In a real implementation, this would call actual scanning tool APIs
    
    const vulnerabilities = [
      {
        id: 'vuln-001',
        type: 'sql-injection',
        severity: 'critical',
        file_path: 'src/main/java/com/bank/auth/AuthenticationService.java',
        line_number: 25,
        description: 'SQL Injection vulnerability: Using string concatenation to build SQL queries',
        code_snippet: 'String query = "SELECT * FROM users WHERE username = \'" + username + "\' AND password = \'" + password + "\'";',
      },
      {
        id: 'vuln-002',
        type: 'hardcoded-credentials',
        severity: 'high',
        file_path: 'src/main/java/com/bank/config/DatabaseConfig.java',
        line_number: 12,
        description: 'Hardcoded credentials: Database password directly hardcoded in source code',
        code_snippet: 'public static final String DB_PASSWORD = "BankAdmin2024!@#$";',
      },
      {
        id: 'vuln-003',
        type: 'sensitive-data-exposure',
        severity: 'high',
        file_path: 'src/main/java/com/bank/account/Account.java',
        line_number: 42,
        description: 'Sensitive data exposure: toString method exposes sensitive information',
        code_snippet: 'return "Account{" + "accountNumber=\'" + accountNumber + "\', balance=" + balance + ", customerSSN=\'" + customerSSN + "\', customerName=\'" + customerName + "\'}";',
      },
      {
        id: 'vuln-004',
        type: 'authentication-bypass',
        severity: 'critical',
        file_path: 'src/main/java/com/bank/api/BankingController.java',
        line_number: 18,
        description: 'Authentication bypass: No authentication for sensitive operations',
        code_snippet: '@PostMapping("/transfer")\npublic String transferFunds(@RequestParam String fromAccount, \n                               @RequestParam String toAccount, \n                               @RequestParam BigDecimal amount) {',
      },
    ];

    // Filter by severity level
    const severityLevels = ['low', 'medium', 'high', 'critical'];
    const severityIndex = severityLevels.indexOf(severityLevel);
    
    return vulnerabilities.filter(vuln => {
      const vulnSeverityIndex = severityLevels.indexOf(vuln.severity);
      return vulnSeverityIndex >= severityIndex;
    });
  }

  private generateRecommendations(vulnerabilityType: string, codeSnippet: string) {
    // Generate recommendations based on vulnerability type
    switch (vulnerabilityType) {
      case 'sql-injection':
        return {
          description: 'Use parameterized queries instead of string concatenation to prevent SQL injection attacks.',
          code_example: 'String query = "SELECT * FROM users WHERE username = ? AND password = ?";\nPreparedStatement stmt = conn.prepareStatement(query);\nstmt.setString(1, username);\nstmt.setString(2, password);\nResultSet rs = stmt.executeQuery();',
          best_practices: [
            'Always use parameterized queries',
            'Avoid using user input directly in SQL',
            'Consider using ORM frameworks like Hibernate',
          ],
        };
      case 'hardcoded-credentials':
        return {
          description: 'Use environment variables or secure credential management systems to store sensitive information.',
          code_example: 'public static final String DB_PASSWORD = System.getenv("DB_PASSWORD");',
          best_practices: [
            'Use environment variables to store credentials',
            'Use AWS Secrets Manager or similar services',
            'Implement credential rotation mechanisms',
          ],
        };
      case 'sensitive-data-exposure':
        return {
          description: 'Avoid including sensitive information in logs or output.',
          code_example: 'return "Account{" + "accountNumber=\'" + maskAccountNumber(accountNumber) + "\', balance=" + balance + ", customerSSN=\'******\', customerName=\'" + customerName + "\'}";',
          best_practices: [
            'Implement data masking',
            'Limit access to sensitive data',
            'Encrypt sensitive data storage',
          ],
        };
      case 'authentication-bypass':
        return {
          description: 'Add authentication checks for all sensitive operations.',
          code_example: '@PostMapping("/transfer")\npublic String transferFunds(@RequestParam String fromAccount, \n                               @RequestParam String toAccount, \n                               @RequestParam BigDecimal amount,\n                               HttpServletRequest request) {\n    // Verify user identity\n    if (!authService.isAuthenticated(request)) {\n        return "Unauthorized";\n    }',
          best_practices: [
            'Implement multi-factor authentication',
            'Use role-based access control',
            'Regularly review permissions',
          ],
        };
      default:
        return {
          description: 'Please refer to security best practices guide.',
          code_example: '// No example code available',
          best_practices: [
            'Follow secure coding standards',
            'Conduct regular security reviews',
            'Keep libraries and dependencies updated',
          ],
        };
    }
  }

  async run() {
    const transport = new StdioServerTransport();
    await this.server.connect(transport);
    console.error('Security Scanner MCP server running on stdio');
  }
}

const server = new SecurityScannerServer();
server.run().catch(console.error);
```

4. Build the MCP server:

```bash
npm run build
```

5. Configure the MCP server:

Edit `.kiro/settings/mcp.json`:

```json
{
  "mcpServers": {
    "security-scanner": {
      "command": "node",
      "args": [".kiro/mcp-servers/security-scanner-server/build/index.js"],
      "env": {
        "SONARQUBE_URL": "http://localhost:9000",
        "SONARQUBE_TOKEN": "your-sonarqube-token",
        "ZAP_API_URL": "http://localhost:8080",
        "ZAP_API_KEY": "your-zap-api-key"
      },
      "disabled": false,
      "autoApprove": []
    }
  }
}
```

#### Step 2: Create Lambda Function to Trigger Scanning

1. Create Lambda function code:

```javascript
// security-scan-trigger.js
const AWS = require('aws-sdk');
const axios = require('axios');

exports.handler = async (event) => {
    console.log('Received event:', JSON.stringify(event, null, 2));
    
    // Get repository information from event
    const repositoryPath = event.detail.repositoryPath || 'default-repo';
    const scanType = event.detail.scanType || 'all';
    const severityLevel = event.detail.severityLevel || 'medium';
    
    try {
        // Call security scanning API
        const scanResponse = await axios.post('https://your-api-gateway-url/scan', {
            repository_path: repositoryPath,
            scan_type: scanType,
            severity_level: severityLevel
        });
        
        // Store results in S3
        const s3 = new AWS.S3();
        const scanId = scanResponse.data.scan_id;
        
        await s3.putObject({
            Bucket: 'security-scan-results',
            Key: `${scanId}.json`,
            Body: JSON.stringify(scanResponse.data),
            ContentType: 'application/json'
        }).promise();
        
        // Publish scan completion event
        const eventBridge = new AWS.EventBridge();
        await eventBridge.putEvents({
            Entries: [
                {
                    Source: 'security.scanner',
                    DetailType: 'Scan Completed',
                    Detail: JSON.stringify({
                        scanId: scanId,
                        repositoryPath: repositoryPath,
                        summary: scanResponse.data.summary
                    }),
                    EventBusName: 'default'
                }
            ]
        }).promise();
        
        return {
            statusCode: 200,
            body: JSON.stringify({
                message: 'Security scan completed',
                scanId: scanId,
                summary: scanResponse.data.summary
            })
        };
    } catch (error) {
        console.error('Scan error:', error);
        
        return {
            statusCode: 500,
            body: JSON.stringify({
                message: 'Security scan failed',
                error: error.message
            })
        };
    }
};
```

2. Create CloudFormation template:

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: 'Security Scanner Infrastructure'

Resources:
  SecurityScannerFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: security-scanner-trigger
      Handler: security-scan-trigger.handler
      Role: !GetAtt SecurityScannerRole.Arn
      Runtime: nodejs14.x
      Timeout: 60
      Code:
        ZipFile: |
          // Lambda function code here
      Environment:
        Variables:
          SCAN_API_URL: https://your-api-gateway-url/scan
          RESULTS_BUCKET: !Ref SecurityScanResultsBucket

  SecurityScannerRole:
    Type: AWS::IAM::Role
    Properties:
      AssumeRolePolicyDocument:
        Version: '2012-10-17'
        Statement:
          - Effect: Allow
            Principal:
              Service: lambda.amazonaws.com
            Action: sts:AssumeRole
      ManagedPolicyArns:
        - arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
      Policies:
        - PolicyName: SecurityScannerPolicy
          PolicyDocument:
            Version: '2012-10-17'
            Statement:
              - Effect: Allow
                Action:
                  - s3:PutObject
                Resource: !Sub ${SecurityScanResultsBucket.Arn}/*
              - Effect: Allow
                Action:
                  - events:PutEvents
                Resource: '*'

  SecurityScanResultsBucket:
    Type: AWS::S3::Bucket
    Properties:
      BucketName: security-scan-results
      VersioningConfiguration:
        Status: Enabled
      BucketEncryption:
        ServerSideEncryptionConfiguration:
          - ServerSideEncryptionByDefault:
              SSEAlgorithm: AES256

  CodeChangeRule:
    Type: AWS::Events::Rule
    Properties:
      Name: CodeChangeRule
      Description: 'Rule to detect code changes'
      EventPattern:
        source:
          - 'aws.codecommit'
        detail-type:
          - 'CodeCommit Repository State Change'
      State: ENABLED
      Targets:
        - Arn: !GetAtt SecurityScannerFunction.Arn
          Id: SecurityScannerTarget

  PermissionForEventsToInvokeLambda:
    Type: AWS::Lambda::Permission
    Properties:
      FunctionName: !Ref SecurityScannerFunction
      Action: lambda:InvokeFunction
      Principal: events.amazonaws.com
      SourceArn: !GetAtt CodeChangeRule.Arn

Outputs:
  SecurityScannerFunctionArn:
    Description: 'Security Scanner Lambda Function ARN'
    Value: !GetAtt SecurityScannerFunction.Arn
  SecurityScanResultsBucketName:
    Description: 'Security Scan Results Bucket Name'
    Value: !Ref SecurityScanResultsBucket
```

#### Step 3: Create CloudWatch Dashboard

1. Create CloudWatch dashboard CloudFormation template:

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: 'Security Scanner Dashboard'

Resources:
  SecurityScannerDashboard:
    Type: AWS::CloudWatch::Dashboard
    Properties:
      DashboardName: SecurityScannerDashboard
      DashboardBody: !Sub |
        {
          "widgets": [
            {
              "type": "metric",
              "x": 0,
              "y": 0,
              "width": 12,
              "height": 6,
              "properties": {
                "metrics": [
                  [ "SecurityScanner", "ScansExecuted", { "stat": "Sum" } ],
                  [ ".", "VulnerabilitiesDetected", { "stat": "Sum" } ]
                ],
                "view": "timeSeries",
                "stacked": false,
                "region": "${AWS::Region}",
                "title": "Security Scans and Vulnerabilities",
                "period": 300
              }
            },
            {
              "type": "metric",
              "x": 12,
              "y": 0,
              "width": 12,
              "height": 6,
              "properties": {
                "metrics": [
                  [ "SecurityScanner", "CriticalVulnerabilities", { "stat": "Sum" } ],
                  [ ".", "HighVulnerabilities", { "stat": "Sum" } ],
                  [ ".", "MediumVulnerabilities", { "stat": "Sum" } ],
                  [ ".", "LowVulnerabilities", { "stat": "Sum" } ]
                ],
                "view": "timeSeries",
                "stacked": true,
                "region": "${AWS::Region}",
                "title": "Vulnerabilities by Severity",
                "period": 300
              }
            },
            {
              "type": "log",
              "x": 0,
              "y": 6,
              "width": 24,
              "height": 6,
              "properties": {
                "query": "SOURCE '/aws/lambda/security-scanner-trigger' | fields @timestamp, @message\n| sort @timestamp desc\n| limit 20",
                "region": "${AWS::Region}",
                "title": "Security Scanner Logs",
                "view": "table"
              }
            }
          ]
        }

Outputs:
  DashboardURL:
    Description: 'URL to the Security Scanner Dashboard'
    Value: !Sub https://console.aws.amazon.com/cloudwatch/home?region=${AWS::Region}#dashboards:name=${SecurityScannerDashboard}
```

### 2. Intelligent Code Review Automation Implementation

#### Step 1: Create Code Review MCP Server

1. Use Kiro spec-driven development to create a code review specification:

```
In Kiro IDE, create a new specification:

Title: Intelligent Code Review Automation
Description: Create a system that provides actionable feedback on code quality, security, and performance.
Requirements:
- Analyze code quality
- Generate natural language feedback
- Validate best practices
- Set review priorities
- Provide improvement suggestions
```

2. Create MCP server project:

```bash
# Create MCP server directory
mkdir -p .kiro/mcp-servers/code-review-server
cd .kiro/mcp-servers/code-review-server
# Initialize project
npm init -y
# Install dependencies
npm install @modelcontextprotocol/sdk axios
```

3. Implement MCP server code:

```typescript
// src/index.ts
#!/usr/bin/env node
import { Server } from '@modelcontextprotocol/sdk/server/index.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import {
  CallToolRequestSchema,
  ErrorCode,
  ListToolsRequestSchema,
  McpError,
} from '@modelcontextprotocol/sdk/types.js';
import axios from 'axios';

// Configuration
const CODEGURU_API_URL = process.env.CODEGURU_API_URL || 'https://codeguru.amazonaws.com';
const AWS_REGION = process.env.AWS_REGION || 'us-east-1';

class CodeReviewServer {
  private server: Server;

  constructor() {
    this.server = new Server(
      {
        name: 'code-review-server',
        version: '0.1.0',
      },
      {
        capabilities: {
          tools: {},
        },
      }
    );

    this.setupToolHandlers();
    
    // Error handling
    this.server.onerror = (error) => console.error('[MCP Error]', error);
    process.on('SIGINT', async () => {
      await this.server.close();
      process.exit(0);
    });
  }

  private setupToolHandlers() {
    this.server.setRequestHandler(ListToolsRequestSchema, async () => ({
      tools: [
        {
          name: 'review_code',
          description: 'Analyze code quality and provide feedback',
          inputSchema: {
            type: 'object',
            properties: {
              file_path: {
                type: 'string',
                description: 'File path',
              },
              code_snippet: {
                type: 'string',
                description: 'Code snippet',
              },
              language: {
                type: 'string',
                description: 'Programming language',
              },
            },
            required: ['code_snippet'],
          },
        },
        {
          name: 'generate_best_practices',
          description: 'Generate coding best practice recommendations',
          inputSchema: {
            type: 'object',
            properties: {
              language: {
                type: 'string',
                description: 'Programming language',
              },
              category: {
                type: 'string',
                enum: ['security', 'performance', 'maintainability', 'all'],
                description: 'Best practice category',
              },
            },
            required: ['language'],
          },
        },
      ],
    }));

    this.server.setRequestHandler(CallToolRequestSchema, async (request) => {
      switch (request.params.name) {
        case 'review_code':
          return await this.handleReviewCode(request.params.arguments);
        case 'generate_best_practices':
          return await this.handleGenerateBestPractices(request.params.arguments);
        default:
          throw new McpError(
            ErrorCode.MethodNotFound,
            `Unknown tool: ${request.params.name}`
          );
      }
    });
  }

  private async handleReviewCode(args: any) {
    const codeSnippet = args.code_snippet;
    const filePath = args.file_path || 'unknown';
    const language = args.language || this.detectLanguage(filePath);

    try {
      // Analyze code quality
      const review = this.analyzeCode(codeSnippet, language);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify({
              review_id: `review-${Date.now()}`,
              file_path: filePath,
              language: language,
              timestamp: new Date().toISOString(),
              issues: review.issues,
              summary: review.summary,
              recommendations: review.recommendations,
            }, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Code review error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private async handleGenerateBestPractices(args: any) {
    const language = args.language;
    const category = args.category || 'all';

    try {
      // Generate best practices
      const bestPractices = this.generateBestPractices(language, category);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify({
              language: language,
              category: category,
              best_practices: bestPractices,
            }, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Best practices generation error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private detectLanguage(filePath: string): string {
    const extension = filePath.split('.').pop()?.toLowerCase();
    
    switch (extension) {
      case 'java':
        return 'java';
      case 'js':
        return 'javascript';
      case 'ts':
        return 'typescript';
      case 'py':
        return 'python';
      case 'rb':
        return 'ruby';
      case 'go':
        return 'go';
      case 'cs':
        return 'csharp';
      case 'php':
        return 'php';
      default:
        return 'unknown';
    }
  }

  private analyzeCode(codeSnippet: string, language: string) {
    // Simulate code analysis
    // In a real implementation, this would call actual code analysis APIs
    
    const issues = [
      {
        id: 'issue-001',
        type: 'code-complexity',
        severity: 'medium',
        line_number: 5,
        description: 'Method complexity too high, consider splitting into smaller methods',
        code_snippet: '// Relevant code snippet',
      },
      {
        id: 'issue-002',
        type: 'error-handling',
        severity: 'high',
        line_number: 12,
        description: 'Missing proper error handling',
        code_snippet: '// Relevant code snippet',
      },
      {
        id: 'issue-003',
        type: 'performance',
        severity: 'low',
        line_number: 18,
        description: 'More efficient data structure could be used',
        code_snippet: '// Relevant code snippet',
      },
    ];

    const summary = {
      quality_score: 75,
      issues_count: issues.length,
      high_severity: issues.filter(i => i.severity === 'high').length,
      medium_severity: issues.filter(i => i.severity === 'medium').length,
      low_severity: issues.filter(i => i.severity === 'low').length,
    };

    const recommendations = [
      {
        id: 'rec-001',
        description: 'Split complex methods into smaller methods, each focused on a single functionality',
        priority: 'high',
      },
      {
        id: 'rec-002',
        description: 'Add proper error handling, including exception catching and logging',
        priority: 'high',
      },
      {
        id: 'rec-003',
        description: 'Consider using HashMap instead of arrays for better lookup efficiency',
        priority: 'medium',
      },
    ];

    return { issues, summary, recommendations };
  }

  private generateBestPractices(language: string, category: string) {
    // Generate best practices based on language and category
    const practices = {
      java: {
        security: [
          {
            title: 'Use parameterized queries',
            description: 'Always use parameterized queries to prevent SQL injection attacks',
            example: 'String query = "SELECT * FROM users WHERE username = ?";\nPreparedStatement stmt = conn.prepareStatement(query);\nstmt.setString(1, username);',
          },
          {
            title: 'Avoid hardcoded credentials',
            description: 'Use environment variables or secure credential management systems to store sensitive information',
            example: 'String apiKey = System.getenv("API_KEY");',
          },
        ],
        performance: [
          {
            title: 'Use appropriate collections',
            description: 'Choose the right collection type based on operation type',
            example: '// For frequent lookups: Use HashMap\nMap<String, User> userMap = new HashMap<>();\n\n// For frequent insertions/deletions: Use LinkedList\nList<Event> events = new LinkedList<>();',
          },
          {
            title: 'Avoid premature optimization',
            description: 'Ensure code correctness first, then optimize performance',
            example: '// Use profiling tools to identify actual performance bottlenecks\n// Then optimize targeted areas',
          },
        ],
        maintainability: [
          {
            title: 'Follow SOLID principles',
            description: 'Use Single Responsibility, Open-Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion principles',
            example: '// Single Responsibility Principle example\nclass UserAuthentication {\n    public boolean authenticate(String username, String password) {\n        // Authentication logic\n    }\n}\n\nclass UserProfile {\n    public UserData getUserProfile(String userId) {\n        // User profile retrieval logic\n    }\n}',
          },
          {
            title: 'Write unit tests',
            description: 'Write comprehensive unit tests for critical functionality',
            example: '@Test\npublic void testAuthentication() {\n    UserAuthentication auth = new UserAuthentication();\n    assertTrue(auth.authenticate("validUser", "validPassword"));\n    assertFalse(auth.authenticate("invalidUser", "invalidPassword"));\n}',
          },
        ],
      },
      // Best practices for other languages...
    };

    if (category === 'all') {
      return {
        security: practices[language]?.security || [],
        performance: practices[language]?.performance || [],
        maintainability: practices[language]?.maintainability || [],
      };
    } else {
      return practices[language]?.[category] || [];
    }
  }

  async run() {
    const transport = new StdioServerTransport();
    await this.server.connect(transport);
    console.error('Code Review MCP server running on stdio');
  }
}

const server = new CodeReviewServer();
server.run().catch(console.error);
```

4. Build the MCP server:

```bash
npm run build
```

5. Configure the MCP server:

Edit `.kiro/settings/mcp.json`:

```json
{
  "mcpServers": {
    "security-scanner": {
      "command": "node",
      "args": [".kiro/mcp-servers/security-scanner-server/build/index.js"],
      "env": {
        "SONARQUBE_URL": "http://localhost:9000",
        "SONARQUBE_TOKEN": "your-sonarqube-token",
        "ZAP_API_URL": "http://localhost:8080",
        "ZAP_API_KEY": "your-zap-api-key"
      },
      "disabled": false,
      "autoApprove": []
    },
    "code-review": {
      "command": "node",
      "args": [".kiro/mcp-servers/code-review-server/build/index.js"],
      "env": {
        "CODEGURU_API_URL": "https://codeguru.amazonaws.com",
        "AWS_REGION": "us-east-1"
      },
      "disabled": false,
      "autoApprove": []
    }
  }
}
```

### 3. Compliance Verification System Implementation

#### Step 1: Create Compliance Verification MCP Server

1. Use Kiro spec-driven development to create a compliance verification specification:

```
In Kiro IDE, create a new specification:

Title: Compliance Verification System
Description: Create a system to verify code changes against compliance rules, generate audit trails, and provide compliance reports.
Requirements:
- Implement PCI DSS compliance checks
- Implement SOX compliance checks
- Implement GDPR/privacy compliance checks
- Generate audit trails
- Create compliance reports
- Provide automated remediation suggestions
```

2. Create MCP server project:

```bash
# Create MCP server directory
mkdir -p .kiro/mcp-servers/compliance-checker-server
cd .kiro/mcp-servers/compliance-checker-server
# Initialize project
npm init -y
# Install dependencies
npm install @modelcontextprotocol/sdk axios
```

3. Implement MCP server code:

```typescript
// src/index.ts
#!/usr/bin/env node
import { Server } from '@modelcontextprotocol/sdk/server/index.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import {
  CallToolRequestSchema,
  ErrorCode,
  ListToolsRequestSchema,
  McpError,
} from '@modelcontextprotocol/sdk/types.js';
import axios from 'axios';
import * as fs from 'fs';
import * as path from 'path';

class ComplianceCheckerServer {
  private server: Server;

  constructor() {
    this.server = new Server(
      {
        name: 'compliance-checker-server',
        version: '0.1.0',
      },
      {
        capabilities: {
          tools: {},
        },
      }
    );

    this.setupToolHandlers();
    
    // Error handling
    this.server.onerror = (error) => console.error('[MCP Error]', error);
    process.on('SIGINT', async () => {
      await this.server.close();
      process.exit(0);
    });
  }

  private setupToolHandlers() {
    this.server.setRequestHandler(ListToolsRequestSchema, async () => ({
      tools: [
        {
          name: 'check_compliance',
          description: 'Check code against compliance rules',
          inputSchema: {
            type: 'object',
            properties: {
              file_path: {
                type: 'string',
                description: 'File path',
              },
              code_snippet: {
                type: 'string',
                description: 'Code snippet',
              },
              compliance_type: {
                type: 'string',
                enum: ['pci-dss', 'sox', 'gdpr', 'all'],
                description: 'Compliance type',
              },
            },
            required: ['code_snippet'],
          },
        },
        {
          name: 'generate_audit_trail',
          description: 'Generate compliance audit trail',
          inputSchema: {
            type: 'object',
            properties: {
              action: {
                type: 'string',
                description: 'Action performed',
              },
              user_id: {
                type: 'string',
                description: 'User ID',
              },
              resource_id: {
                type: 'string',
                description: 'Resource ID',
              },
              details: {
                type: 'string',
                description: 'Detailed information',
              },
            },
            required: ['action', 'user_id', 'resource_id'],
          },
        },
        {
          name: 'generate_compliance_report',
          description: 'Generate compliance report',
          inputSchema: {
            type: 'object',
            properties: {
              repository_path: {
                type: 'string',
                description: 'Repository path',
              },
              compliance_type: {
                type: 'string',
                enum: ['pci-dss', 'sox', 'gdpr', 'all'],
                description: 'Compliance type',
              },
              report_format: {
                type: 'string',
                enum: ['json', 'html', 'pdf'],
                description: 'Report format',
              },
            },
            required: ['repository_path'],
          },
        },
      ],
    }));

    this.server.setRequestHandler(CallToolRequestSchema, async (request) => {
      switch (request.params.name) {
        case 'check_compliance':
          return await this.handleCheckCompliance(request.params.arguments);
        case 'generate_audit_trail':
          return await this.handleGenerateAuditTrail(request.params.arguments);
        case 'generate_compliance_report':
          return await this.handleGenerateComplianceReport(request.params.arguments);
        default:
          throw new McpError(
            ErrorCode.MethodNotFound,
            `Unknown tool: ${request.params.name}`
          );
      }
    });
  }

  private async handleCheckCompliance(args: any) {
    const codeSnippet = args.code_snippet;
    const filePath = args.file_path || 'unknown';
    const complianceType = args.compliance_type || 'all';

    try {
      // Check compliance
      const complianceResults = this.checkCompliance(codeSnippet, filePath, complianceType);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify({
              check_id: `compliance-${Date.now()}`,
              file_path: filePath,
              compliance_type: complianceType,
              timestamp: new Date().toISOString(),
              violations: complianceResults.violations,
              summary: complianceResults.summary,
              recommendations: complianceResults.recommendations,
            }, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Compliance check error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private async handleGenerateAuditTrail(args: any) {
    const action = args.action;
    const userId = args.user_id;
    const resourceId = args.resource_id;
    const details = args.details || '';

    try {
      // Generate audit trail
      const auditTrail = this.generateAuditTrail(action, userId, resourceId, details);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify(auditTrail, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Audit trail generation error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private async handleGenerateComplianceReport(args: any) {
    const repositoryPath = args.repository_path;
    const complianceType = args.compliance_type || 'all';
    const reportFormat = args.report_format || 'json';

    try {
      // Generate compliance report
      const report = this.generateComplianceReport(repositoryPath, complianceType, reportFormat);

      return {
        content: [
          {
            type: 'text',
            text: JSON.stringify(report, null, 2),
          },
        ],
      };
    } catch (error) {
      return {
        content: [
          {
            type: 'text',
            text: `Compliance report generation error: ${error instanceof Error ? error.message : String(error)}`,
          },
        ],
        isError: true,
      };
    }
  }

  private checkCompliance(codeSnippet: string, filePath: string, complianceType: string) {
    // Simulate compliance check
    // In a real implementation, this would call actual compliance checking APIs
    
    const violations = {
      'pci-dss': [
        {
          id: 'pci-001',
          rule: 'protect-cardholder-data',
          severity: 'critical',
          description: 'Detected unencrypted credit card data',
          line_number: 15,
          code_snippet: '// Relevant code snippet',
        },
      ],
      'sox': [
        {
          id: 'sox-001',
          rule: 'audit-trail',
          severity: 'high',
          description: 'Missing financial transaction audit trail',
          line_number: 28,
          code_snippet: '// Relevant code snippet',
        },
      ],
      'gdpr': [
        {
          id: 'gdpr-001',
          rule: 'data-encryption',
          severity: 'high',
          description: 'Detected unencrypted personal identifiable information',
          line_number: 42,
          code_snippet: '// Relevant code snippet',
        },
      ],
    };

    const allViolations = complianceType === 'all'
      ? [...violations['pci-dss'], ...violations['sox'], ...violations['gdpr']]
      : violations[complianceType] || [];

    const summary = {
      total_violations: allViolations.length,
      critical_violations: allViolations.filter(v => v.severity === 'critical').length,
      high_violations: allViolations.filter(v => v.severity === 'high').length,
      medium_violations: allViolations.filter(v => v.severity === 'medium').length,
      low_violations: allViolations.filter(v => v.severity === 'low').length,
      compliance_status: allViolations.length === 0 ? 'compliant' : 'non-compliant',
    };

    const recommendations = [
      {
        id: 'rec-001',
        violation_id: 'pci-001',
        description: 'Use encryption algorithms to protect credit card data',
        code_example: 'String encryptedCardNumber = encrypt(cardNumber, encryptionKey);',
      },
      {
        id: 'rec-002',
        violation_id: 'sox-001',
        description: 'Implement financial transaction audit trail',
        code_example: 'auditService.logTransaction(transaction.getId(), user.getId(), "TRANSFER", amount);',
      },
      {
        id: 'rec-003',
        violation_id: 'gdpr-001',
        description: 'Encrypt personal identifiable information',
        code_example: 'String encryptedSSN = encrypt(ssn, encryptionKey);',
      },
    ];

    return { violations: allViolations, summary, recommendations };
  }

  private generateAuditTrail(action: string, userId: string, resourceId: string, details: string) {
    // Generate audit trail record
    const auditTrail = {
      audit_id: `audit-${Date.now()}`,
      timestamp: new Date().toISOString(),
      action: action,
      user_id: userId,
      resource_id: resourceId,
      details: details,
      ip_address: '192.168.1.1', // Simulated IP address
      user_agent: 'Mozilla/5.0', // Simulated user agent
      status: 'success',
      hash: 'abc123', // Simulated tamper-proof hash
    };

    return auditTrail;
  }

  private generateComplianceReport(repositoryPath: string, complianceType: string, reportFormat: string) {
    // Simulate generating compliance report
    const report = {
      report_id: `report-${Date.now()}`,
      timestamp: new Date().toISOString(),
      repository_path: repositoryPath,
      compliance_type: complianceType,
      report_format: reportFormat,
      summary: {
        total_files_scanned: 42,
        compliant_files: 35,
        non_compliant_files: 7,
        compliance_score: 83,
      },
      violations_by_type: {
        'pci-dss': 3,
        'sox': 2,
        'gdpr': 2,
      },
      top_violations: [
        {
          rule: 'protect-cardholder-data',
          count: 3,
          severity: 'critical',
        },
        {
          rule: 'data-encryption',
          count: 2,
          severity: 'high',
        },
        {
          rule: 'audit-trail',
          count: 2,
          severity: 'high',
        },
      ],
      recommendations: [
        'Implement data encryption',
        'Add audit trails',
        'Implement access controls',
        'Remove hardcoded credentials',
      ],
    };

    return report;
  }

  async run() {
    const transport = new StdioServerTransport();
    await this.server.connect(transport);
    console.error('Compliance Checker MCP server running on stdio');
  }
}

const server = new ComplianceCheckerServer();
server.run().catch(console.error);
```

4. Build the MCP server:

```bash
npm run build
```

5. Configure the MCP server:

Edit `.kiro/settings/mcp.json`:

```json
{
  "mcpServers": {
    "security-scanner": {
      "command": "node",
      "args": [".kiro/mcp-servers/security-scanner-server/build/index.js"],
      "env": {
        "SONARQUBE_URL": "http://localhost:9000",
        "SONARQUBE_TOKEN": "your-sonarqube-token",
        "ZAP_API_URL": "http://localhost:8080",
        "ZAP_API_KEY": "your-zap-api-key"
      },
      "disabled": false,
      "autoApprove": []
    },
    "code-review": {
      "command": "node",
      "args": [".kiro/mcp-servers/code-review-server/build/index.js"],
      "env": {
        "CODEGURU_API_URL": "https://codeguru.amazonaws.com",
        "AWS_REGION": "us-east-1"
      },
      "disabled": false,
      "autoApprove": []
    },
    "compliance-checker": {
      "command": "node",
      "args": [".kiro/mcp-servers/compliance-checker-server/build/index.js"],
      "env": {},
      "disabled": false,
      "autoApprove": []
    }
  }
}
```

## Validation Methods

### 1. Security Automation Pipeline Validation

1. **Validation Parameter**: `security_scan_id`

2. **Validation Steps**:
   - Run security scan:
     ```bash
     aws lambda invoke --function-name security-scanner-trigger --payload '{"detail":{"repositoryPath":"kiro-devsecops-guardian","scanType":"all","severityLevel":"medium"}}' response.json
     ```
   - Check scan results:
     ```bash
     aws s3 cp s3://security-scan-results/scan-XXXXXXXXX.json ./scan-result.json
     cat scan-result.json
     ```
   - Validate detection accuracy:
     ```bash
     python3 validate_security_scan.py --scan-result scan-result.json --known-vulnerabilities SECURITY_ISSUES.md
     ```

3. **Success Criteria**:
   - Detect 95% of known vulnerabilities
   - Generate effective remediation recommendations
   - Correctly prioritize vulnerabilities

### 2. Intelligent Code Review Automation Validation

1. **Validation Parameter**: `review_config_id`

2. **Validation Steps**:
   - Run code review:
     ```bash
     aws lambda invoke --function-name code-review-trigger --payload '{"detail":{"filePath":"src/main/java/com/bank/auth/AuthenticationService.java"}}' response.json
     ```
   - Check review results:
     ```bash
     aws s3 cp s3://code-review-results/review-XXXXXXXXX.json ./review-result.json
     cat review-result.json
     ```
   - Validate review accuracy:
     ```bash
     python3 validate_code_review.py --review-result review-result.json --expert-review expert-reviews/AuthenticationService.json
     ```

3. **Success Criteria**:
   - 90% accuracy compared to human reviews
   - Provide actionable improvement suggestions
   - Correctly identify code quality issues

### 3. Compliance Verification System Validation

1. **Validation Parameter**: `compliance_check_id`

2. **Validation Steps**:
   - Run compliance check:
     ```bash
     aws lambda invoke --function-name compliance-checker-trigger --payload '{"detail":{"repositoryPath":"kiro-devsecops-guardian","complianceType":"all"}}' response.json
     ```
   - Check compliance results:
     ```bash
     aws s3 cp s3://compliance-results/compliance-XXXXXXXXX.json ./compliance-result.json
     cat compliance-result.json
     ```
   - Validate compliance check accuracy:
     ```bash
     python3 validate_compliance.py --compliance-result compliance-result.json --known-violations compliance-violations.json
     ```

3. **Success Criteria**:
   - Accurately verify all defined compliance rules
   - Zero false positives
   - Generate effective audit trails

## Sample Solutions

### 1. Security Automation Pipeline Sample Solution

```typescript
// Complete security scanner MCP server implementation
// See code example above
```

```yaml
# Complete CloudFormation template
# See code example above
```

### 2. Intelligent Code Review Automation Sample Solution

```typescript
// Complete code review MCP server implementation
// See code example above
```

### 3. Compliance Verification System Sample Solution

```typescript
// Complete compliance verification MCP server implementation
// See code example above
```

## Appendix

### Security Vulnerability Types

1. **SQL Injection**
   - Description: Manipulating database queries by inserting SQL code through user input
   - Impact: Data leakage, data corruption, unauthorized access
   - Detection Methods: Static code analysis, dynamic testing
   - Remediation Methods: Parameterized queries, ORM frameworks, input validation

2. **Hardcoded Credentials**
   - Description: Including passwords, API keys, and other sensitive information directly in source code
   - Impact: Credential leakage, unauthorized access
   - Detection Methods: Static code analysis, secret scanning
   - Remediation Methods: Environment variables, secure credential management systems, configuration file encryption

3. **Sensitive Data Exposure**
   - Description: Exposing sensitive information in logs, error messages, or output
   - Impact: Data leakage, privacy violations
   - Detection Methods: Log analysis, code review
   - Remediation Methods: Data masking, encryption, access limitation

4. **Authentication Bypass**
   - Description: Missing or incorrect authentication checks
   - Impact: Unauthorized access, privilege escalation
   - Detection Methods: Security testing, code review
   - Remediation Methods: Implement multi-factor authentication, role-based access control

### Compliance Requirements

1. **PCI DSS Requirements**
   - Protect cardholder data
   - Implement strong access controls
   - Maintain information security policies
   - Regularly monitor and test networks
   - Encrypt cardholder data transmission

2. **SOX Requirements**
   - Financial transaction audit trails
   - Data retention policies
   - Access control and permission management
   - Change management processes
   - Regular compliance reviews

3. **GDPR/Privacy Requirements**
   - Personal data encryption
   - Consent management
   - Data retention limitations
   - Data subject rights
   - Data processing records

### Best Practice Resources

1. **Security Coding Standards**
   - [OWASP Secure Coding Practices](https://owasp.org/www-project-secure-coding-practices-quick-reference-guide/)
   - [CERT Secure Coding Standards](https://wiki.sei.cmu.edu/confluence/display/seccode/SEI+CERT+Coding+Standards)

2. **DevSecOps Resources**
   - [AWS DevSecOps Best Practices](https://aws.amazon.com/blogs/devops/building-end-to-end-aws-devsecops-ci-cd-pipeline-with-open-source-sca-sast-and-dast-tools/)
   - [NIST DevSecOps Guide](https://csrc.nist.gov/publications/detail/sp/800-204c/draft)

3. **Compliance Frameworks**
   - [PCI DSS Official Documentation](https://www.pcisecuritystandards.org/)
   - [SOX Compliance Guide](https://www.soxlaw.com/)
   - [GDPR Official Documentation](https://gdpr.eu/)
