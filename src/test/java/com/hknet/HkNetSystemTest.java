// File: src/test/java/com/hknet/HkNetSystemTest.java
// Integration tests for HkNetSystem facade

package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * HkNetSystem Test Class
 * Tests integration of all components
 */
class HkNetSystemTest {
    
    private HkNetSystem system;
    private Employee employee;
    private Document testDoc;
    
    @BeforeEach
    void setUp() {
        system = new HkNetSystem();
        employee = new Employee(1, "john", "pass123",
                               "John Doe", "Marketing", "john@hknet.com");
        employee.setEmail("testuser@hknet.com");
        employee.login("testuser", "pass123");
        
        testDoc = new Document(1, "Project Report",
                              "Comprehensive project report with details",
                              "Project Alpha", "John", Document.AccessLevel.INTERNAL);
    }
    
    /**
     * Test 1: System initializes correctly
     */
    @Test
    void testSystemInitialization() {
        assertNotNull(system.getKnowledgeBase(),
                     "Knowledge base should be initialized");
        assertNotNull(system.getSearchEngine(),
                     "Search engine should be initialized");
        assertNotNull(system.getNotificationService(),
                     "Notification service should be initialized");
    }
    
    /**
     * Test 2: Employee login through system
     */
    @Test
    void testEmployeeLoginThroughSystem() {
        boolean loginSuccess = system.employeeLogin(employee, "john", "pass123");
        
        assertTrue(loginSuccess, "Employee login should succeed");
        assertEquals(employee, system.getCurrentEmployee(),
                    "Current employee should be set after login");
    }
    
    /**
     * Test 3: Invalid login fails
     */
    @Test
    void testInvalidLoginFails() {
        boolean loginSuccess = system.employeeLogin(employee, "john", "wrongpass");
        
        assertFalse(loginSuccess, "Login with wrong password should fail");
        assertNull(system.getCurrentEmployee(),
                  "Current employee should remain null after failed login");
    }
    
    /**
     * Test 4: Add document to system
     */
    @Test
    void testAddDocumentToSystem() {
        system.addDocument(testDoc);
        
        assertEquals(1, system.getTotalDocuments(),
                    "Total documents should be 1");
        assertTrue(system.getAllDocuments().contains(testDoc),
                  "Document should be in system");
    }
    
    /**
     * Test 5: Search documents requires login
     */
    @Test
    void testSearchRequiresLogin() {
        system.addDocument(testDoc);
        
        assertThrows(IllegalArgumentException.class,
                    () -> system.searchDocuments("project"),
                    "Search without login should throw exception");
    }
    
    /**
     * Test 6: Complete workflow - login, add docs, search
     */
    @Test
    void testCompleteWorkflow() {
        // Add documents
        system.addDocument(testDoc);
        system.addDocument(new Document(2, "Budget Sheet",
                                       "Financial data and projections",
                                       "Project Alpha", "Jane", Document.AccessLevel.INTERNAL));
        
        // Login
        assertTrue(system.employeeLogin(employee, "john", "pass123"),
                  "Login should succeed");
        
        // Search
        List<Document> results = system.searchDocuments("project");
        
        assertEquals(2, results.size(),
                    "Should find 2 documents with 'project'");
    }
    
    /**
     * Test 7: Employee logout
     */
    @Test
    void testEmployeeLogout() {
        system.employeeLogin(employee, "john", "pass123");
        assertNotNull(system.getCurrentEmployee());
        
        system.employeeLogout();
        assertNull(system.getCurrentEmployee(),
                  "Current employee should be null after logout");
    }
    
    /**
     * Test 8: Observer notifications
     */
    @Test
    void testObserverNotifications() {
        system.addDocument(testDoc);
        
        int notificationCount = system.getNotificationService().getNotificationCount();
        assertTrue(notificationCount > 0,
                  "Notification should be recorded when document added");
    }
    
    /**
     * Test 9: Search by project
     */
    @Test
    void testSearchByProject() {
        system.addDocument(testDoc);
        system.addDocument(new Document(2, "Design Doc",
                                       "UI/UX design specifications",
                                       "Project Beta", "Jane", Document.AccessLevel.INTERNAL));
        
        system.employeeLogin(employee, "john", "pass123");
        
        List<Document> results = system.searchByProject("Project Alpha");
        
        assertEquals(1, results.size(),
                    "Should find 1 document for Project Alpha");
    }
    
    /**
     * Test 10: Multiple documents and searches
     */
    @Test
    void testMultipleDocumentsAndSearches() {
        // Add multiple documents
        for (int i = 1; i <= 5; i++) {
            Document doc = new Document(i, "Document " + i,
                                       "Content for document " + i,
                                       "ProjectX", "Author" + i,
                                    Document.AccessLevel.INTERNAL);
            system.addDocument(doc);
        }
        
        assertEquals(5, system.getTotalDocuments(),
                    "Should have 5 documents");
        
        // Login and search
        system.employeeLogin(employee, "john", "pass123");
        List<Document> results = system.searchByProject("ProjectX");
        
        assertEquals(5, results.size(),
                    "Should find all 5 documents");
    }
}
