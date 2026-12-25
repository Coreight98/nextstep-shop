package nextstep.order.infra;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 실제 발송 대신 로그만 남긴다. */
@Slf4j
@Component
public class LoggingEmailSender implements EmailSender {

    @Override
    public void send(String to, String content) {
        log.info("[이메일] 받는사람={}, 내용={}", to, content);
    }
}
