package com.forms.orchestration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Forms Orchestration Service Application
 * 
 * This is an Apache Camel based orchestration service that coordinates
 * the entire forms processing workflow:
 * 1. Fetches available forms from form-metadata-acquirer
 * 2. Evaluates rules via rules-service-provider to get applicable forms
 * 3. Plans fields via field-planner-service
 * 4. Acquires normalized field data via field-acquirer-service
 * 5. Builds ECS payload and submits to ECS-client-api for PubAPI generation
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.forms.orchestration")
public class FormsOrchestrationApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FormsOrchestrationApplication.class, args);
    }
}
