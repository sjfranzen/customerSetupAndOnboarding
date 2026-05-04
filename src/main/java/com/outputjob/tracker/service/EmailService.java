package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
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

    public void sendFileReceivedNotification(JobExecution execution) {
        try {
            String subject = String.format("File Received: %s - %s",
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());

            String body = buildEmailBody("File Received Successfully",
                String.format(
                    "The file for output job '%s' has been received.\n\n" +
                    "Customer: %s\nJob: %s\nFilename: %s\nReceived At: %s\nService Level: %s",
                    execution.getJob().getJobName(),
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    execution.getActualFilename(),
                    execution.getFileReceivedAt().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a")),
                    execution.getJob().getServiceLevel().getName()
                ));

            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send file received notification: " + e.getMessage());
        }
    }

    public void sendLateFileNotification(JobExecution execution) {
        try {
            String subject = String.format("ALERT: Late File - %s - %s",
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());

            String body = buildEmailBody("Late File Alert",
                String.format(
                    "Expected file has not been received.\n\n" +
                    "Customer: %s\nJob: %s\nExpected Filename: %s\nExpected Date: %s\nService Level: %s",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    execution.getExpectedFilename(),
                    execution.getExecutionDate(),
                    execution.getJob().getServiceLevel().getName()
                ));

            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body);
            sendEmailToAdmins(subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send late file notification: " + e.getMessage());
        }
    }

    public void sendStatusChangeNotification(JobExecution execution, String oldStatus, String newStatus) {
        try {
            String subject = String.format("Status Update: %s - %s",
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());

            String body = buildEmailBody("Job Status Update",
                String.format(
                    "The status of your print job has been updated.\n\n" +
                    "Customer: %s\nJob: %s\nPrevious Status: %s\nNew Status: %s\nUpdated At: %s",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    oldStatus, newStatus,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a"))
                ));

            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send status change notification: " + e.getMessage());
        }
    }

    public void sendJobCompletedNotification(JobExecution execution) {
        try {
            String subject = String.format("Job Completed: %s - %s",
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());

            String body = buildEmailBody("Job Completed Successfully",
                String.format(
                    "Your output job has been completed.\n\n" +
                    "Customer: %s\nJob: %s\nCompleted At: %s\nService Level: %s",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a")),
                    execution.getJob().getServiceLevel().getName()
                ));

            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send job completed notification: " + e.getMessage());
        }
    }

    public void sendErrorNotification(JobExecution execution, String errorMessage) {
        try {
            String subject = String.format("ERROR: %s - %s",
                execution.getJob().getCustomer().getName(),
                execution.getJob().getJobName());

            String body = buildEmailBody("Job Error Alert",
                String.format(
                    "An error has occurred with your output job.\n\n" +
                    "Customer: %s\nJob: %s\nError: %s\nOccurred At: %s",
                    execution.getJob().getCustomer().getName(),
                    execution.getJob().getJobName(),
                    errorMessage,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a"))
                ));

            sendEmail(execution.getJob().getCustomer().getContactEmail(), subject, body);
            sendEmailToAdmins(subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send error notification: " + e.getMessage());
        }
    }

    public void sendDailySummaryReport(DailySummary summary) {
        try {
            String subject = String.format("Daily Summary Report - %s", summary.getDate());
            String body = buildEmailBody("Daily Summary Report",
                String.format(
                    "Daily summary for %s:\n\nTotal: %d  Completed: %d  In Progress: %d\n" +
                    "Pending: %d  Errors: %d  Late Files: %d\n\nOn-Time Rate: %.1f%%  Avg Processing: %.1fh",
                    summary.getDate(), summary.getTotalJobs(), summary.getCompletedJobs(),
                    summary.getInProgressJobs(), summary.getPendingJobs(), summary.getErrorJobs(),
                    summary.getLateFiles(), summary.getOnTimeRate(), summary.getAvgProcessingTime()
                ));
            sendEmailToAdmins(subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send daily summary: " + e.getMessage());
        }
    }

    private void sendEmail(String to, String subject, String body) throws MessagingException {
        if (to == null || to.isEmpty()) return;
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(FROM_EMAIL);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true);
        mailSender.send(message);
    }

    private void sendEmailToAdmins(String subject, String body) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(FROM_EMAIL);
        helper.setTo(ADMIN_EMAILS);
        helper.setSubject(subject);
        helper.setText(body, true);
        mailSender.send(message);
    }

    private String buildEmailBody(String title, String content) {
        return String.format(
            "<html><body style='font-family:Arial,sans-serif'>" +
            "<h2 style='background:#2563eb;color:white;padding:15px'>%s</h2>" +
            "<pre style='white-space:pre-wrap;font-family:Arial,sans-serif;padding:15px'>%s</pre>" +
            "<p style='color:#6b7280;font-size:12px'>Output Job Tracker — automated message</p>" +
            "</body></html>",
            title, content);
    }
}
