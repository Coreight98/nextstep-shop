package nextstep.acceptance.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 일요일에는 주문 금액에서 1,000원이 빠진다.
 * 인수 테스트가 요일에 따라 달라지지 않도록 월요일로 고정한다.
 */
@TestConfiguration
public class FixedClockConfig {

    private static final LocalDate 월요일 = LocalDate.of(2026, 6, 15);

    @Bean
    @Primary
    public Clock fixedClock() {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(월요일.atStartOfDay(zone).toInstant(), zone);
    }
}
