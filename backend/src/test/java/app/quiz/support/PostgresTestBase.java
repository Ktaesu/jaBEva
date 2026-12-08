package app.quiz.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Singleton container: started once per JVM and shared by every subclass, so cached
 * Spring contexts never point at a stopped container. Ryuk cleans it up at JVM exit.
 */
@SpringBootTest
public abstract class PostgresTestBase {

	@ServiceConnection
	static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

	static {
		POSTGRES.start();
	}
}
