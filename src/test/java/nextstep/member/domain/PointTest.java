package nextstep.member.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointTest {

    @Test
    void 적립하면_늘어난다() {
        assertThat(new Point(1_000).earn(300).value()).isEqualTo(1_300);
    }

    @Test
    void 사용하면_줄어든다() {
        assertThat(new Point(10_000).use(5_000).value()).isEqualTo(5_000);
    }

    @Test
    void 보유한_것보다_많이_쓸_수_없다() {
        assertThatThrownBy(() -> new Point(2_000).use(3_000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("보유 포인트");
    }

    @Test
    void 보유한_만큼은_쓸_수_있다() {
        assertThatCode(() -> new Point(2_000).use(2_000)).doesNotThrowAnyException();
    }

    @Test
    void 백점_단위가_아니면_쓸_수_없다() {
        assertThatThrownBy(() -> new Point(2_000).use(150))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100점");
    }

    @Test
    void 쓰지_않으면_그대로다() {
        assertThat(new Point(2_000).use(0).value()).isEqualTo(2_000);
    }

    @Test
    void 음수는_쓸_수_없다() {
        assertThatThrownBy(() -> new Point(2_000).use(-100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 쓰면_새_포인트가_나오고_원래_것은_그대로다() {
        Point point = new Point(2_000);

        point.use(1_000);

        assertThat(point.value()).isEqualTo(2_000);
    }
}
