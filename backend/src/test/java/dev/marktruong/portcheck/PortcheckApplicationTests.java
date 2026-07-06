package dev.marktruong.portcheck;

import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PortcheckApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        // Verifies the Spring context boots and Flyway applies all migrations
        // against a real Postgres instance.
    }
}
