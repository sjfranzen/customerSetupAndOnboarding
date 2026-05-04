// EmailService.java
package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.Job;
import com.outputjob.tracker.entity.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    private static final String FROM_EMAIL = "noreply@outputjobtracker.com";
    private static final String[] ADMIN_EMAILS = {"admin@yourcompany.com"};
    
    /**
     * Send notification when file is received
     */
    public void sendFileReceivedNotification(JobExecution execution) {
        try {
            String subject = String.format("File Received: %s - %s", 
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());
            
            String body = buildEmailBody(
                "File Received Successfully",
                String.format(
                    "The file for output job '%s' has been received and is ready for processing.\n\n" +
                    "Customer: %s\n" +
                    "Job: %s\n" +
                    "Filename: %s\n" +
                    "Received At: %s\n" +
                    "Service Level: %s",
                    execution.getJob().getJobName(),
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    execution.getActualFilename(),
                    execution.getFileReceivedAt().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a")),
                    execution.getJob().getServiceLevel().getName()
                )
            );
            
            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send file received notification: " + e.getMessage());
        }
    }
    
    /**
     * Send notification when file is late
     */
    public void sendLateFileNotification(JobExecution execution) {
        try {
            String subject = String.format("ALERT: Late File - %s - %s", 
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());
            
            String body = buildEmailBody(
                "Late File Alert",
                String.format(
                    "⚠️ WARNING: Expected file has not been received.\n\n" +
                    "Customer: %s\n" +
                    "Job: %s\n" +
                    "Expected Filename: %s\n" +
                    "Expected Date: %s\n" +
                    "Service Level: %s\n" +
                    "Status: %s\n\n" +
                    "Please follow up immediately to ensure timely delivery.",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    execution.getExpectedFilename(),
                    execution.getExecutionDate(),
                    execution.getJob().getServiceLevel().getName(),
                    execution.getStatus()
                )
            );
            
            // Send to both customer and admins
            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body, true);
            sendEmailToAdmins(subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send late file notification: " + e.getMessage());
        }
    }
    
    /**
     * Send notification when job status changes
     */
    public void sendStatusChangeNotification(JobExecution execution, String oldStatus, String newStatus) {
        try {
            String subject = String.format("Status Update: %s - %s", 
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());
            
            String body = buildEmailBody(
                "Job Status Update",
                String.format(
                    "The status of your print job has been updated.\n\n" +
                    "Customer: %s\n" +
                    "Job: %s\n" +
                    "Previous Status: %s\n" +
                    "New Status: %s\n" +
                    "Current Stage: %s\n" +
                    "Updated At: %s",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    oldStatus,
                    newStatus,
                    execution.getCurrentStage() != null ? execution.getCurrentStage() : "N/A",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a"))
                )
            );
            
            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send status change notification: " + e.getMessage());
        }
    }
    
    /**
     * Send notification when job is completed
     */
    public void sendJobCompletedNotification(JobExecution execution) {
        try {
            String subject = String.format("Job Completed: %s - %s", 
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());
            
            String body = buildEmailBody(
                "Job Completed Successfully",
                String.format(
                    "✅ Your output job has been completed successfully!\n\n" +
                    "Customer: %s\n" +
                    "Job: %s\n" +
                    "Completed At: %s\n" +
                    "Service Level: %s\n\n" +
                    "Thank you for your business!",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a")),
                    execution.getJob().getServiceLevel().getName()
                )
            );
            
            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send job completed notification: " + e.getMessage());
        }
    }
    
    /**
     * Send notification when error occurs
     */
    public void sendErrorNotification(JobExecution execution, String errorMessage) {
        try {
            String subject = String.format("ERROR: %s - %s", 
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());
            
            String body = buildEmailBody(
                "Job Error Alert",
                String.format(
                    "❌ An error has occurred with your output job.\n\n" +
                    "Customer: %s\n" +
                    "Job: %s\n" +
                    "Error: %s\n" +
                    "Occurred At: %s\n\n" +
                    "Our team has been notified and will contact you shortly.",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    errorMessage,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a"))
                )
            );
            
            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body, true);
            sendEmailToAdmins(subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send error notification: " + e.getMessage());
        }
    }
    
    /**
     * Send daily summary report
     */
    public void sendDailySummaryReport(DailySummary summary) {
        try {
            String subject = String.format("Daily Summary Report - %s", summary.getDate());
            
            String body = buildEmailBody(
                "Daily Summary Report",
                String.format(
                    "Here's your daily summary for %s:\n\n" +
                    "📊 Statistics:\n" +
                    "Total Jobs: %d\n" +
                    "Completed: %d\n" +
                    "In Progress: %d\n" +
                    "Pending: %d\n" +
                    "Errors: %d\n\n" +
                    "📈 Performance:\n" +
                    "On-Time Rate: %.1f%%\n" +
                    "Average Processing Time: %.1f hours\n\n" +
                    "⚠️ Attention Required:\n" +
                    "Late Files: %d\n" +
                    "Failed Jobs: %d",
                    summary.getDate(),
                    summary.getTotalJobs(),
                    summary.getCompletedJobs(),
                    summary.getInProgressJobs(),
                    summary.getPendingJobs(),
                    summary.getErrorJobs(),
                    summary.getOnTimeRate(),
                    summary.getAvgProcessingTime(),
                    summary.getLateFiles(),
                    summary.getFailedJobs()
                )
            );
            
            sendEmailToAdmins(subject, body, true);
        } catch (Exception e) {
            System.err.println("Failed to send daily summary: " + e.getMessage());
        }
    }
    
    /**
     * Send email to specific recipient
     */
    private void sendEmail(String to, String subject, String body, boolean isHtml) throws MessagingException {
        if (to == null || to.isEmpty()) {
            System.err.println("Cannot send email: recipient email is null or empty");
            return;
        }
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
        helper.setFrom(FROM_EMAIL);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, isHtml);
        
        mailSender.send(message);
    }
    
    /**
     * Send email to administrators
     */
    private void sendEmailToAdmins(String subject, String body, boolean isHtml) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
        helper.setFrom(FROM_EMAIL);
        helper.setTo(ADMIN_EMAILS);
        helper.setSubject(subject);
        helper.setText(body, isHtml);
        
        mailSender.send(message);
    }
    
    /**
     * Build HTML email body with template
     */
    private String buildEmailBody(String title, String content) {
        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head><style>" +
            "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
            ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
            ".header { background-color: #2563eb; color: white; padding: 20px; text-align: center; }" +
            ".content { background-color: #f9fafb; padding: 20px; border: 1px solid #e5e7eb; }" +
            ".footer { text-align: center; padding: 20px; color: #6b7280; font-size: 12px; }" +
            "</style></head>" +
            "<body>" +
            "<div class='container'>" +
            "<div class='header'><h2>%s</h2></div>" +
            "<div class='content'><pre style='white-space: pre-wrap; font-family: Arial, sans-serif;'>%s</pre></div>" +
            "<div class='footer'>Output Job Tracker System<br/>This is an automated message, please do not reply.</div>" +
            "</div>" +
            "</body>" +
            "</html>",
            title, content
        );
    }
}

// DailySummary.java DTO
package com.outputjob.tracker.service;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DailySummary {
    private LocalDate date;
    private int totalJobs;
    private int completedJobs;
    private int inProgressJobs;
    private int pendingJobs;
    private int errorJobs;
    private int lateFiles;
    private int failedJobs;
    private double onTimeRate;
    private double avgProcessingTime;
}