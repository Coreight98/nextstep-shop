package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTest {

    @Test
    void 정액_쿠폰은_할인_금액만큼_뺀다() {
        OrderAmount amount = OrderAmount.of(60_000, Grade.NORMAL);

        OrderAmount discounted = aCoupon().fixedAmount(5_000).build().applyTo(amount, Grade.NORMAL);

        assertThat(discounted.payment()).isEqualTo(55_000);
    }

    @Test
    void 정률_쿠폰은_지금까지_할인된_금액의_비율만큼_뺀다() {
        // 100,000 → 등급 95,000 → 그 10% 인 9,500 을 뺀다
        OrderAmount amount = OrderAmount.of(100_000, Grade.GOLD);

        OrderAmount discounted = aCoupon().rate(10).build().applyTo(amount, Grade.GOLD);

        assertThat(discounted.payment()).isEqualTo(85_500);
    }

    @Test
    void 무료_배송_쿠폰은_상품_금액이_1만원_이상이면_배송비를_없앤다() {
        OrderAmount amount = OrderAmount.of(10_000, Grade.NORMAL);

        OrderAmount discounted = aCoupon().freeShipping().build().applyTo(amount, Grade.NORMAL);

        assertThat(discounted.addShippingFee(Grade.NORMAL).payment()).isEqualTo(10_000);
    }

    @Test
    void 무료_배송_쿠폰은_상품_금액이_1만원_미만이면_배송비를_못_없앤다() {
        OrderAmount amount = OrderAmount.of(9_999, Grade.NORMAL);

        OrderAmount discounted = aCoupon().freeShipping().build().applyTo(amount, Grade.NORMAL);

        assertThat(discounted.addShippingFee(Grade.NORMAL).payment()).isEqualTo(12_999);
    }

    @Test
    void 이미_배송비가_무료인_등급은_무료_배송_쿠폰을_쓸_수_없다() {
        OrderAmount amount = OrderAmount.of(10_000, Grade.VIP);

        assertThatThrownBy(() -> aCoupon().freeShipping().build().applyTo(amount, Grade.VIP))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }
}
