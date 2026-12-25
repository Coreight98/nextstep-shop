package nextstep.order.domain;

import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OrderAmountTest {

    @Test
    void 등급_할인을_적용한_금액으로_시작한다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.GOLD);

        assertThat(amount.payment()).isEqualTo(57_000);
    }

    @Test
    void 정액_쿠폰만큼_뺀다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.NORMAL).minus(5_000);

        assertThat(amount.payment()).isEqualTo(55_000);
    }

    @Test
    void 정률_쿠폰은_지금까지_할인된_금액에_적용된다() {
        // 100,000 → 등급 95,000 → 그 10% 인 9,500 을 뺀다
        OrderAmount amount = OrderAmount.of(100_000, Grade.GOLD).discountRate(10);

        assertThat(amount.payment()).isEqualTo(85_500);
    }

    @Test
    void 무료_배송_여부는_등급_할인_전_금액으로_정한다() {
        // 등급 할인 후에는 9,500 이지만 할인 전 10,000 이라 무료 배송이다
        OrderAmount amount = OrderAmount.of(10_000, Grade.GOLD).applyFreeShipping(10_000);

        assertThat(amount.addShippingFee(Grade.GOLD).payment()).isEqualTo(9_500);
    }

    @Test
    void 할인_전_금액이_모자라면_무료_배송이_아니다() {
        OrderAmount amount = OrderAmount.of(9_999, Grade.NORMAL).applyFreeShipping(10_000);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(12_999);
    }

    @Test
    void 결제_금액이_5만원_미만이면_배송비가_붙는다() {
        OrderAmount amount = OrderAmount.of(49_999, Grade.NORMAL);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(52_999);
    }

    @Test
    void 결제_금액이_정확히_5만원이면_배송비가_없다() {
        OrderAmount amount = OrderAmount.of(50_000, Grade.NORMAL);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(50_000);
    }

    @Test
    void 배송비를_내지_않는_등급은_5만원_미만이어도_붙지_않는다() {
        OrderAmount amount = OrderAmount.of(10_000, Grade.VIP);

        assertThat(amount.addShippingFee(Grade.VIP).payment()).isEqualTo(9_000);
    }

    @Test
    void 일요일에_주문하면_1000원이_빠진다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.NORMAL);

        assertThat(amount.applySundayDiscount(LocalDate.of(2026, 6, 14)).payment()).isEqualTo(59_000);
    }

    @Test
    void 일요일이_아니면_그대로다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.NORMAL);

        assertThat(amount.applySundayDiscount(LocalDate.of(2026, 6, 15)).payment()).isEqualTo(60_000);
    }

    @Test
    void 금액을_바꾸면_새_금액이_나오고_원래_것은_그대로다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.NORMAL);

        amount.minus(5_000);

        assertThat(amount.payment()).isEqualTo(60_000);
    }
}
