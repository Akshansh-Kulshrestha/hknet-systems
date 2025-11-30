package com.hknet;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmailMetadataTest {

    @Test
    void testValidEmailFormat() {
        assertDoesNotThrow(() ->
                EmailMetaData.validateEmailFormat("user@example.com"));
    }

    @Test
    void testInvalidEmailFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> EmailMetaData.validateEmailFormat("invalid-email"));
    }

    @Test
    void testValidateMetadataOk() {
        EmailMetaData md = new EmailMetaData(
                1,
                "sender@company.com",
                "client@example.com",
                "Subject",
                10,
                5
        );
        assertDoesNotThrow(md::validate);
    }

    @Test
    void testMarkAsSentChangesStatus() {
        EmailMetaData md = new EmailMetaData(
                1,
                "sender@company.com",
                "client@example.com",
                "Subject",
                10,
                5
        );
        md.markAsSent();
        assertEquals(EmailMetaData.EmailStatus.SENT, md.getStatus());
    }
}
