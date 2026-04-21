package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.Appraisal;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:}")
    private String fromAddress;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    public void sendAppraisalSubmittedEmails(Appraisal appraisal) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping appraisal submit emails.");
            return;
        }

        Employee employee = appraisal.getEmployee();
        Manager manager = appraisal.getManager();

        if (employee != null && hasText(employee.getEmail())) {
            sendEmail(
                    employee.getEmail(),
                    "Appraisal Submitted Successfully",
                    buildEmployeeMessage(appraisal)
            );
        }

        if (manager != null && hasText(manager.getEmail())) {
            sendEmail(
                    manager.getEmail(),
                    "Employee Appraisal Submitted",
                    buildManagerMessage(appraisal)
            );
        }
    }

    public void sendHrReviewNotification(Appraisal appraisal) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping HR review emails.");
            return;
        }

        Employee employee = appraisal.getEmployee();
        Manager manager = appraisal.getManager();
        String hrComment = appraisal.getHrComment();

        if (employee != null && hasText(employee.getEmail())) {
            sendEmail(
                    employee.getEmail(),
                    "HR Review Completed - Your Appraisal",
                    buildEmployeeHrReviewMessage(appraisal, hrComment)
            );
        }

        if (manager != null && hasText(manager.getEmail())) {
            sendEmail(
                    manager.getEmail(),
                    "HR Review Completed - Employee Appraisal",
                    buildManagerHrReviewMessage(appraisal, hrComment)
            );
        }
    }

    private void sendEmail(String to, String subject, String body) {
        if (mailSender == null) {
            log.warn("JavaMailSender bean is not configured. Skipping email to {}", to);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (hasText(fromAddress)) {
                message.setFrom(fromAddress.trim());
            }
            message.setTo(to.trim());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Failed to send email to {} with subject {}", to, subject, ex);
        }
    }

    private String buildEmployeeMessage(Appraisal appraisal) {
        String employeeName = appraisal.getEmployee() != null ? safe(appraisal.getEmployee().getName()) : "Employee";
        String managerName = appraisal.getManager() != null ? safe(appraisal.getManager().getName()) : "your manager";
        return "Hello " + employeeName + ",\n\n"
                + "Your appraisal has been submitted successfully.\n"
                + "Appraisal ID: " + appraisal.getId() + "\n"
                + "Status: " + appraisal.getStatus() + "\n"
                + "Manager: " + managerName + "\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildManagerMessage(Appraisal appraisal) {
        String employeeName = appraisal.getEmployee() != null ? safe(appraisal.getEmployee().getName()) : "An employee";
        return "Hello " + safe(appraisal.getManager() != null ? appraisal.getManager().getName() : "Manager") + ",\n\n"
                + employeeName + " has submitted an appraisal.\n"
                + "Appraisal ID: " + appraisal.getId() + "\n"
                + "Status: " + appraisal.getStatus() + "\n\n"
                + "Please review it in the appraisal system.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildEmployeeHrReviewMessage(Appraisal appraisal, String hrComment) {
        String employeeName = appraisal.getEmployee() != null ? safe(appraisal.getEmployee().getName()) : "Employee";
        return "Hello " + employeeName + ",\n\n"
                + "HR has reviewed your appraisal and added feedback.\n"
                + "Appraisal ID: " + appraisal.getId() + "\n\n"
                + "HR Comment:\n" + safe(hrComment) + "\n\n"
                + "Please review the feedback in the appraisal system.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildManagerHrReviewMessage(Appraisal appraisal, String hrComment) {
        String employeeName = appraisal.getEmployee() != null ? safe(appraisal.getEmployee().getName()) : "An employee";
        String managerName = appraisal.getManager() != null ? safe(appraisal.getManager().getName()) : "Manager";
        return "Hello " + managerName + ",\n\n"
                + "HR has reviewed the appraisal for " + employeeName + " and added their comments.\n"
                + "Appraisal ID: " + appraisal.getId() + "\n\n"
                + "HR Comment:\n" + safe(hrComment) + "\n\n"
                + "Please review the feedback in the appraisal system.\n\n"
                + "Thanks,\nAppraisal System";
    }

    public void sendTaskAssignmentEmail(com.example.appraisal_system.entity.Task task) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping task assignment emails.");
            return;
        }

        Employee employee = task.getEmployee();
        Manager manager = task.getManager();

        if (employee != null && hasText(employee.getEmail())) {
            sendEmail(
                    employee.getEmail(),
                    "New Task Assigned: " + task.getTitle(),
                    buildTaskAssignmentMessage(task)
            );
        }

        if (manager != null && hasText(manager.getEmail())) {
            sendEmail(
                    manager.getEmail(),
                    "Task Assigned to " + (employee != null ? employee.getName() : "Employee"),
                    buildTaskAssignmentManagerMessage(task)
            );
        }
    }

    public void sendTaskCompletionEmail(com.example.appraisal_system.entity.Task task) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping task completion emails.");
            return;
        }

        Manager manager = task.getManager();
        Employee employee = task.getEmployee();

        if (manager != null && hasText(manager.getEmail())) {
            sendEmail(
                    manager.getEmail(),
                    "Task Completed: " + task.getTitle(),
                    buildTaskCompletionMessage(task)
            );
        }

        if (employee != null && hasText(employee.getEmail())) {
            sendEmail(
                    employee.getEmail(),
                    "Task Submission Confirmation: " + task.getTitle(),
                    buildTaskCompletionEmployeeMessage(task)
            );
        }
    }

    public void sendTaskNotificationEmail(com.example.appraisal_system.entity.Task task) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping task notification emails.");
            return;
        }

        Employee employee = task.getEmployee();

        if (employee != null && hasText(employee.getEmail())) {
            sendEmail(
                    employee.getEmail(),
                    "Reminder: Task Due - " + task.getTitle(),
                    buildTaskNotificationMessage(task)
            );
        }
    }

    private String buildTaskAssignmentMessage(com.example.appraisal_system.entity.Task task) {
        String employeeName = task.getEmployee() != null ? safe(task.getEmployee().getName()) : "Employee";
        String managerName = task.getManager() != null ? safe(task.getManager().getName()) : "Your Manager";
        return "Hello " + employeeName + ",\n\n"
                + "You have been assigned a new task by " + managerName + ".\n\n"
                + "Task: " + task.getTitle() + "\n"
                + "Description: " + safe(task.getDescription()) + "\n"
                + "Due Date: " + (task.getDueDate() != null ? task.getDueDate().toString() : "Not specified") + "\n"
                + "Manager's Notes: " + safe(task.getManagerNotes()) + "\n\n"
                + "Please log in to the system to view and update this task.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildTaskAssignmentManagerMessage(com.example.appraisal_system.entity.Task task) {
        String employeeName = task.getEmployee() != null ? safe(task.getEmployee().getName()) : "An employee";
        String managerName = task.getManager() != null ? safe(task.getManager().getName()) : "Manager";
        return "Hello " + managerName + ",\n\n"
                + "You have successfully assigned a task to " + employeeName + ".\n\n"
                + "Task: " + task.getTitle() + "\n"
                + "Description: " + safe(task.getDescription()) + "\n"
                + "Due Date: " + (task.getDueDate() != null ? task.getDueDate().toString() : "Not specified") + "\n\n"
                + "You can track the task progress in the system.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildTaskCompletionMessage(com.example.appraisal_system.entity.Task task) {
        String employeeName = task.getEmployee() != null ? safe(task.getEmployee().getName()) : "An employee";
        String managerName = task.getManager() != null ? safe(task.getManager().getName()) : "Manager";
        return "Hello " + managerName + ",\n\n"
                + employeeName + " has completed the assigned task.\n\n"
                + "Task: " + task.getTitle() + "\n"
                + "Completion Time: " + (task.getCompletedAt() != null ? task.getCompletedAt().toString() : "Just now") + "\n"
                + "Employee Notes: " + safe(task.getEmployeeNotes()) + "\n\n"
                + "Please review the completion in the system.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildTaskCompletionEmployeeMessage(com.example.appraisal_system.entity.Task task) {
        String employeeName = task.getEmployee() != null ? safe(task.getEmployee().getName()) : "Employee";
        return "Hello " + employeeName + ",\n\n"
                + "Your task completion has been recorded.\n\n"
                + "Task: " + task.getTitle() + "\n"
                + "Status: COMPLETED\n"
                + "Completed At: " + (task.getCompletedAt() != null ? task.getCompletedAt().toString() : "Just now") + "\n\n"
                + "Your manager will review your submission. Great work!\n\n"
                + "Thanks,\nAppraisal System";
    }

    private String buildTaskNotificationMessage(com.example.appraisal_system.entity.Task task) {
        String employeeName = task.getEmployee() != null ? safe(task.getEmployee().getName()) : "Employee";
        return "Hello " + employeeName + ",\n\n"
                + "This is a reminder about your assigned task.\n\n"
                + "Task: " + task.getTitle() + "\n"
                + "Description: " + safe(task.getDescription()) + "\n"
                + "Due Date: " + (task.getDueDate() != null ? task.getDueDate().toString() : "Not specified") + "\n\n"
                + "Please complete this task by the due date.\n\n"
                + "Thanks,\nAppraisal System";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public void sendWelcomeCredentialsEmail(String name, String email, String role, String temporaryPassword, boolean mustChangePassword) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping welcome credential email.");
            return;
        }
        if (!hasText(email)) {
            return;
        }

        String userName = hasText(name) ? safe(name) : "User";
        String userRole = hasText(role) ? safe(role) : "USER";
        String body = "Hello " + userName + ",\n\n"
                + "Your account has been created in Appraisal System.\n"
                + "Role: " + userRole + "\n"
                + "Temporary Password: " + safe(temporaryPassword) + "\n\n"
                + (mustChangePassword
                ? "Please change your password immediately after login.\n\n"
                : "")
                + "Thanks,\nAppraisal System";

        sendEmail(email, "Welcome to Appraisal System", body);
    }

    public void sendPasswordChangedEmail(String name, String email, String role) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping password changed email.");
            return;
        }
        if (!hasText(email)) {
            return;
        }

        String userName = hasText(name) ? safe(name) : "User";
        String userRole = hasText(role) ? safe(role) : "USER";
        String body = "Hello " + userName + ",\n\n"
                + "Your password has been changed successfully for your " + userRole + " account.\n"
                + "If you did not perform this action, contact HR/admin immediately.\n\n"
                + "Thanks,\nAppraisal System";

        sendEmail(email, "Password Changed", body);
    }

    public void sendSelfAppraisalSubmittedEmail(com.example.appraisal_system.entity.SelfEvaluation evaluation) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping self-appraisal submitted email.");
            return;
        }

        Employee employee = evaluation.getEmployee();
        if (employee != null) {
            Manager manager = employee.getManager();
            if (manager != null && hasText(manager.getEmail())) {
                String employeeName = safe(employee.getName());
                String managerName = safe(manager.getName());
                String cycleName = evaluation.getCycle() != null ? safe(evaluation.getCycle().getName()) : "N/A";
                String submissionDate = java.time.LocalDate.now().toString();

                String achievements = safe(evaluation.getAchievements());
                String improvements = safe(evaluation.getImprovements());

                String subject = "Employee Self-Appraisal Submitted";
                String body = "Hello " + managerName + ",\n\n"
                        + employeeName + " has successfully submitted their self-appraisal.\n\n"
                        + "Appraisal Details:\n"
                        + "--------------------------------------------------------\n"
                        + "Name: " + employeeName + "\n"
                        + "Cycle: " + cycleName + "\n"
                        + "Date: " + submissionDate + "\n"
                        + "Descriptions/Achievements:\n" + achievements + "\n\n"
                        + "Areas of Improvement:\n" + improvements + "\n"
                        + "--------------------------------------------------------\n\n"
                        + "Please log into the Appraisal System to review the full details.\n\n"
                        + "Thanks,\nAppraisal System";

                sendEmail(manager.getEmail(), subject, body);
            }
        }
    }

    public void sendAppraisalCycleReleasedEmail(com.example.appraisal_system.entity.AppraisalCycle cycle, java.util.List<Employee> employees, java.util.List<Manager> managers) {
        if (!mailEnabled) {
            log.info("SMTP notifications are disabled. Skipping cycle release emails.");
            return;
        }

        String cycleName = safe(cycle.getName());
        String startDate = cycle.getStartDate() != null ? cycle.getStartDate().toString() : "TBD";
        String endDate = cycle.getEndDate() != null ? cycle.getEndDate().toString() : "TBD";

        String subject = "New Appraisal Cycle Released: " + cycleName;
        String bodyBase = "A new Appraisal Cycle has been released by HR.\n\n"
                        + "Cycle Details:\n"
                        + "--------------------------------------------------------\n"
                        + "Cycle Name: " + cycleName + "\n"
                        + "Start Date: " + startDate + "\n"
                        + "End Date: " + endDate + "\n"
                        + "--------------------------------------------------------\n\n"
                        + "Please log into the Appraisal System for more details.\n\n"
                        + "Thanks,\nAppraisal System";

        // Broadcast to employees
        if (employees != null) {
            for (Employee emp : employees) {
                if (hasText(emp.getEmail())) {
                    String body = "Hello " + safe(emp.getName()) + ",\n\n" + bodyBase;
                    sendEmail(emp.getEmail(), subject, body);
                }
            }
        }

        // Broadcast to managers
        if (managers != null) {
            for (Manager mgr : managers) {
                if (hasText(mgr.getEmail())) {
                    String body = "Hello " + safe(mgr.getName()) + ",\n\n" + bodyBase;
                    sendEmail(mgr.getEmail(), subject, body);
                }
            }
        }
    }
}
