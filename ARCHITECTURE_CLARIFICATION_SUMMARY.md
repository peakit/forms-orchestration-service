# Architecture Clarification Summary

## Overview

This document summarizes the architecture clarifications made to ensure that **ECS-client-api** and **ecs-request-builder** are clearly recognized as **separate, independently deployed microservices** (not packaged within the orchestration service).

---

## Key Architectural Principles Clarified

### 1. Service Separation
- **forms-orchestration-service** (Port 8094) - Main orchestration service
- **5 Direct Dependencies** (separately deployed):
  - form-metadata-acquirer (8090)
  - rules-service-provider (8089)
  - field-planner-service (8091)
  - field-acquirer-service (8092)
  - ecs-client-api (8093)

### 2. ECS Layer Clarification
```
Orchestration Service
    └── HTTP Call to ecs-client-api (8093) [SEPARATE SERVICE]
        └── ecs-client-api internally calls ecs-request-builder [SEPARATE SERVICE]
            └── ecs-request-builder calls PubAPI (mocked/actual)
```

**Important**: The orchestration service only knows about and directly calls **ecs-client-api**. The internal orchestration between ecs-client-api and ecs-request-builder is NOT the orchestration service's concern.

---

## Implementation Status

### Code Implementation
✅ **Already Correct** - HTTP clients only made external REST calls
- `EcsClientApiClient.java` only calls external ecs-client-api service
- No ECS services packaged within orchestration service
- Clean architectural boundaries maintained

### Documentation Updates

#### 1. **README.md**
- ✅ Updated EcsIntegrationRoute description
- Added: "(separate service on port 8093)"
- Added: "independently deployed and internally calls ECS-request-builder service"

#### 2. **ARCHITECTURE_SUMMARY.md** (2 sections updated)
- ✅ Updated Service Dependencies diagram with "Separate service" labels
- Added explicit note: "The orchestration service ONLY directly calls the 5 services. ECS-client-api is responsible for calling ECS-request-builder"
- ✅ Updated Step 6 high-level workflow diagram
- Changed workflow notation from "ECS → Request Builder → PubAPI" to explicit "ECS-client-api → (separate) → orchestrates with ecs-request-builder"

#### 3. **QUICK_REFERENCE.md**
- ✅ Updated Service Dependencies table with "Type: Separate" column
- Added note: "All dependent services are **separately deployed** microservices"
- Clarified: "ECS-client-api internally calls ecs-request-builder"

#### 4. **INTEGRATION_GUIDE.md**
- ✅ Updated prerequisites section
- Added: "(each deployed separately)"
- Added note: "ECS-request-builder is a separate service called internally by ecs-client-api"

#### 5. **INDEX.md** (Dependent Services section)
- ✅ Renamed section from "Dependent Services" to "Dependent Services (All Separately Deployed)"
- Added "(Separate service)" label to each service
- Added explicit note about ecs-request-builder separation
- Clarified: "Orchestration service only directly calls the 5 services above"

#### 6. **DIRECTORY_STRUCTURE.md** (3 sections updated)
- ✅ EcsIntegrationRoute description: Added "Separate service" label and note about internal ecs-request-builder call
- ✅ EcsClientApiClient description: Added "HTTP client for separate ecs-client-api service (8093)" and note about internal orchestration
- ✅ PORTS USED section: Complete rewrite with clear service separation hierarchy

#### 7. **EcsIntegrationRoute.java** (Code file)
- ✅ Updated Javadoc with detailed architecture explanation
- Added: "ECS-client-api is a SEPARATE microservice, not packaged within this orchestration service"
- Added: Architecture diagram showing ecs-client-api → ecs-request-builder relationship
- Clarified: This route only handles direct call to ecs-client-api

---

## Verification Checklist

| File | Update Type | Status | Key Change |
|------|------------|--------|-----------|
| README.md | Documentation | ✅ Complete | EcsIntegrationRoute clarified |
| ARCHITECTURE_SUMMARY.md | Documentation | ✅ Complete | Service Dependencies + Step 6 diagram updated |
| QUICK_REFERENCE.md | Documentation | ✅ Complete | Service Dependencies table updated |
| INTEGRATION_GUIDE.md | Documentation | ✅ Complete | Prerequisites clarified |
| INDEX.md | Documentation | ✅ Complete | Service list with separation notes |
| DIRECTORY_STRUCTURE.md | Documentation | ✅ Complete | All ECS references updated (3 sections) |
| EcsIntegrationRoute.java | Code | ✅ Complete | Javadoc expanded with architecture |
| EcsClientApiClient.java | Code | ✅ Complete | Javadoc added in prior session |

---

## Architecture Diagram (Text Representation)

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CLIENT APPLICATION                              │
│                                                                     │
│  POST /api/orchestration/process                                    │
│  ├── jurisdiction: "NY"                                             │
│  ├── bindStage: "Pre-Bind"                                          │
│  ├── contextData: {...}                                             │
│  └── distributeConfig: {...}                                        │
└────────────────────────┬────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────────┐
│        FORMS-ORCHESTRATION-SERVICE (Port 8094)                      │
│                                                                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ OrchestrationController → OrchestrationRoute                │  │
│  │  ├─ Step 1: Validate Request                               │  │
│  │  ├─ Step 2: Fetch Form Metadata (→ 8090) [HTTP]           │  │
│  │  ├─ Step 3: Evaluate Rules (→ 8089) [HTTP]                │  │
│  │  ├─ Step 4: Plan Fields (→ 8091) [HTTP]                   │  │
│  │  ├─ Step 5: Acquire Field Data (→ 8092) [HTTP]            │  │
│  │  ├─ Step 6: Submit to ECS (→ 8093) [HTTP]                 │  │
│  │  │           via EcsClientApiClient → EcsIntegrationRoute  │  │
│  │  └─ Return Results                                         │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────┬──────────────────┬────────────────┬─────────────────┬──────────┘
     │                  │                │                 │
     ▼                  ▼                ▼                 ▼
┌────────────────┐ ┌────────────────┐ ┌──────────────┐ ┌──────────────┐
│form-metadata   │ │rules-service   │ │field-planner │ │field-acquirer│
│8090            │ │8089            │ │8091          │ │8092          │
│SEPARATE        │ │SEPARATE        │ │SEPARATE      │ │SEPARATE      │
│SERVICE         │ │SERVICE         │ │SERVICE       │ │SERVICE       │
└────────────────┘ └────────────────┘ └──────────────┘ └──────────────┘
                                                        
                         ▼
            ┌────────────────────────┐
            │  ecs-client-api (8093) │
            │  SEPARATE SERVICE      │
            │                        │
            │  ┌──────────────────┐  │
            │  │Receives aggregated│  │
            │  │ECS payload from  │  │
            │  │orchestration     │  │
            │  └────────┬─────────┘  │
            │           ▼            │
            │  ┌──────────────────┐  │
            │  │Calls internally: │  │
            │  │ecs-request-      │  │
            │  │builder (separate)│  │
            │  └────────┬─────────┘  │
            │           ▼            │
            │  ┌──────────────────┐  │
            │  │Calls PubAPI      │  │
            │  │(mocked in dev)   │  │
            │  └────────┬─────────┘  │
            │           ▼            │
            │  Returns requestId &   │
            │  status to orchestration
            └────────────────────────┘
                       │
                       ▼
        RESPONSE RETURNED TO CLIENT
```

---

## Key Points for Development Teams

### For Orchestration Service Team
- ✅ Your service only needs to concern itself with the 5 directly called services
- ✅ You call ecs-client-api via HTTP on port 8093
- ✅ That's it - ecs-client-api handles all downstream orchestration
- ✅ You do NOT need to know about ecs-request-builder internally

### For ECS-Client-API Team
- ✅ You are a SEPARATE, independently deployed service
- ✅ You receive ECS payloads from the orchestration service
- ✅ You handle calling ecs-request-builder internally
- ✅ You may want to handle retries, timeouts, error handling between yourself and ecs-request-builder

### For ECS-Request-Builder Team
- ✅ You are a SEPARATE, independently deployed service
- ✅ You are called internally by ecs-client-api (not by orchestration service)
- ✅ You build the final payload structure
- ✅ You make the actual/mocked PubAPI call

---

## Configuration Expectations

### application.yml (Orchestration Service)
```yaml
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
    # Note: Do NOT configure ecs-request-builder here
    # That's handled internally by ecs-client-api
```

---

## Documentation File Summary

All documentation files have been reviewed and updated where necessary to ensure consistent messaging about service separation:

1. **README.md** - Primary documentation with examples ✅
2. **ARCHITECTURE_SUMMARY.md** - Detailed architecture and design decisions ✅
3. **QUICK_REFERENCE.md** - Quick lookup reference card ✅
4. **INTEGRATION_GUIDE.md** - Step-by-step integration instructions ✅
5. **INDEX.md** - Documentation index with navigation guide ✅
6. **DIRECTORY_STRUCTURE.md** - File organization and structure ✅

---

## Conclusion

The forms-orchestration-service has been clarified to explicitly show that:

✅ All 5 dependent services are **separately deployed** microservices
✅ ECS-client-api is a **separate service** (not embedded)
✅ ecs-request-builder is a **separate service** (called internally by ecs-client-api)
✅ The orchestration service maintains **clean architectural boundaries**
✅ HTTP clients only make **external REST calls**

The implementation was already architecturally correct; this clarification ensures all documentation and code comments accurately reflect the true microservices architecture.

---

**Last Updated**: [Current Session]
**Status**: ✅ All clarifications complete and verified
