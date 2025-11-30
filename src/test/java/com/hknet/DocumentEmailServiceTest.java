package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DocumentEmailServiceTest {

    private DocumentEmailService emailService;
    private Document document;
    private Employee employee;

    @BeforeEach
    void setUp() {
        emailService = new DocumentEmailService();

        document = new Document(1, "Report", "Content",
                                "ProjectX", "Author",
                                Document.AccessLevel.INTERNAL);

        employee = new Employee(1, "emp1", "pass",
                                "Employee One", "Dept", "emp2@hknet.com");
        employee.setEmail("emp1@hknet.com");
        employee.login("emp1", "pass");
    }

    @Test
    void testEmailDocumentSuccess() {
        EmailMetaData md = emailService.emailDocument(
                document, employee, "client@example.com");

        assertEquals(EmailMetaData.EmailStatus.SENT, md.getStatus());
        assertEquals(1, emailService.getAuditLog().size());
    }

    @Test
    void testEmailWithInvalidRecipientFails() {
        assertThrows(IllegalArgumentException.class,
                () -> emailService.emailDocument(
                        document, employee, "bad-email"));
    }

    @Test
    void testNonLoggedInEmployeeCannotEmail() {
        Employee e2 = new Employee(2, "emp2", "pass",
                                   "Employee Two", "Dept", "emp2@hknet.com");
        e2.setEmail("emp2@hknet.com");
        // not logged in

        assertThrows(IllegalArgumentException.class,
                () -> emailService.emailDocument(
                        document, e2, "client@example.com"));
    }
}
