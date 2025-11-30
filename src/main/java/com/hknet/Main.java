// File: src/main/java/com/hknet/Main.java
// Main entry point demonstrating the system

package com.hknet;

import java.util.List;

/**
 * Main Class
 * Demonstrates the hk.net Knowledge Management System
 * Shows typical use cases and operations
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   HK.net Knowledge Management System    ");
        System.out.println("========================================\n");
        
        // Initialize system
        HkNetSystem system = new HkNetSystem();
        
        // Create employees
        Employee emp1 = new Employee(1, "john_smith", "password123", 
                                     "John Smith", "Marketing","john@hknet.com");
        Employee emp2 = new Employee(2, "sarah_jones", "secure456", 
                                     "Sarah Jones", "Operations", "sarah@hknet.com");
        
        System.out.println("\n--- STEP 1: Create Sample Documents ---");
        // Add sample documents
        Document doc1 = new Document(101, "Project Proposal 2024", 
                                     "Detailed proposal for Q1 marketing campaign",
                                     "Campaign Q1", "John Smith", Document.AccessLevel.INTERNAL);
        Document doc2 = new Document(102, "Budget Analysis", 
                                     "Complete budget breakdown and analysis",
                                     "Campaign Q1", "Sarah Jones", Document.AccessLevel.INTERNAL);
        Document doc3 = new Document(103, "Client Meeting Notes", 
                                     "Discussion notes from client X presentation",
                                     "Project X", "John Smith", Document.AccessLevel.INTERNAL);
        
        try {
            system.addDocument(doc1);
            system.addDocument(doc2);
            system.addDocument(doc3);
        } catch (Exception e) {
            System.err.println("Error adding documents: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 2: Employee Login ---");
        // Test login
        if (system.employeeLogin(emp1, "john_smith", "password123")) {
            System.out.println("Login successful for " + emp1.getFullName());
        } else {
            System.out.println("Login failed for " + emp1.getFullName());
        }
        
        System.out.println("\n--- STEP 3: Search Documents ---");
        // Test search with valid keyword
        try {
            List<Document> results = system.searchDocuments("campaign");
            System.out.println("Found " + results.size() + " documents matching 'campaign':");
            for (Document doc : results) {
                System.out.println("  - " + doc.getTitle());
            }
        } catch (Exception e) {
            System.err.println("Search error: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 4: Test OCL Constraint (Invalid Search) ---");
        // Test OCL constraint: keyword must be >= 3 characters
        try {
            List<Document> results = system.searchDocuments("ab");
            System.out.println("Found documents");
        } catch (IllegalArgumentException e) {
            System.out.println("OCL Constraint Validation: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 5: Search by Project ---");
        // Search by project
        try {
            List<Document> results = system.searchByProject("Campaign Q1");
            System.out.println("Documents in 'Campaign Q1': " + results.size());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 6: Add More Documents (Test Observer) ---");
        // Add another document to trigger observer notification
        Document doc4 = new Document(104, "Meeting Minutes", 
                                     "Key action items from team meeting",
                                     "Campaign Q1", "Sarah Jones", Document.AccessLevel.INTERNAL);
        try {
            system.addDocument(doc4);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 7: Test OCL Constraint (Invalid Document) ---");
        // Test OCL constraint: document title cannot be empty
        try {
            Document invalidDoc = new Document(105, "", "Some content", "Project", "Author", Document.AccessLevel.INTERNAL);
            invalidDoc.validate();
        } catch (IllegalArgumentException e) {
            System.out.println("OCL Constraint Validation: " + e.getMessage());
        }
        
        System.out.println("\n--- STEP 8: Employee Logout ---");
        system.employeeLogout();
        System.out.println("Employee logged out");
        
        System.out.println("\n--- STEP 9: Test Login Validation ---");
        // Test login with wrong password
        if (!system.employeeLogin(emp2, "sarah_jones", "wrongpassword")) {
            System.out.println("Login failed - Incorrect password");
        }
        
        System.out.println("\n--- STEP 10: System Status ---");
        system.printSystemStatus();
        
        System.out.println("\n--- Notification Log ---");
        system.getNotificationService().printNotifications();
        
        System.out.println("========================================");
        System.out.println("   Demo Completed Successfully           ");
        System.out.println("========================================");
    }
}