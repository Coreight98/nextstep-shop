package nextstep.order.domain;

import nextstep.member.domain.Grade;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * 주문 한 건의 금액. 값을 바꾸지 않고 바뀐 금액을 새로 돌려준다.
 *
 * <p>할인 전 상품 금액을 끝까지 들고 다닌다. 무료 배송 여부는 할인 전 금액으로 정하고
 * 배송비는 할인 후 금액으로 정하기 때문이다.
 */
public class OrderAmount {

    private static final int SHIPPING_FEE = 3_000;
    private static final int FREE_SHIPPING_PAYMENT = 50_000;
    private static final int SUNDAY_DISCOUNT = 1_000;

    private final int productTotal;
    private final int payment;
    private final boolean freeShipping;

    private OrderAmount(int productTotal, int payment, boolean freeShipping) {
        this.productTotal = productTotal;
        this.payment = payment;
        this.freeShipping = freeShipping;
    }

    public static OrderAmount of(int productTotal, Grade grade) {
        return new OrderAmount(productTotal, grade.discount(productTotal), false);
    }

    public OrderAmount minus(int money) {
        return new OrderAmount(productTotal, payment - money, freeShipping);
    }

    public OrderAmount discountRate(int rate) {
        return minus(payment * rate / 100);
    }

    /** 할인 전 상품 금액이 기준 이상이면 배송비를 면제한다. */
    public OrderAmount applyFreeShipping(int minimumProductTotal) {
        return new OrderAmount(productTotal, payment, productTotal >= minimumProductTotal);
    }

    public OrderAmount addShippingFee(Grade grade) {
        if (freeShipping || payment >= FREE_SHIPPING_PAYMENT || grade.hasFreeShipping()) {
            return this;
        }
        return new OrderAmount(productTotal, payment + SHIPPING_FEE, freeShipping);
    }

    /** 일요일에 주문하면 1,000원을 깎아 준다. 배송비를 더한 뒤에 적용한다. */
    public OrderAmount applySundayDiscount(LocalDate orderDate) {
        if (orderDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
            return this;
        }
        return minus(SUNDAY_DISCOUNT);
    }

    public int payment() {
        return payment;
    }
}
