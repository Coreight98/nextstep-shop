package nextstep.member.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeTest {

    @Test
    void 일반_회원은_할인이_없다() {
        assertThat(Grade.NORMAL.discount(10_000)).isEqualTo(10_000);
    }

    @Test
    void 골드_회원은_5퍼센트_할인받는다() {
        assertThat(Grade.GOLD.discount(10_000)).isEqualTo(9_500);
    }

    @Test
    void VIP_회원은_10퍼센트_할인받는다() {
        assertThat(Grade.VIP.discount(10_000)).isEqualTo(9_000);
    }

    @Test
    void 할인_금액에_소수점이_생기면_버린다() {
        // 10,005 × 0.9 = 9,004.5
        assertThat(Grade.VIP.discount(10_005)).isEqualTo(9_004);
    }

    @Test
    void VIP_회원만_배송비를_내지_않는다() {
        assertThat(Grade.VIP.hasFreeShipping()).isTrue();
        assertThat(Grade.GOLD.hasFreeShipping()).isFalse();
        assertThat(Grade.NORMAL.hasFreeShipping()).isFalse();
    }
}
