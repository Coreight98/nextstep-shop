package nextstep.acceptance;

import io.cucumber.spring.CucumberContextConfiguration;
import nextstep.acceptance.support.FixedClockConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Import(FixedClockConfig.class)
public class CucumberSpringConfiguration {

    static final PostgreSQLContainer<?> DB_CONTAINER = new PostgreSQLContainer<>("postgres:13.6-alpine")
            .withDatabaseName("my_db")
            .withUsername("root")
            .withPassword("root")
            // 컨테이너 로그만 보면 호스트 포트 포워딩이 끝나기 전에 통과한다
            .waitingFor(Wait.forListeningPort());

    static {
        DB_CONTAINER.start();
    }

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DB_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", DB_CONTAINER::getUsername);
        registry.add("spring.datasource.password", DB_CONTAINER::getPassword);
    }
}
