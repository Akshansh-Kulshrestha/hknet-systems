package com.hknet;

import java.time.LocalDateTime;

/**
 * Represents an archive action record for audit trail
 */
public class ArchiveRecord {
    
    private int recordId;
    private int documentId;
    private int employeeId;
    private String employeeName;
    private LocalDateTime actionDate;
    private String actionType; // ARCHIVED or RESTORED
    private String reason;
    private int daysArchived;
    
    public enum ArchiveAction {
        ARCHIVED,
        RESTORED
    }
    
    public ArchiveRecord(int recordId, int documentId, int employeeId,
                        String employeeName, LocalDateTime actionDate,
                        ArchiveAction actionType, String reason) {
        this.recordId = recordId;
        this.documentId = documentId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.actionDate = actionDate;
        this.actionType = actionType.name();
        this.reason = reason;
        this.daysArchived = 0;
    }
    
    // Getters
    public int getRecordId() { return recordId; }
    public int getDocumentId() { return documentId; }
    public int getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public LocalDateTime getActionDate() { return actionDate; }
    public String getActionType() { return actionType; }
    public String getReason() { return reason; }
    public int getDaysArchived() { return daysArchived; }
    
    public void setDaysArchived(int days) {
        this.daysArchived = days;
    }
    
    @Override
    public String toString() {
        return String.format("ArchiveRecord{id=%d, doc=%d, action=%s, by=%s, date=%s}",
                           recordId, documentId, actionType, employeeName, actionDate);
    }
}
