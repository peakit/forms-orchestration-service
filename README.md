# Forms Orchestration Service

Apache Camel based orchestration service that coordinates the entire forms processing workflow.

## Overview

The Forms Orchestration Service is the central coordinator in the forms processing ecosystem. It orchestrates a complex multi-step workflow that involves multiple microservices to ultimately generate forms via the PubAPI.

### Architecture

```
Client Request
    ↓
Orchestration Controller (REST API)
    ↓
Camel Route: FormOrchestrationRoute
    ├─→ Fetch Form Metadata (form-metadata-acquirer)
    ├─→ Evaluate Rules (rules-service-provider)
    ├─→ Plan Fields (field-planner-service)
    ├─→ Acquire Field Data (field-acquirer-service)
    ├─→ Build ECS Payload
    └─→ Submit to ECS-client-api (which uses ECS-request-builder + PubAPI)
         ↓
      Response to Client
```

## Service Ports

| Service | Port | Purpose |
|---------|------|---------|
| Forms Orchestration Service | 8094 | Main REST API |
| Form Metadata Acquirer | 8090 | Form metadata management |
| Rules Service Provider | 8089 | Rule evaluation |
| Field Planner Service | 8091 | Field planning |
| Field Acquirer Service | 8092 | Field data acquisition |
| ECS Client API | 8093 | Forms generation coordination |

## Key Components

### 1. REST Controller (`OrchestrationController`)

**Endpoint**: `POST /api/orchestration/process`

Receives client requests and initiates the orchestration workflow.

**Request Example**:
```json
{
  "jurisdiction": "NY",
  "bindStage": "Pre-Bind",
  "tenant": "LM",
  "policyNumber": "POL123456",
  "customerId": "CUST789",
  "contextData": {
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1980-01-15",
    "driverLicense": "D1234567",
    "drivingHistory": [...]
  },
  "distributeConfig": {
    "type": "RENDER_PDF",
    "emailRecipients": []
  },
  "packageConfig": {
    "formOrder": ["Auto234Form", "Auto123Form"]
  }
}
```

**Response Example**:
```json
{
  "orchestrationId": "orch-8fb9-4e6d-a4c2-f1e9d3c5b7a9",
  "status": "COMPLETED",
  "applicableForms": ["Auto123Form", "Auto234Form"],
  "ecsPayload": {
    "forms": {
      "Auto123Form": {
        "field1": "value1",
        "field2": "value2"
      },
      "Auto234Form": {
        "field3": "value3",
        "field4": "value4"
      }
    },
    "distribute": {
      "type": "RENDER_PDF",
      "emailRecipients": []
    },
    "package": ["Auto234Form", "Auto123Form"]
  },
  "message": "Forms orchestration completed successfully",
  "timestamp": "2026-01-23T14:30:45.123",
  "processingTimeMs": 2450
}
```

### 2. Camel Routes

The orchestration workflow is implemented using Apache Camel routes:

#### FormOrchestrationRoute (Main Route)
- Coordinates the entire workflow
- Handles exceptions
- Manages exchange properties for data flow
- Entry point: `direct:orchestrateFormProcessing`

#### Specific Routes:

**FormMetadataRoute**
- Fetches form metadata from form-metadata-acquirer service
- Input: None (fetches all available forms)
- Output: Populated `AggregatedFormData.formMetadata`
- Endpoint: `direct:fetchFormMetadata`

**RulesEvaluationRoute**
- Calls rules-service-provider to determine applicable forms
- Input: jurisdiction, bindStage, tenant, contextData
- Output: `AggregatedFormData.applicableForms`
- Endpoint: `direct:evaluateApplicableForms`

**FieldPlanningRoute**
- Calls field-planner-service to get field details
- Input: applicable form IDs, jurisdiction
- Output: `AggregatedFormData.planningData`
- Endpoint: `direct:planFields`

**FieldAcquisitionRoute**
- Calls field-acquirer-service to get normalized business objects
- Input: form IDs, jurisdiction, context data
- Output: `AggregatedFormData.fieldData`
- Endpoint: `direct:acquireFieldData`

**EcsPayloadRoute**
- Builds the final ECS payload structure
- Input: AggregatedFormData
- Output: EcsPayload with forms, distribute config, and package order
- Endpoint: `direct:buildEcsPayload`

**EcsIntegrationRoute**
- Submits ECS payload to ECS-client-api (separate service on port 8093)
- Input: EcsPayload (forms, distribute config, package order)
- Output: Generation request ID and status
- Endpoint: `direct:submitToEcs`
- **Note**: ECS-client-api is independently deployed and internally calls ECS-request-builder service for payload finalization

### 3. HTTP Clients

Each client abstracts communication with a specific microservice:

- **FormMetadataAcquirerClient**: Fetches form metadata
- **RulesServiceProviderClient**: Evaluates rules and gets applicable forms
- **FieldPlannerServiceClient**: Plans fields for forms
- **FieldAcquirerServiceClient**: Acquires normalized field data
- **EcsClientApiClient**: Submits forms generation request to ECS

### 4. Data Models

Key DTOs for data flow:

- **OrchestrationRequest**: Client's initial request
- **AggregatedFormData**: Internal data aggregation container
- **EcsPayload**: Final payload for PubAPI generation
- **DistributeConfig**: Distribution settings (PDF render or email)
- **PackageConfig**: Form ordering for final artifact

### 5. Processors

Business logic processors:

- **RequestValidationProcessor**: Validates incoming requests, assigns orchestration ID
- **EcsPayloadBuilderProcessor**: Constructs ECS payload from aggregated data
- **ResponseAggregatorProcessor**: Builds final response with timing information

## Data Flow Example

### Step-by-Step Flow

1. **Client Request**
   ```json
   {
     "jurisdiction": "NY",
     "bindStage": "Pre-Bind",
     "tenant": "LM",
     "contextData": {...}
   }
   ```

2. **Request Validation**
   - Validates all required fields
   - Assigns unique orchestrationId
   - Initializes AggregatedFormData

3. **Fetch Form Metadata**
   - Calls `/api/forms` on form-metadata-acquirer
   - Gets: FormMetadata[] with form definitions

4. **Evaluate Rules**
   - Calls `POST /api/rules/evaluate` on rules-service-provider
   - Input: jurisdiction, bindStage, tenant, contextData
   - Gets: Set of applicable form IDs
   - Example: ["Auto123Form", "Auto234Form"]

5. **Plan Fields**
   - Calls `POST /api/field-plan` on field-planner-service
   - Input: applicable form IDs, jurisdiction
   - Gets: Field planning details per form

6. **Acquire Field Data**
   - Calls `POST /api/field-data` on field-acquirer-service
   - Input: form IDs, jurisdiction, contextData
   - Gets: Normalized business objects mapped to form fields
   - Example:
     ```json
     {
       "Auto123Form": {
         "firstName": "John",
         "lastName": "Doe",
         "licenseNumber": "D1234567"
       }
     }
     ```

7. **Build ECS Payload**
   - Structures data according to PubAPI expectations:
     ```json
     {
       "forms": {
         "Auto123Form": {...},
         "Auto234Form": {...}
       },
       "distribute": {"type": "RENDER_PDF"},
       "package": ["Auto234Form", "Auto123Form"]
     }
     ```

8. **Submit to ECS**
   - Calls `POST /api/forms/generate` on ECS-client-api
   - ECS-client-api:
     - Uses ECS-request-builder to finalize payload
     - Makes mock call to PubAPI
     - Returns requestId and status

9. **Return Response**
   - Aggregates all collected data
   - Returns final OrchestrationResponse with:
     - orchestrationId
     - applicableForms list
     - Full EcsPayload
     - Processing time

## Exception Handling

Custom exceptions for specific failure scenarios:

- **OrchestrationException**: General orchestration errors
- **FormMetadataException**: Form metadata fetching failures
- **RulesEvaluationException**: Rule evaluation failures
- **FieldPlanningException**: Field planning failures
- **EcsIntegrationException**: ECS API submission failures

All exceptions are caught and logged. REST endpoints return appropriate HTTP status codes:
- 400: Bad request (validation errors)
- 500: Internal server error (processing failures)

## Configuration

### application.yml Settings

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

### HTTP Client Timeouts
- Connect timeout: 10 seconds
- Read timeout: 30 seconds
- Retries: 3 attempts

## Building and Running

### Build
```bash
cd forms-orchestration-service
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Docker
```bash
docker build -t forms-orchestration-service:1.0.0 .
docker run -p 8094:8094 forms-orchestration-service:1.0.0
```

## API Endpoints

### Health Check
```
GET /api/orchestration/health
```
Returns: Service health status

### Process Forms
```
POST /api/orchestration/process
Content-Type: application/json
Body: OrchestrationRequest
```
Returns: OrchestrationResponse

### Get Status
```
GET /api/orchestration/status/{orchestrationId}
```
Returns: Status information

## Logging

Logs are written to:
- Console: Real-time debugging
- File: `logs/forms-orchestration-service.log` (10MB max, 7-day retention)

Debug logging enabled for `com.forms.orchestration` package.

Example log entries:
```
2026-01-23 14:30:45 - com.forms.orchestration.controller.OrchestrationController - Received orchestration request for jurisdiction: NY, bindStage: Pre-Bind
2026-01-23 14:30:45 - com.forms.orchestration.route.FormOrchestrationRoute - Starting form orchestration
2026-01-23 14:30:46 - com.forms.orchestration.client.FormMetadataAcquirerClient - Fetched metadata for 5 forms
2026-01-23 14:30:46 - com.forms.orchestration.client.RulesServiceProviderClient - Successfully evaluated rules, found 2 applicable forms
2026-01-23 14:30:47 - com.forms.orchestration.controller.OrchestrationController - Orchestration completed successfully, orchestrationId: orch-8fb9-4e6d-a4c2-f1e9d3c5b7a9
```

## Performance Considerations

1. **Parallel Route Processing**: Consider using Camel's parallel processor for independent service calls
2. **Caching**: Form metadata doesn't change frequently - consider implementing cache layer
3. **Timeouts**: Adjust HTTP timeouts based on downstream service performance
4. **Monitoring**: Use Camel metrics for performance analysis
5. **Circuit Breaker**: Consider adding Resilience4j for fault tolerance

## Error Scenarios

### Missing Required Fields
- Request missing jurisdiction, bindStage, or tenant
- Response: 400 Bad Request with validation error

### No Applicable Forms
- Rules evaluation returns empty set
- Response: 200 OK with empty applicableForms list

### Downstream Service Failure
- Any microservice fails or times out
- Response: 500 Internal Server Error with error details

### ECS Submission Failure
- PubAPI unavailable or invalid payload
- Response: 500 Internal Server Error with ECS error details

## Integration with Other Services

### Expected Service APIs

**Form Metadata Acquirer**
```
GET /api/forms → List<FormMetadata>
GET /api/forms/{formId} → FormMetadata
GET /api/forms/jurisdiction/{jurisdiction} → List<FormMetadata>
```

**Rules Service Provider**
```
POST /api/rules/evaluate → Set<String>
Body: {jurisdiction, bindStage, tenant, data}
```

**Field Planner Service**
```
POST /api/field-plan → Map<String, Map<String, Object>>
Body: {formIds, jurisdiction}
```

**Field Acquirer Service**
```
POST /api/field-data → Map<String, Map<String, Object>>
Body: {formIds, jurisdiction, contextData}
```

**ECS Client API**
```
POST /api/forms/generate → {requestId, status}
Body: EcsPayload
```

## Monitoring and Observability

### Key Metrics
- Request count per orchestrationId
- Average processing time per orchestration
- Error count by exception type
- Service call success/failure rates

### Health Indicators
- All downstream services responsive
- HTTP client connection pooling healthy
- Camel routes active and running

## Future Enhancements

1. **Async Processing**: Use Camel async processor for non-blocking calls
2. **Request Persistence**: Store orchestration state in database
3. **Webhook Callbacks**: Notify clients of completion via webhooks
4. **Rate Limiting**: Implement per-tenant rate limits
5. **Advanced Caching**: Multi-level caching for improved performance
6. **Circuit Breaker Pattern**: Resilience4j integration for fault tolerance
7. **Metrics Collection**: Prometheus/Micrometer integration
8. **Distributed Tracing**: Sleuth/Zipkin integration for tracking requests

## Troubleshooting

### Issue: Service Connection Timeout
- Check if downstream service is running on configured port
- Review network connectivity and firewall rules
- Check application.yml service URLs

### Issue: Invalid Request
- Verify all required fields are provided
- Check jurisdiction, bindStage, tenant values
- Validate contextData structure

### Issue: Empty Applicable Forms
- Check rules configuration in rules-service-provider
- Verify jurisdiction and bindStage combinations
- Review context data for required information

### Issue: ECS Submission Failure
- Check ECS-client-api is running
- Verify payload structure matches PubAPI expectations
- Check ECS-request-builder service

## Version History

- **1.0.0** (Jan 23, 2026): Initial release
  - Basic orchestration workflow
  - 6 Camel routes
  - 5 HTTP clients
  - Full request/response DTOs
  - Comprehensive error handling
