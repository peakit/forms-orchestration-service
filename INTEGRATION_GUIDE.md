# Forms Orchestration Service - Integration Guide

Complete integration guide for the Forms Orchestration Service in your microservices ecosystem.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Detailed Setup](#detailed-setup)
3. [API Reference](#api-reference)
4. [Real-World Examples](#real-world-examples)
5. [Error Handling](#error-handling)
6. [Testing](#testing)
7. [Performance Tips](#performance-tips)
8. [Troubleshooting](#troubleshooting)

## Quick Start

### 30-Second Overview

The Forms Orchestration Service is Apache Camel based service that orchestrates form processing:

```
Client → Orchestration Service → Form Metadata → Rules → Field Planning → Field Data → ECS → PubAPI
```

### 5-Minute Setup

#### 1. Build the Service
```bash
cd forms-orchestration-service
mvn clean install
```

#### 2. Configure Service URLs
Edit `application.yml`:
```yaml
services:
  form-metadata-acquirer:
    url: http://localhost:8090
  rules-service-provider:
    url: http://localhost:8089
  field-planner-service:
    url: http://localhost:8091
  field-acquirer-service:
    url: http://localhost:8092
  ecs-client-api:
    url: http://localhost:8093
```

#### 3. Run the Service
```bash
mvn spring-boot:run
```

#### 4. Make Your First Request
```bash
curl -X POST http://localhost:8094/api/orchestration/process \
  -H "Content-Type: application/json" \
  -d '{
    "jurisdiction": "NY",
    "bindStage": "Pre-Bind",
    "tenant": "LM",
    "contextData": {
      "firstName": "John",
      "lastName": "Doe"
    },
    "distributeConfig": {
      "type": "RENDER_PDF",
      "emailRecipients": []
    }
  }'
```

## Detailed Setup

### Prerequisites

- Java 21+
- Maven 3.6+
- Docker (optional)
- All 5 dependent services running (each deployed separately):
  - form-metadata-acquirer (8090)
  - rules-service-provider (8089)
  - field-planner-service (8091)
  - field-acquirer-service (8092)
  - ecs-client-api (8093)
- Note: ECS-request-builder is a separate service called internally by ecs-client-api

### Installation Steps

#### Step 1: Clone or Copy Service
```bash
cd lbtm-poc
# forms-orchestration-service should be in the workspace
```

#### Step 2: Install Dependencies
```bash
cd forms-orchestration-service
mvn clean install
```

#### Step 3: Configure
Create/edit `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: forms-orchestration-service

server:
  port: 8094

services:
  form-metadata-acquirer:
    url: http://form-metadata-acquirer:8090
  rules-service-provider:
    url: http://rules-service-provider:8089
  field-planner-service:
    url: http://field-planner-service:8091
  field-acquirer-service:
    url: http://field-acquirer-service:8092
  ecs-client-api:
    url: http://ecs-client-api:8093

logging:
  level:
    com.forms.orchestration: DEBUG
```

#### Step 4: Start the Service
```bash
# Development
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/forms-orchestration-service-1.0.0.jar
```

#### Step 5: Verify Health
```bash
curl http://localhost:8094/api/orchestration/health
# Response: "Forms Orchestration Service is healthy"
```

### Docker Setup

#### Create Dockerfile
```dockerfile
FROM openjdk:21-slim
WORKDIR /app
COPY target/forms-orchestration-service-1.0.0.jar app.jar
EXPOSE 8094
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Build and Run
```bash
# Build image
mvn clean package
docker build -t forms-orchestration-service:1.0.0 .

# Run container
docker run -p 8094:8094 \
  -e SERVICE_URLS_FORM_METADATA=http://form-metadata-service:8090 \
  -e SERVICE_URLS_RULES=http://rules-service:8089 \
  forms-orchestration-service:1.0.0
```

#### Docker Compose
```yaml
version: '3.8'
services:
  forms-orchestration:
    build: ./forms-orchestration-service
    ports:
      - "8094:8094"
    environment:
      SERVICES_FORM_METADATA_ACQUIRER_URL: http://form-metadata-acquirer:8090
      SERVICES_RULES_SERVICE_PROVIDER_URL: http://rules-service-provider:8089
      SERVICES_FIELD_PLANNER_SERVICE_URL: http://field-planner-service:8091
      SERVICES_FIELD_ACQUIRER_SERVICE_URL: http://field-acquirer-service:8092
      SERVICES_ECS_CLIENT_API_URL: http://ecs-client-api:8093
    depends_on:
      - form-metadata-acquirer
      - rules-service-provider
      - field-planner-service
      - field-acquirer-service
      - ecs-client-api
```

## API Reference

### Main Endpoint: Process Forms

**URL**: `POST /api/orchestration/process`

**Request Schema**:
```json
{
  "jurisdiction": "string (required)",
  "bindStage": "string (required)",
  "tenant": "string (required)",
  "policyNumber": "string (optional)",
  "customerId": "string (optional)",
  "contextData": {
    "key": "value (any object)"
  },
  "distributeConfig": {
    "type": "RENDER_PDF | EMAIL (required)",
    "emailRecipients": ["email@example.com"]
  },
  "packageConfig": {
    "formOrder": ["FormId1", "FormId2"]
  }
}
```

**Response Schema**:
```json
{
  "orchestrationId": "string (UUID)",
  "status": "COMPLETED | FAILED",
  "applicableForms": ["FormId1", "FormId2"],
  "ecsPayload": {
    "forms": {
      "FormId1": { "field": "value" }
    },
    "distribute": { "type": "RENDER_PDF" },
    "package": ["FormId1", "FormId2"]
  },
  "message": "string",
  "timestamp": "2026-01-23T14:30:45.123",
  "processingTimeMs": 2450
}
```

**HTTP Status Codes**:
- 200: Success
- 400: Bad Request (validation error)
- 500: Internal Server Error

### Health Check Endpoint

**URL**: `GET /api/orchestration/health`

**Response**: 
```
"Forms Orchestration Service is healthy"
```

### Get Status Endpoint

**URL**: `GET /api/orchestration/status/{orchestrationId}`

**Response**:
```json
{
  "status": "COMPLETED | IN_PROGRESS | FAILED",
  "message": "Description"
}
```

## Real-World Examples

### Example 1: New York Auto Policy Underwriting

**Request**:
```json
{
  "jurisdiction": "NY",
  "bindStage": "Pre-Bind",
  "tenant": "LM",
  "policyNumber": "AUTO-NY-2026-001",
  "customerId": "CUST-12345",
  "contextData": {
    "firstName": "John",
    "lastName": "Smith",
    "dateOfBirth": "1980-01-15",
    "licenseNumber": "D1234567",
    "licenseState": "NY",
    "licenseExpiry": "2028-12-31",
    "yearsLicensed": 15,
    "violations": 0,
    "accidents": 1,
    "vehicleVin": "1G1ZT63806F109149",
    "vehicleYear": 2006,
    "vehicleMake": "Chevrolet",
    "vehicleModel": "Impala",
    "vehicleBodyType": "Sedan"
  },
  "distributeConfig": {
    "type": "RENDER_PDF",
    "emailRecipients": []
  },
  "packageConfig": {
    "formOrder": ["NY_Auto_Declaration", "NY_Auto_Coverage", "NY_Auto_Disclosures"]
  }
}
```

**Response** (abbreviated):
```json
{
  "orchestrationId": "orch-8fb9-4e6d-a4c2-f1e9d3c5b7a9",
  "status": "COMPLETED",
  "applicableForms": [
    "NY_Auto_Declaration",
    "NY_Auto_Coverage",
    "NY_Auto_Disclosures"
  ],
  "ecsPayload": {
    "forms": {
      "NY_Auto_Declaration": {
        "insuredName": "John Smith",
        "dateOfBirth": "1980-01-15",
        "licenseNumber": "D1234567"
      },
      "NY_Auto_Coverage": {
        "liabilityLimit": "100/300/100",
        "collisionDeductible": 500,
        "comprehensiveDeductible": 500
      }
    },
    "distribute": {
      "type": "RENDER_PDF",
      "emailRecipients": []
    },
    "package": ["NY_Auto_Declaration", "NY_Auto_Coverage", "NY_Auto_Disclosures"]
  },
  "processingTimeMs": 2450
}
```

### Example 2: California Home Policy with Email Distribution

**Request**:
```json
{
  "jurisdiction": "CA",
  "bindStage": "Bind",
  "tenant": "HO",
  "customerId": "CUST-67890",
  "contextData": {
    "firstName": "Jane",
    "lastName": "Doe",
    "address": "123 Oak Street, San Francisco, CA 94102",
    "propertyType": "Single Family Home",
    "yearBuilt": 1995,
    "squareFootage": 2500,
    "roofType": "Composition Shingle",
    "roofAge": 8
  },
  "distributeConfig": {
    "type": "EMAIL",
    "emailRecipients": [
      "jane@example.com",
      "agent@insuranceagency.com"
    ]
  }
}
```

### Example 3: Multiple Forms with Custom Order

**Request**:
```json
{
  "jurisdiction": "TX",
  "bindStage": "Quote",
  "tenant": "AUTO",
  "contextData": {
    "firstName": "Robert",
    "lastName": "Johnson",
    "yearsWithCompany": 5
  },
  "distributeConfig": {
    "type": "RENDER_PDF",
    "emailRecipients": []
  },
  "packageConfig": {
    "formOrder": [
      "TX_Declarations_Page",
      "TX_Coverage_Summary",
      "TX_Privacy_Notice",
      "TX_Fraud_Warning"
    ]
  }
}
```

## Error Handling

### 1. Request Validation Errors

**Issue**: Missing required field
**Response**: 400 Bad Request
```json
{
  "error": "Orchestration Error",
  "message": "Jurisdiction is required"
}
```

**Fix**:
```json
{
  "jurisdiction": "NY",
  "bindStage": "Pre-Bind",
  "tenant": "LM"
}
```

### 2. Service Unavailable Errors

**Issue**: Downstream service not responding
**Response**: 500 Internal Server Error
```json
{
  "error": "Internal Server Error",
  "message": "Failed to fetch form metadata from form-metadata-acquirer"
}
```

**Fix**:
- Check if form-metadata-acquirer is running on port 8090
- Verify network connectivity
- Check application.yml service URLs

### 3. No Applicable Forms

**Issue**: Rules evaluation returns empty set
**Response**: 200 OK
```json
{
  "status": "COMPLETED",
  "applicableForms": [],
  "message": "No applicable forms found"
}
```

**Investigation**:
- Check jurisdiction and bindStage in rules configuration
- Verify contextData contains required information
- Review rule definitions in rules-service-provider

### 4. ECS Submission Failure

**Issue**: ECS-client-api rejects payload
**Response**: 500 Internal Server Error
```json
{
  "error": "Internal Server Error",
  "message": "Failed to submit forms for generation"
}
```

**Fix**:
- Verify EcsPayload structure matches PubAPI expectations
- Check ECS-client-api is running
- Review ECS-request-builder validation logic

## Testing

### Unit Testing

```java
@SpringBootTest
class OrchestrationControllerTest {
    
    @MockBean
    private CamelContext camelContext;
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testProcessFormsOrchestration() throws Exception {
        OrchestrationRequest request = OrchestrationRequest.builder()
            .jurisdiction("NY")
            .bindStage("Pre-Bind")
            .tenant("LM")
            .contextData(new HashMap<>())
            .distributeConfig(DistributeConfig.builder()
                .type("RENDER_PDF")
                .build())
            .build();
        
        mockMvc.perform(post("/api/orchestration/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
}
```

### Integration Testing

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrchestrationIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @Test
    void testEndToEndOrchestration() {
        RestTemplate restTemplate = new RestTemplate();
        
        OrchestrationRequest request = OrchestrationRequest.builder()
            .jurisdiction("NY")
            .bindStage("Pre-Bind")
            .tenant("LM")
            .build();
        
        String url = "http://localhost:" + port + "/api/orchestration/process";
        
        OrchestrationResponse response = restTemplate.postForObject(
            url, request, OrchestrationResponse.class
        );
        
        assertThat(response.getStatus()).isEqualTo("COMPLETED");
        assertThat(response.getApplicableForms()).isNotEmpty();
    }
}
```

### Load Testing with Apache JMeter

1. Create JMeter test plan with HTTP POST request
2. Point to `http://localhost:8094/api/orchestration/process`
3. Use realistic JSON payloads
4. Run with 100+ concurrent threads
5. Monitor response times and error rates

### Manual Testing with cURL

```bash
# Test 1: Valid request
curl -X POST http://localhost:8094/api/orchestration/process \
  -H "Content-Type: application/json" \
  -d @valid_request.json

# Test 2: Invalid jurisdiction
curl -X POST http://localhost:8094/api/orchestration/process \
  -H "Content-Type: application/json" \
  -d '{"bindStage":"Pre-Bind","tenant":"LM"}'

# Test 3: With email distribution
curl -X POST http://localhost:8094/api/orchestration/process \
  -H "Content-Type: application/json" \
  -d @email_distribution.json
```

## Performance Tips

### 1. Enable HTTP Connection Pooling

In `ServiceClientsConfiguration.java`:
```java
@Bean
public HttpComponentsClientHttpRequestFactory clientHttpRequestFactory() {
    HttpComponentsClientHttpRequestFactory factory = 
        new HttpComponentsClientHttpRequestFactory();
    factory.setConnectionRequestTimeout(5000);
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(10000);
    return factory;
}
```

### 2. Implement Caching

```java
@Component
@Cacheable(value = "formMetadata", key = "#jurisdiction")
public List<FormMetadata> getFormsByJurisdiction(String jurisdiction) {
    return formMetadataClient.getFormsByJurisdiction(jurisdiction);
}
```

### 3. Parallel Route Processing

Modify `FormOrchestrationRoute`:
```java
from("direct:orchestrateFormProcessing")
    .to("direct:fetchFormMetadata")
    .to("direct:evaluateApplicableForms")
    .parallelProcessing()
    .to("direct:planFields")
    .to("direct:acquireFieldData")
    // ...
```

### 4. Async Processing

Use Camel async consumer for non-blocking operations:
```java
from("direct:submitToEcs?asyncProcessing=true")
    .process(...)
```

## Troubleshooting

### Issue: Connection Refused

```
java.net.ConnectException: Connection refused
```

**Solution**:
1. Verify all downstream services are running
2. Check firewall rules
3. Verify service URLs in application.yml
4. Test with `curl` or `telnet`

### Issue: Timeout

```
org.springframework.web.client.ResourceAccessException: I/O error on POST
```

**Solution**:
1. Increase timeout in ServiceClientsConfiguration (current: 10s connect, 30s read)
2. Check if downstream service is slow
3. Monitor network latency
4. Scale downstream service if necessary

### Issue: Memory Issues

```
java.lang.OutOfMemoryError: Java heap space
```

**Solution**:
1. Increase JVM heap: `java -Xmx1024m -jar app.jar`
2. Profile memory usage
3. Check for memory leaks in routes
4. Enable GC logging: `-XX:+PrintGCDetails`

### Issue: Camel Route Not Found

```
No such endpoint: direct:orchestrateFormProcessing
```

**Solution**:
1. Verify route classes are annotated with `@Component`
2. Check component scan includes orchestration package
3. Review Spring application startup logs
4. Verify `FormsOrchestrationApplication.java` has correct `@ComponentScan`

## Summary

The Forms Orchestration Service provides:
- ✅ Central coordination for forms processing
- ✅ Apache Camel based workflow orchestration
- ✅ Integration with 5 different microservices
- ✅ Flexible distribution (PDF or Email)
- ✅ Custom form packaging order
- ✅ Comprehensive error handling
- ✅ Detailed logging and monitoring

For questions or issues, check logs at `logs/forms-orchestration-service.log`.
