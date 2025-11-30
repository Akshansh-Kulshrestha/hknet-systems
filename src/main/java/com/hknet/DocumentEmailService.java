package com.hknet;

import java.util.ArrayList;
import java.util.List;

public class DocumentEmailService {

    private List<EmailMetaData> emailAuditLog = new ArrayList<>();
    private int emailIdCounter = 1000;

    public EmailMetaData emailDocument(Document document,
                                       Employee employee,
                                       String recipient) {

        EmailMetaData.validateEmailFormat(recipient);

        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        if (!employee.isLoggedIn()) {
            throw new IllegalArgumentException("Employee must be logged in");
        }

        // Check access using your OCL 6 logic
        document.canEmployeeAccess(employee);

        EmailMetaData emailData = new EmailMetaData(
                emailIdCounter++,
                employee.getEmail(),
                recipient,
                "Document: " + document.getTitle(),
                document.getDocumentId(),
                employee.getEmployeeId()
        );

        emailData.validate();
        emailData.markAsSent();
        emailAuditLog.add(emailData);

        return emailData;
    }

    public List<EmailMetaData> getAuditLog() {
        return new ArrayList<>(emailAuditLog);
    }
}
