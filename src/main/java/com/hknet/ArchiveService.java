package com.hknet;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing document archival operations
 */
public class ArchiveService {
    
    private List<ArchiveRecord> globalArchiveLog;
    private KnowledgeBase knowledgeBase;
    private int recordIdCounter;
    
    public ArchiveService(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
        this.globalArchiveLog = new ArrayList<>();
        this.recordIdCounter = 5000;
    }
    
    /**
     * Archive a document through service
     */
    public void archiveDocument(Document document, 
                               Employee employee,
                               String reason) 
            throws IllegalArgumentException {
        
        document.archiveDocument(reason, employee);
        
        // Add to global log
        ArchiveRecord record = new ArchiveRecord(
            recordIdCounter++,
            document.getDocumentId(),
            employee.getEmployeeId(),
            employee.getFullName(),
            LocalDateTime.now(),
            ArchiveRecord.ArchiveAction.ARCHIVED,
            reason
        );
        globalArchiveLog.add(record);
    }
    
    /**
     * Restore a document through service
     */
    public void restoreDocument(Document document, 
                               Employee employee) 
            throws IllegalArgumentException {
        
        document.restoreFromArchive(employee);
        
        // Add to global log
        ArchiveRecord record = new ArchiveRecord(
            recordIdCounter++,
            document.getDocumentId(),
            employee.getEmployeeId(),
            employee.getFullName(),
            LocalDateTime.now(),
            ArchiveRecord.ArchiveAction.RESTORED,
            "Restored from archive"
        );
        record.setDaysArchived((int) document.getDaysSinceArchive());
        globalArchiveLog.add(record);
    }
    
    /**
     * Get all archived documents
     */
    public List<Document> getArchivedDocuments() {
        return knowledgeBase.getAllDocuments()
            .stream()
            .filter(Document::isArchived)
            .collect(Collectors.toList());
    }
    
    /**
     * Get archived documents eligible for restoration
     */
    public List<Document> getRestorationEligible() {
        return knowledgeBase.getAllDocuments()
            .stream()
            .filter(Document::isEligibleForRestoration)
            .collect(Collectors.toList());
    }
    
    /**
     * Get archive activity report
     */
    public void printArchiveReport() {
        System.out.println("\n=== Archive Activity Report ===");
        System.out.println("Total archived documents: " + getArchivedDocuments().size());
        System.out.println("Eligible for restoration: " + getRestorationEligible().size());
        System.out.println("\n--- Archive History ---");
        
        for (ArchiveRecord record : globalArchiveLog) {
            System.out.println(record.toString());
        }
        System.out.println("=============================\n");
    }
    
    public List<ArchiveRecord> getGlobalArchiveLog() {
        return new ArrayList<>(globalArchiveLog);
    }
}
