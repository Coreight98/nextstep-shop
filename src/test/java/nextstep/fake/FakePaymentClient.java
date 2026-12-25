package nextstep.fake;

import nextstep.order.infra.PaymentClient;

/** 결제 호출을 기록만 한다. */
public class FakePaymentClient implements PaymentClient {

    private String cardNo;
    private Integer amount;

    @Override
    public void pay(String cardNo, int amount) {
        this.cardNo = cardNo;
        this.amount = amount;
    }

    public String cardNo() {
        return cardNo;
    }

    public Integer amount() {
        return amount;
    }
}
