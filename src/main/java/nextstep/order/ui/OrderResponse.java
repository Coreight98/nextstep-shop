package nextstep.order.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.order.domain.OrderResult;

@Getter
@AllArgsConstructor
public class OrderResponse {

    private int total;
    private int usedPoint;
    private int earnedPoint;

    public static OrderResponse from(OrderResult result) {
        return new OrderResponse(result.getPayment(), result.getUsedPoint(), result.getEarnedPoint());
    }
}
