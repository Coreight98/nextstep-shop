package nextstep.order.domain;

import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderAmountTest {

    @Test
    void 등급_할인을_적용한_금액으로_시작한다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.GOLD);

        assertThat(amount.payment()).isEqualTo(57_000);
    }

    @Test
    void 정액_쿠폰만큼_뺀다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.NORMAL).discount(5_000);

        assertThat(amount.payment()).isEqualTo(55_000);
    }

    @Test
    void 정률_쿠폰은_지금까지_할인된_금액에_적용된다() {
        // 100,000 → 등급 95,000 → 그 10% 인 9,500 을 뺀다
        OrderAmount amount = new OrderAmount(100_000, Grade.GOLD).discountRate(10);

        assertThat(amount.payment()).isEqualTo(85_500);
    }

    @Test
    void 무료_배송_여부는_등급_할인_전_금액으로_정한다() {
        // 등급 할인 후에는 9,500 이지만 할인 전 10,000 이라 무료 배송이다
        OrderAmount amount = new OrderAmount(10_000, Grade.GOLD).applyFreeShipping(10_000);

        assertThat(amount.addShippingFee(Grade.GOLD).payment()).isEqualTo(9_500);
    }

    @Test
    void 할인_전_금액이_모자라면_무료_배송이_아니다() {
        OrderAmount amount = new OrderAmount(9_999, Grade.NORMAL).applyFreeShipping(10_000);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(12_999);
    }

    @Test
    void 결제_금액이_5만원_미만이면_배송비가_붙는다() {
        OrderAmount amount = new OrderAmount(49_999, Grade.NORMAL);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(52_999);
    }

    @Test
    void 결제_금액이_정확히_5만원이면_배송비가_없다() {
        OrderAmount amount = new OrderAmount(50_000, Grade.NORMAL);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(50_000);
    }

    @Test
    void 배송비를_내지_않는_등급은_5만원_미만이어도_붙지_않는다() {
        OrderAmount amount = new OrderAmount(10_000, Grade.VIP);

        assertThat(amount.addShippingFee(Grade.VIP).payment()).isEqualTo(9_000);
    }

    @Test
    void 일요일에_주문하면_1000원이_빠진다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.NORMAL);

        assertThat(amount.applySundayDiscount(LocalDate.of(2026, 6, 14)).payment()).isEqualTo(59_000);
    }

    @Test
    void 일요일이_아니면_그대로다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.NORMAL);

        assertThat(amount.applySundayDiscount(LocalDate.of(2026, 6, 15)).payment()).isEqualTo(60_000);
    }

    @Test
    void 한도가_있는_정률_할인은_한도보다_적으면_비율만큼_깎는다() {
        OrderAmount amount = new OrderAmount(30_000, Grade.NORMAL);

        assertThat(amount.discountRateUpTo(20, 10_000).payment()).isEqualTo(24_000);
    }

    @Test
    void 한도가_있는_정률_할인은_한도와_같으면_그대로_깎는다() {
        OrderAmount amount = new OrderAmount(50_000, Grade.NORMAL);

        assertThat(amount.discountRateUpTo(20, 10_000).payment()).isEqualTo(40_000);
    }

    @Test
    void 한도가_있는_정률_할인은_한도를_넘으면_한도까지만_깎는다() {
        // 60,000 → 등급 57,000 → 20% 는 11,400 이지만 한도 10,000 까지만
        OrderAmount amount = new OrderAmount(60_000, Grade.GOLD);

        assertThat(amount.discountRateUpTo(20, 10_000).payment()).isEqualTo(47_000);
    }

    @Test
    void 금액이_커도_정률_할인이_뒤집히지_않는다() {
        // int 로 곱하면 payment * rate 가 넘쳐 음수가 되고, 깎는 대신 붙는다
        OrderAmount amount = new OrderAmount(100_000_000, Grade.NORMAL);

        assertThat(amount.discountRate(50).payment()).isEqualTo(50_000_000);
        assertThat(amount.discountRateUpTo(50, 90_000_000).payment()).isEqualTo(50_000_000);
    }

    @Test
    void 쿠폰_할인은_결제_금액보다_많이_깎지_못한다() {
        OrderAmount amount = new OrderAmount(10_000, Grade.VIP);

        assertThat(amount.discount(20_000).payment()).isEqualTo(0);
    }

    @Test
    void 정률_할인이_100퍼센트를_넘어도_0원까지만_깎인다() {
        OrderAmount amount = new OrderAmount(10_000, Grade.NORMAL);

        assertThat(amount.discountRate(150).payment()).isEqualTo(0);
    }

    @Test
    void 결제_금액이_0원이_되어도_배송비는_붙는다() {
        OrderAmount amount = new OrderAmount(10_000, Grade.NORMAL).discount(20_000);

        assertThat(amount.addShippingFee(Grade.NORMAL).payment()).isEqualTo(3_000);
    }

    @Test
    void 일요일_할인으로도_0원_밑으로_내려가지_않는다() {
        OrderAmount amount = new OrderAmount(500, Grade.VIP);

        assertThat(amount.applySundayDiscount(LocalDate.of(2026, 6, 21)).payment()).isEqualTo(0);
    }

    @Test
    void 적립_대상은_결제_금액에서_배송비를_뺀_금액이다() {
        OrderAmount amount = new OrderAmount(30_000, Grade.NORMAL).addShippingFee(Grade.NORMAL);

        assertThat(amount.payment()).isEqualTo(33_000);
        assertThat(amount.earnableAmount()).isEqualTo(30_000);
    }

    @Test
    void 배송비가_없으면_결제_금액_전체가_적립_대상이다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.GOLD).addShippingFee(Grade.GOLD);

        assertThat(amount.earnableAmount()).isEqualTo(57_000);
    }

    @Test
    void 포인트를_쓰면_결제_금액과_적립_대상이_함께_준다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.GOLD).addShippingFee(Grade.GOLD).pay(5_000);

        assertThat(amount.payment()).isEqualTo(52_000);
        assertThat(amount.earnableAmount()).isEqualTo(52_000);
    }

    @Test
    void 결제_금액보다_많은_포인트는_쓸_수_없다() {
        OrderAmount amount = new OrderAmount(20_000, Grade.VIP);

        assertThatThrownBy(() -> amount.pay(20_000 + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("결제 금액");
    }

    @Test
    void 결제_금액만큼은_포인트로_낼_수_있다() {
        OrderAmount amount = new OrderAmount(20_000, Grade.VIP);

        assertThat(amount.pay(18_000).payment()).isEqualTo(0);
    }

    @Test
    void 금액을_바꾸면_새_금액이_나오고_원래_것은_그대로다() {
        OrderAmount amount = new OrderAmount(60_000, Grade.NORMAL);

        amount.discount(5_000);

        assertThat(amount.payment()).isEqualTo(60_000);
    }
}
