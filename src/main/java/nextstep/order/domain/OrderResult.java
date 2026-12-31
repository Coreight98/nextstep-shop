package nextstep.order.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 주문 한 건의 결과. 결제 금액과 포인트 사용·적립. */
@Getter
@AllArgsConstructor
public class OrderResult {

    private final int payment;
    private final int usedPoint;
    private final int earnedPoint;
}
