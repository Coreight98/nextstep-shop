package nextstep.order.infra;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 실제 연동 대신 로그만 남긴다. */
@Slf4j
@Component
public class LoggingPaymentClient implements PaymentClient {

    @Override
    public void pay(String cardNo, int amount) {
        log.info("[결제] 카드번호={}, 금액={}", cardNo, amount);
    }
}
