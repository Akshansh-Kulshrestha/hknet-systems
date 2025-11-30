// File: src/main/java/com/hknet/HkNetSystem.java
// Facade class providing unified interface to the system

package com.hknet;

import java.util.List;

/**
 * HkNetSystem Class (Facade Pattern)
 * Provides a simplified interface to the complex hk.net subsystem
 * Coordinates interactions between Employee, KnowledgeBase, and SearchEngine
 * 
 * This is the main entry point for system operations
 */
public class HkNetSystem {
    private KnowledgeBase knowledgeBase;
    private SearchEngine searchEngine;
    private NotificationService notificationService;
    private Employee currentEmployee;
    
    /**
     * Constructor for HkNetSystem
     */
    public HkNetSystem() {
        this.knowledgeBase = new KnowledgeBase();
        this.searchEngine = new SearchEngine(knowledgeBase);
        this.notificationService = new NotificationService("HkNetNotificationService");
        this.currentEmployee = null;
        
        // Attach notification service as observer
        knowledgeBase.attach(notificationService);
        System.out.println("HkNetSystem initialized successfully");
    }
    
    /**
     * Employee login operation
     * @param employee Employee to login
     * @param username Username
     * @param password Password
     * @return true if login successful, false otherwise
     */
    public boolean employeeLogin(Employee employee, String username, String password) {
        if (employee == null) {
            System.err.println("Employee cannot be null");
            return false;
        }
        
        if (employee.login(username, password)) {
            this.currentEmployee = employee;
            return true;
        }
        return false;
    }
    
    /**
     * Employee logout operation
     */
    public void employeeLogout() {
        if (currentEmployee != null) {
            currentEmployee.logout();
            currentEmployee = null;
        }
    }
    
    /**
     * Search documents by keyword
     * @param keyword Search keyword
     * @return List of matching documents
     */
    public List<Document> searchDocuments(String keyword) {
        if (currentEmployee == null) {
            throw new IllegalArgumentException("No employee logged in");
        }
        return searchEngine.searchByKeyword(keyword, currentEmployee);
    }
    
    /**
     * Search documents by project
     * @param projectName Project name
     * @return List of documents for the project
     */
    public List<Document> searchByProject(String projectName) {
        if (currentEmployee == null) {
            throw new IllegalArgumentException("No employee logged in");
        }
        return searchEngine.searchByProject(projectName, currentEmployee);
    }
    
    /**
     * Add document to knowledge base
     * @param document Document to add
     */
    public void addDocument(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null");
        }
        knowledgeBase.addDocument(document);
    }
    
    /**
     * Get all documents in knowledge base
     * @return List of all documents
     */
    public List<Document> getAllDocuments() {
        return knowledgeBase.getAllDocuments();
    }
    
    /**
     * Get total documents count
     * @return Number of documents
     */
    public int getTotalDocuments() {
        return knowledgeBase.getTotalDocuments();
    }
    
    /**
     * Get current logged-in employee
     * @return Current employee or null if none logged in
     */
    public Employee getCurrentEmployee() {
        return currentEmployee;
    }
    
    /**
     * Get notification service for checking notifications
     * @return NotificationService instance
     */
    public NotificationService getNotificationService() {
        return notificationService;
    }
    
    /**
     * Get search engine
     * @return SearchEngine instance
     */
    public SearchEngine getSearchEngine() {
        return searchEngine;
    }
    
    /**
     * Get knowledge base
     * @return KnowledgeBase instance
     */
    public KnowledgeBase getKnowledgeBase() {
        return knowledgeBase;
    }
    
    /**
     * System status report
     */
    public void printSystemStatus() {
        System.out.println("\n=== HkNetSystem Status Report ===");
        System.out.println("Total Documents: " + getTotalDocuments());
        System.out.println("Current Employee: " + 
                          (currentEmployee != null ? currentEmployee.getFullName() : "None"));
        System.out.println("Notification Service: " + notificationService.getNotificationCount() + 
                          " notifications");
        System.out.println("================================\n");
    }
    
    @Override
    public String toString() {
        return "HkNetSystem{" +
                "documents=" + knowledgeBase.getTotalDocuments() +
                ", currentEmployee=" + (currentEmployee != null ? currentEmployee.getFullName() : "None") +
                ", notifications=" + notificationService.getNotificationCount() +
                '}';
    }
}