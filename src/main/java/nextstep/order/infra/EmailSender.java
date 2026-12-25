package nextstep.order.infra;

/** 이메일 발송. */
public interface EmailSender {

    void send(String to, String content);
}
