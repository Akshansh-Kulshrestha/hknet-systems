package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchiveServiceTest {
    
    private ArchiveService archiveService;
    private KnowledgeBase knowledgeBase;
    private Document document;
    private Employee manager;
    private Employee regularEmployee;
    
    @BeforeEach
    void setUp() {
        knowledgeBase = new KnowledgeBase();
        archiveService = new ArchiveService(knowledgeBase);
        
        document = new Document(10, "Archive Test", "Content",
                               "ProjectX", "Author",
                               Document.AccessLevel.INTERNAL);
        knowledgeBase.addDocument(document);
        
        // Manager with archive permissions
        manager = new Employee(1, "manager", "pass",
                              "Manager One", "Management", "manage@hknet.com");
        manager.setEmail("manager@hknet.com");
        manager.setAdmin(false);
        manager.login("manager", "pass");
        
        // Regular employee without permissions
        regularEmployee = new Employee(2, "emp1", "pass",
                                      "Employee One", "Sales","sales@hknet.com");
        regularEmployee.setEmail("emp1@hknet.com");
        regularEmployee.login("emp1", "pass");
    }
    
    /**
     * Test 1: Valid archive succeeds
     * OCL: pre conditions met, post conditions satisfied
     */
    @Test
    void testArchiveDocumentSucceeds() {
        archiveService.archiveDocument(document, manager,
                                      "Document no longer needed");
        
        assertTrue(document.isArchived(),
                  "Document should be archived");
        assertNotNull(document.getArchivedDate(),
                     "Archive date should be set");
        assertEquals(manager.getEmployeeId(), document.getArchivedBy(),
                    "Archived by manager");
    }
    
    /**
     * Test 2: Non-manager cannot archive
     * OCL: pre - employee.department = "Management"
     */
    @Test
    void testNonManagerCannotArchive() {
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.archiveDocument(document, regularEmployee,
                                                         "Invalid reason"),
                    "Non-manager cannot archive");
    }
    
    /**
     * Test 3: Short reason fails
     * OCL: pre - archiveReason.length() >= 10
     */
    @Test
    void testShortReasonFails() {
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.archiveDocument(document, manager,
                                                         "Short"),
                    "Reason < 10 chars should fail");
    }
    
    /**
     * Test 4: Null reason fails
     * OCL: pre - archiveReason != null
     */
    @Test
    void testNullReasonFails() {
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.archiveDocument(document, manager, null),
                    "Null reason should fail");
    }
    
    /**
     * Test 5: Already archived document cannot be re-archived
     * OCL: pre - self.isArchived = false
     */
    @Test
    void testAlreadyArchivedCannotReArchive() {
        archiveService.archiveDocument(document, manager,
                                      "Initial archive reason");
        
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.archiveDocument(document, manager,
                                                         "Re-archive attempt"),
                    "Already archived doc cannot be re-archived");
    }
    
    /**
     * Test 6: Non-archived document cannot be restored
     * OCL: pre - self.isArchived = true
     */
    @Test
    void testNonArchivedCannotRestore() {
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.restoreDocument(document, manager),
                    "Non-archived doc cannot be restored");
    }
    
    /**
     * Test 7: Cannot restore before 30 days
     * OCL: pre - archiveHistory->exists(r | r.dateDays >= 30)
     */
    @Test
    void testCannotRestoreBeforThirtyDays() {
        archiveService.archiveDocument(document, manager,
                                      "Archive for testing");
        
        // Try to restore immediately (< 30 days)
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.restoreDocument(document, manager),
                    "Cannot restore before 30 days");
    }
    
    /**
     * Test 8: Archive history is maintained
     * OCL: post - archiveLog->includes(new ArchiveRecord)
     */
    @Test
    void testArchiveHistoryRecorded() {
        int beforeSize = archiveService.getGlobalArchiveLog().size();
        
        archiveService.archiveDocument(document, manager,
                                      "Archive reason here");
        
        int afterSize = archiveService.getGlobalArchiveLog().size();
        
        assertEquals(beforeSize + 1, afterSize,
                    "Archive log should record action");
    }
    
    /**
     * Test 9: Archival invariants validated
     * OCL: inv - isArchived=true implies date/by/reason set
     */
    @Test
    void testArchivalInvariantsValidated() {
        archiveService.archiveDocument(document, manager,
                                      "Archive for compliance");
        
        assertDoesNotThrow(document::validateArchivalInvariants,
                          "Archived doc should satisfy invariants");
    }
    
    /**
     * Test 10: Non-manager cannot restore
     * OCL: pre - employee.department = "Management"
     */
    @Test
    void testNonManagerCannotRestore() {
        // Set up for manual restore test (bypass 30-day check for now)
        archiveService.archiveDocument(document, manager,
                                      "Archive reason");
        
        assertThrows(IllegalArgumentException.class,
                    () -> archiveService.restoreDocument(document, regularEmployee),
                    "Non-manager cannot restore");
    }
    
    /**
     * Test 11: Get archived documents
     */
    @Test
    void testGetArchivedDocuments() {
        archiveService.archiveDocument(document, manager,
                                      "Archive reason here");
        
        var archived = archiveService.getArchivedDocuments();
        
        assertTrue(archived.contains(document),
                  "Archived doc should be in list");
        assertEquals(1, archived.size());
    }
    
    /**
     * Test 12: Eligible for restoration check
     */
    @Test
    void testEligibilityForRestoration() {
        assertFalse(document.isEligibleForRestoration(),
                   "Active doc not eligible");
        
        archiveService.archiveDocument(document, manager,
                                      "Archive test");
        
        assertFalse(document.isEligibleForRestoration(),
                   "Just archived, not yet eligible");
    }
}
