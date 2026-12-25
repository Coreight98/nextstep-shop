package nextstep.order.infra;

/** 외부 결제 시스템 호출. */
public interface PaymentClient {

    void pay(String cardNo, int amount);
}
