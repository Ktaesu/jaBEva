package app.quiz.support;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;

@AutoConfigureMockMvc
class DataSourceConnectionTest extends PostgresTestBase {

	@Autowired
	DataSource dataSource;

	@Test
	void datasourceConnectsToSharedContainer() {
		Integer one = new JdbcTemplate(dataSource).queryForObject("select 1", Integer.class);
		assertThat(one).isEqualTo(1);
	}
}
