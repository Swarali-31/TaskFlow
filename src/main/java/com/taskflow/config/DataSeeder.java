package com.taskflow.config;

import com.taskflow.model.AppUser;
import com.taskflow.model.Workflow;
import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.Role;
import com.taskflow.model.enums.TaskType;
import com.taskflow.model.enums.WorkflowStatus;
import com.taskflow.repository.AppUserRepository;
import com.taskflow.repository.WorkflowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository,
                               WorkflowRepository workflowRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(AppUser.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("System Administrator")
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build());

                userRepository.save(AppUser.builder()
                        .username("user")
                        .password(passwordEncoder.encode("user123"))
                        .fullName("Standard User")
                        .role(Role.USER)
                        .enabled(true)
                        .build());

                log.info("Seeded default users: admin/admin123, user/user123");
            }

            if (workflowRepository.count() > 0) {
                return;
            }

            Workflow paymentWorkflow = Workflow.builder()
                    .name("payment-processing")
                    .description("Runs validation, logging, transformation, and notification for payment events")
                    .eventType("PAYMENT_RECEIVED")
                    .status(WorkflowStatus.ACTIVE)
                    .maxRetries(3)
                    .build();

            paymentWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(1)
                    .name("Validate Payment Payload")
                    .taskType(TaskType.VALIDATE_PAYLOAD)
                    .taskConfig("{\"requiredFields\":[\"paymentId\",\"accountId\",\"amount\"]}")
                    .maxRetries(1)
                    .build());

            paymentWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(2)
                    .name("Log Payment Received")
                    .taskType(TaskType.LOG_MESSAGE)
                    .taskConfig("{\"message\":\"Payment event received and validated\"}")
                    .build());

            paymentWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(3)
                    .name("Transform Payment Data")
                    .taskType(TaskType.TRANSFORM_DATA)
                    .taskConfig("{\"addFields\":{\"processedBy\":\"TaskFlow\",\"status\":\"PROCESSING\"}}")
                    .build());

            paymentWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(4)
                    .name("Send Payment Receipt")
                    .taskType(TaskType.SEND_NOTIFICATION)
                    .taskConfig("{\"channel\":\"email\",\"recipient\":\"billing@example.com\",\"subject\":\"Payment Received\"}")
                    .build());

            Workflow userWorkflow = Workflow.builder()
                    .name("user-registration")
                    .description("Handles user registration events")
                    .eventType("USER_REGISTERED")
                    .status(WorkflowStatus.ACTIVE)
                    .build();

            userWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(1)
                    .name("Validate User Data")
                    .taskType(TaskType.VALIDATE_PAYLOAD)
                    .taskConfig("{\"requiredFields\":[\"email\",\"username\"]}")
                    .build());

            userWorkflow.addTask(WorkflowTask.builder()
                    .stepOrder(2)
                    .name("Welcome Notification")
                    .taskType(TaskType.SEND_NOTIFICATION)
                    .taskConfig("{\"channel\":\"email\",\"subject\":\"Welcome to TaskFlow\"}")
                    .build());

            workflowRepository.save(paymentWorkflow);
            workflowRepository.save(userWorkflow);

            log.info("Seeded sample workflows: payment-processing, user-registration");
        };
    }
}
