package nextstep.fake;

import nextstep.order.infra.EmailSender;

/** 메일 발송을 기록만 한다. */
public class FakeEmailSender implements EmailSender {

    private String to;
    private String content;

    @Override
    public void send(String to, String content) {
        this.to = to;
        this.content = content;
    }

    public String to() {
        return to;
    }

    public String content() {
        return content;
    }
}
