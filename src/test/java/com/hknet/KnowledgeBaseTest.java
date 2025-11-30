// File: src/test/java/com/hknet/KnowledgeBaseTest.java
// Unit tests for KnowledgeBase class

package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * KnowledgeBase Test Class
 * Tests document management and Observer pattern
 */
class KnowledgeBaseTest {
    
    private KnowledgeBase knowledgeBase;
    private NotificationService notificationService;
    private Document testDoc;
    
    @BeforeEach
    void setUp() {
        knowledgeBase = new KnowledgeBase();
        notificationService = new NotificationService("TestNotificationService");
        knowledgeBase.attach(notificationService);
        testDoc = new Document(1, "Test Document", "Test content",
                              "Test Project", "Test Author", Document.AccessLevel.INTERNAL);
    }
    
    /**
     * Test 1: Add valid document succeeds
     * OCL: post - documents->includes(document)
     */
    @Test
    void testAddValidDocumentSucceeds() {
        knowledgeBase.addDocument(testDoc);
        
        assertEquals(1, knowledgeBase.getTotalDocuments(),
                    "Document count should be 1");
        assertTrue(knowledgeBase.getAllDocuments().contains(testDoc),
                  "Document should be in knowledge base");
    }
    
    /**
     * Test 2: Add document with empty title fails
     * OCL: inv - title.length() > 0
     */
    @Test
    void testAddDocumentWithEmptyTitleFails() {
        Document invalidDoc = new Document(2, "", "Content",
                                          "Project", "Author", Document.AccessLevel.INTERNAL);
        assertThrows(IllegalArgumentException.class,
                    () -> knowledgeBase.addDocument(invalidDoc),
                    "Document with empty title should fail validation");
    }
    
    /**
     * Test 3: Add document with empty content fails
     * OCL: inv - content.length() > 0
     */
    @Test
    void testAddDocumentWithEmptyContentFails() {
        Document invalidDoc = new Document(3, "Title", "",
                                          "Project", "Author", Document.AccessLevel.INTERNAL);
        assertThrows(IllegalArgumentException.class,
                    () -> knowledgeBase.addDocument(invalidDoc),
                    "Document with empty content should fail validation");
    }
    
    /**
     * Test 4: Null document cannot be added
     * OCL: pre - document != null
     */
    @Test
    void testAddNullDocumentFails() {
        assertThrows(IllegalArgumentException.class,
                    () -> knowledgeBase.addDocument(null),
                    "Null document should throw exception");
    }
    
    /**
     * Test 5: Duplicate document IDs not allowed
     * OCL: inv - documents->isUnique(id)
     */
    @Test
    void testDuplicateDocumentIdNotAllowed() {
        knowledgeBase.addDocument(testDoc);
        
        Document duplicateDoc = new Document(1, "Different Title", "Content",
                                            "Project", "Author", Document.AccessLevel.INTERNAL);
        assertThrows(IllegalArgumentException.class,
                    () -> knowledgeBase.addDocument(duplicateDoc),
                    "Duplicate document ID should not be allowed");
    }
    
    /**
     * Test 6: Search documents by project name
     */
    @Test
    void testGetDocumentsByProject() {
        Document doc1 = new Document(1, "Doc1", "Content1",
                                    "Project A", "Author1",Document.AccessLevel.INTERNAL);
        Document doc2 = new Document(2, "Doc2", "Content2",
                                    "Project B", "Author2", Document.AccessLevel.INTERNAL);
        Document doc3 = new Document(3, "Doc3", "Content3",
                                    "Project A", "Author3", Document.AccessLevel.INTERNAL);
        
        knowledgeBase.addDocument(doc1);
        knowledgeBase.addDocument(doc2);
        knowledgeBase.addDocument(doc3);
        
        List<Document> projectADocs = knowledgeBase.getDocumentsByProject("Project A");
        assertEquals(2, projectADocs.size(),
                    "Should find 2 documents for Project A");
    }
    
    /**
     * Test 7: Observer notification triggered
     * OCL: post - observers are notified
     */
    @Test
    void testObserverNotificationTriggered() {
        int notificationsBefore = notificationService.getNotificationCount();
        
        knowledgeBase.addDocument(testDoc);
        
        int notificationsAfter = notificationService.getNotificationCount();
        assertTrue(notificationsAfter > notificationsBefore,
                  "Observer should be notified when document added");
    }
    
    /**
     * Test 8: Remove document
     */
    @Test
    void testRemoveDocument() {
        knowledgeBase.addDocument(testDoc);
        assertEquals(1, knowledgeBase.getTotalDocuments());
        
        boolean removed = knowledgeBase.removeDocument(1);
        
        assertTrue(removed, "Document should be removed successfully");
        assertEquals(0, knowledgeBase.getTotalDocuments(),
                    "Document count should be 0");
    }
}