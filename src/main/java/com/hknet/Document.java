// File: src/main/java/com/hknet/Document.java
// Domain class representing a document in the knowledge base

package com.hknet;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Document Class
 * Represents a project document in the hk.net knowledge management system
 * 
 * OCL Constraints:
 * context Document::validate()
 * inv: title.length() > 0
 * inv: content.length() > 0
 * inv: documentId > 0
 * pre: title != null and title.length() > 0
 * post: document is valid
 */
public class Document {
    private int documentId;
    private String title;
    private String content;
    private String projectName;
    private String author;
    private LocalDateTime createdDate;
    private boolean isPublic;
    private boolean isConfidential;
    private String restrictedDepartment;
    private List<Integer> restrictedEmployeeIds;
    // Archival fields
    private boolean isArchived;
    private LocalDateTime archivedDate;
    private int archivedBy; // employeeId
    private String archiveReason;
    private LocalDateTime restoredDate;
    private int restoredBy; // employeeId
    private List<ArchiveRecord> archiveHistory;


    public enum AccessLevel {
    PUBLIC,      // Anyone can access
    INTERNAL,    // Logged-in employees only
    CONFIDENTIAL, // Department restricted
    RESTRICTED   // Specific users only
}

    private AccessLevel accessLevel;
    /**
     * Constructor for Document
     * @param documentId Unique document identifier
     * @param title Document title (must not be empty)
     * @param content Document content (must not be empty)
     * @param projectName Associated project name
     * @param author Document author
     */
    public Document(int documentId, String title, String content, 
                    String projectName, String author, AccessLevel accessLevel) {
        this.documentId = documentId;
        this.title = title;
        this.content = content;
        this.projectName = projectName;
        this.author = author;
        this.createdDate = LocalDateTime.now();
        this.accessLevel = accessLevel;
        this.restrictedEmployeeIds = new ArrayList<>();
        this.isArchived = false;
        this.archiveHistory = new ArrayList<>();


        switch (accessLevel) {
        case PUBLIC:
            this.isPublic = true;
            this.isConfidential = false;
            break;
        case INTERNAL:
            this.isPublic = false;
            this.isConfidential = false;
            break;
        case CONFIDENTIAL:
        case RESTRICTED:
            this.isPublic = false;
            this.isConfidential = true;
            break;
    }

    }
    
    /**
     * Validate document according to OCL constraints
     * @throws IllegalArgumentException if document is invalid
     */
    public void validate() throws IllegalArgumentException {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Document title cannot be empty");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Document content cannot be empty");
        }
        if (documentId <= 0) {
            throw new IllegalArgumentException("Document ID must be positive");
        }
    }
    
    // Getters and Setters
    public int getDocumentId() {
        return documentId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Document{" +
                "id=" + documentId +
                ", title='" + title + '\'' +
                ", project='" + projectName + '\'' +
                ", author='" + author + '\'' +
                ", created=" + createdDate.format(formatter) +
                '}';
    }


public boolean canEmployeeAccess(Employee employee) {
    if (employee == null) {
        throw new IllegalArgumentException("Employee cannot be null");
    }
    if (isPublic) {
        return true;
    }
    if (!employee.isLoggedIn()) {
        throw new IllegalArgumentException("Employee must be logged in to access non-public documents");
    }
    if (!employee.isActive()) {
        throw new IllegalArgumentException("Employee account is not active");
    }
    if (isConfidential && restrictedDepartment != null &&
        !employee.getDepartment().equals(restrictedDepartment)) {
        throw new IllegalArgumentException("Access denied: restricted to " + restrictedDepartment);
    }
    if (accessLevel == AccessLevel.RESTRICTED &&
        !restrictedEmployeeIds.contains(employee.getEmployeeId())) {
        throw new IllegalArgumentException("Access denied: employee not in restricted list");
    }
    return true;
}

public boolean canClientAccess(Client client) {
    if (client == null) {
        throw new IllegalArgumentException("Client cannot be null");
    }
    if (!client.isActive()) {
        throw new IllegalArgumentException("Client account is not active");
    }
    if (isConfidential) {
        throw new IllegalArgumentException("Access denied: confidential for clients");
    }
    if (!isPublic) {
        throw new IllegalArgumentException("Access denied: only public documents available to clients");
    }
    return true;
}

public void addRestrictedEmployee(int employeeId) {
    if (!restrictedEmployeeIds.contains(employeeId)) {
        restrictedEmployeeIds.add(employeeId);
    }
}

public void setDepartmentRestriction(String department) {
    if (department == null || department.trim().isEmpty()) {
        throw new IllegalArgumentException("Department cannot be empty");
    }
    this.restrictedDepartment = department;
}

/**
 * Archive a document
 * OCL Constraints:
 * pre: employee logged in and is manager/admin
 * pre: archiveReason >= 10 chars
 * pre: document not already archived
 * post: isArchived = true
 * post: archivedDate = now(), archivedBy = employee.id
 */
public void archiveDocument(String archiveReason, Employee employee) 
        throws IllegalArgumentException {
    
    // OCL pre-condition: employee not null
    if (employee == null) {
        throw new IllegalArgumentException("Employee cannot be null");
    }
    
    // OCL pre-condition: employee logged in
    if (!employee.isLoggedIn()) {
        throw new IllegalArgumentException("Employee must be logged in to archive");
    }
    
    // OCL pre-condition: management permission
    if (!employee.getDepartment().equals("Management") && 
        !employee.isAdmin()) {
        throw new IllegalArgumentException(
            "Only Management can archive documents");
    }
    
    // OCL pre-condition: valid reason
    if (archiveReason == null || archiveReason.trim().length() < 10) {
        throw new IllegalArgumentException(
            "Archive reason must be at least 10 characters");
    }
    
    // OCL pre-condition: not already archived
    if (this.isArchived) {
        throw new IllegalArgumentException(
            "Document is already archived");
    }
    
    // Perform archival
    this.isArchived = true;
    this.archivedDate = LocalDateTime.now();
    this.archivedBy = employee.getEmployeeId();
    this.archiveReason = archiveReason;
    
    // OCL post: record in archive history
    ArchiveRecord record = new ArchiveRecord(
        archiveHistory.size() + 1,
        this.documentId,
        employee.getEmployeeId(),
        employee.getFullName(),
        this.archivedDate,
        ArchiveRecord.ArchiveAction.ARCHIVED,
        archiveReason
    );
    this.archiveHistory.add(record);
    
    System.out.println("✓ Document archived: " + this.title +
                     " by " + employee.getFullName());
}

/**
 * Restore archived document
 * OCL Constraints:
 * pre: employee logged in and is manager/admin
 * pre: document is archived
 * pre: at least 30 days have passed
 * post: isArchived = false
 * post: restoredDate = now()
 */
public void restoreFromArchive(Employee employee) 
        throws IllegalArgumentException {
    
    // OCL pre-condition: employee validation
    if (employee == null) {
        throw new IllegalArgumentException("Employee cannot be null");
    }
    
    if (!employee.isLoggedIn()) {
        throw new IllegalArgumentException("Employee must be logged in");
    }
    
    // OCL pre-condition: management permission
    if (!employee.getDepartment().equals("Management") && 
        !employee.isAdmin()) {
        throw new IllegalArgumentException(
            "Only Management can restore archived documents");
    }
    
    // OCL pre-condition: must be archived
    if (!this.isArchived) {
        throw new IllegalArgumentException(
            "Document is not archived");
    }
    
    // OCL pre-condition: minimum archive period (30 days)
    long daysSinceArchive = java.time.temporal.ChronoUnit.DAYS
        .between(this.archivedDate, LocalDateTime.now());
    
    if (daysSinceArchive < 30) {
        throw new IllegalArgumentException(
            String.format("Document must remain archived for 30 days. " +
                        "Only %d days have passed", daysSinceArchive));
    }
    
    // Perform restoration
    this.isArchived = false;
    this.restoredDate = LocalDateTime.now();
    this.restoredBy = employee.getEmployeeId();
    
    // OCL post: record in archive history
    ArchiveRecord record = new ArchiveRecord(
        archiveHistory.size() + 1,
        this.documentId,
        employee.getEmployeeId(),
        employee.getFullName(),
        this.restoredDate,
        ArchiveRecord.ArchiveAction.RESTORED,
        "Restored from archive"
    );
    record.setDaysArchived((int) daysSinceArchive);
    this.archiveHistory.add(record);
    
    System.out.println("✓ Document restored: " + this.title +
                     " by " + employee.getFullName());
}

/**
 * Validate archival invariants
 * OCL: all invariants checked
 */
public void validateArchivalInvariants() throws IllegalArgumentException {
    // OCL inv: if archived, must have date
    if (isArchived && archivedDate == null) {
        throw new IllegalArgumentException(
            "Archived document must have archive date");
    }
    
    // OCL inv: if archived, must have employee ID
    if (isArchived && archivedBy <= 0) {
        throw new IllegalArgumentException(
            "Archived document must have archiving employee");
    }
    
    // OCL inv: if archived, must have reason
    if (isArchived && (archiveReason == null || archiveReason.isEmpty())) {
        throw new IllegalArgumentException(
            "Archived document must have archive reason");
    }
    
    // OCL inv: archived date cannot be in future
    if (archivedDate != null && archivedDate.isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException(
            "Archive date cannot be in the future");
    }
}

/**
 * Get archive history
 */
public List<ArchiveRecord> getArchiveHistory() {
    return new ArrayList<>(archiveHistory);
}

/**
 * Get days since archive
 */
public long getDaysSinceArchive() {
    if (!isArchived || archivedDate == null) {
        return 0;
    }
    return java.time.temporal.ChronoUnit.DAYS
        .between(archivedDate, LocalDateTime.now());
}

/**
 * Check if eligible for restoration
 */
public boolean isEligibleForRestoration() {
    return isArchived && getDaysSinceArchive() >= 30;
}

// Add getters for archival fields
public boolean isArchived() { return isArchived; }
public LocalDateTime getArchivedDate() { return archivedDate; }
public int getArchivedBy() { return archivedBy; }
public String getArchiveReason() { return archiveReason; }
public LocalDateTime getRestoredDate() { return restoredDate; }
public int getRestoredBy() { return restoredBy; }

}