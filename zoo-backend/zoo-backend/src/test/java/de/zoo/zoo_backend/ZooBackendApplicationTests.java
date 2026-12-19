package de.zoo.zoo_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prüft, dass die Anwendung mit der Testkonfiguration überhaupt startet:
 * Spring baut alle Klassen zusammen und verbindet sich mit der Testdatenbank.
 *
 * <p>Die Profile "local" (Passwort) und "test" (Datenbank zoo_test) sind beide aktiv.
 */
@SpringBootTest
@ActiveProfiles({"local", "test"})
class ZooBackendApplicationTests {

    /** Der Test hat keinen Inhalt: Er scheitert, wenn der Start der Anwendung scheitert. */
    @Test
    void contextLoads() {
    }
}