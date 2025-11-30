package com.hknet;

import java.time.LocalDateTime;
import java.util.Objects;

public class EmailMetaData {

    private int emailId;
    private String sender;
    private String recipient;
    private String subject;
    private LocalDateTime sentDate;
    private EmailStatus status;
    private int documentId;
    private int employeeId;
    private String remarks;

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    public enum EmailStatus {
        PENDING,
        SENT,
        FAILED,
        BOUNCED
    }

    public EmailMetaData(int emailId, String sender, String recipient,
                         String subject, int documentId, int employeeId) {
        this.emailId = emailId;
        this.sender = sender;
        this.recipient = recipient;
        this.subject = subject;
        this.documentId = documentId;
        this.employeeId = employeeId;
        this.sentDate = LocalDateTime.now();
        this.status = EmailStatus.PENDING;
        this.remarks = "";
    }

    /**
     * OCL: inv - sender/recipient match email regex
     */
    public static void validateEmailFormat(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (!email.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
    }

    /**
     * OCL: all invariants checked
     */
    public void validate() {
        if (sentDate == null) {
            throw new IllegalArgumentException("Sent date cannot be null");
        }
        validateEmailFormat(sender);
        validateEmailFormat(recipient);
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
    }

    public void markAsSent() {
        this.status = EmailStatus.SENT;
    }

    public void markAsFailed(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Failure reason required");
        }
        this.status = EmailStatus.FAILED;
        this.remarks = reason;
    }

    public void markAsBounced(String bounceReason) {
        if (bounceReason == null || bounceReason.trim().isEmpty()) {
            throw new IllegalArgumentException("Bounce reason required");
        }
        this.status = EmailStatus.BOUNCED;
        this.remarks = bounceReason;
    }

    // ================= GETTERS =================
    public int getEmailId() {
        return emailId;
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public LocalDateTime getSentDate() {
        return sentDate;
    }

    public EmailStatus getStatus() {
        return status;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getRemarks() {
        return remarks != null ? remarks : "";
    }

    // ================= SETTERS =================
    public void setEmailId(int emailId) {
        this.emailId = emailId;
    }

    public void setSender(String sender) {
        EmailMetaData.validateEmailFormat(sender);
        this.sender = sender;
    }

    public void setRecipient(String recipient) {
        EmailMetaData.validateEmailFormat(recipient);
        this.recipient = recipient;
    }

    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        this.subject = subject;
    }

    public void setSentDate(LocalDateTime sentDate) {
        this.sentDate = sentDate;
    }

    public void setStatus(EmailStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    public void setDocumentId(int documentId) {
        this.documentId = documentId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    // ================= UTILITY METHODS =================
    /**
     * Check if email was successfully sent
     */
    public boolean isSentSuccessfully() {
        return status == EmailStatus.SENT;
    }

    /**
     * Check if email failed or bounced
     */
    public boolean hasFailed() {
        return status == EmailStatus.FAILED || status == EmailStatus.BOUNCED;
    }

    /**
     * Get status display string
     */
    public String getStatusDisplay() {
        switch (status) {
            case PENDING: return "⏳ Pending";
            case SENT: return "✅ Sent";
            case FAILED: return "❌ Failed";
            case BOUNCED: return "↩️ Bounced";
            default: return "❓ Unknown";
        }
    }

    /**
     * Get short summary for logging
     */
    public String getSummary() {
        return String.format("Email #%d: %s → %s [%s]", 
                           emailId, sender, recipient, getStatusDisplay());
    }

    // ================= OVERRIDES =================
    @Override
    public String toString() {
        return String.format(
            "EmailMetadata{" +
            "emailId=%d, sender='%s', recipient='%s', subject='%s', " +
            "sentDate=%s, status=%s, documentId=%d, employeeId=%d, remarks='%s'}",
            emailId, sender, recipient, subject, sentDate, status, 
            documentId, employeeId, remarks);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmailMetaData that = (EmailMetaData) o;
        return emailId == that.emailId &&
               documentId == that.documentId &&
               employeeId == that.employeeId &&
               Objects.equals(sender, that.sender) &&
               Objects.equals(recipient, that.recipient) &&
               Objects.equals(subject, that.subject) &&
               Objects.equals(sentDate, that.sentDate) &&
               status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(emailId, sender, recipient, documentId, employeeId);
    }
}
