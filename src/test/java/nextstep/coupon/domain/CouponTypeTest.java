package nextstep.coupon.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTypeTest {

    @Test
    void 저장된_코드로_쿠폰_종류를_찾는다() {
        assertThat(CouponType.from(1)).isEqualTo(CouponType.FIXED_AMOUNT);
        assertThat(CouponType.from(2)).isEqualTo(CouponType.RATE);
        assertThat(CouponType.from(3)).isEqualTo(CouponType.FREE_SHIPPING);
    }

    @Test
    void 쿠폰_종류마다_저장되는_코드가_다르다() {
        assertThat(CouponType.FIXED_AMOUNT.getCode()).isEqualTo(1);
        assertThat(CouponType.RATE.getCode()).isEqualTo(2);
        assertThat(CouponType.FREE_SHIPPING.getCode()).isEqualTo(3);
    }

    @Test
    void 모르는_코드는_거절한다() {
        assertThatThrownBy(() -> CouponType.from(99))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("알 수 없는 쿠폰 종류다: 99");
    }
}
