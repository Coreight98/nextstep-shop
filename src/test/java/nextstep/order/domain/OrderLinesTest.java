package nextstep.order.domain;

import nextstep.product.domain.Product;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderLinesTest {

    private final Product 코트 = aProduct().price(60_000).stock(5).build();
    private final Product 양말 = aProduct().price(2_000).stock(1).build();
    private final Map<Long, Product> 상품들 = Map.of(1L, 코트, 2L, 양말);

    private OrderLines 주문_항목(List<Long> 상품_ids, List<Integer> 수량들) {
        return OrderLines.of(상품_ids, 수량들, 상품들::get);
    }

    @Test
    void 모든_항목의_금액을_합한다() {
        OrderLines lines = 주문_항목(List.of(1L, 2L), List.of(2, 1));

        assertThat(lines.total()).isEqualTo(122_000);
    }

    @Test
    void 상품과_수량의_개수가_다르면_만들_수_없다() {
        assertThatThrownBy(() -> 주문_항목(List.of(1L, 2L), List.of(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("상품과 수량의 개수가 다르다: 2, 1");
    }

    @Test
    void 재고가_모자란_항목이_하나라도_있으면_거절한다() {
        OrderLines lines = 주문_항목(List.of(1L, 2L), List.of(1, 2));

        assertThatThrownBy(lines::validateStock)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
    }

    @Test
    void 재고를_확인만_하면_줄어들지_않는다() {
        OrderLines lines = 주문_항목(List.of(1L), List.of(2));

        lines.validateStock();

        assertThat(코트.getStock()).isEqualTo(5);
    }

    @Test
    void 모든_항목의_재고를_수량만큼_줄인다() {
        OrderLines lines = 주문_항목(List.of(1L, 2L), List.of(2, 1));

        lines.decreaseStock();

        assertThat(코트.getStock()).isEqualTo(3);
        assertThat(양말.getStock()).isEqualTo(0);
    }
}
