package nextstep.product.domain;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void 수량만큼의_금액을_알려_준다() {
        Product product = aProduct().price(10_000).build();

        assertThat(product.priceOf(3)).isEqualTo(30_000);
    }

    @Test
    void 재고가_수량보다_적으면_주문할_수_없다() {
        Product product = aProduct().stock(1).build();

        assertThatThrownBy(() -> product.validateStock(2))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
    }

    @Test
    void 재고가_수량과_같으면_주문할_수_있다() {
        Product product = aProduct().stock(2).build();

        assertThatCode(() -> product.validateStock(2)).doesNotThrowAnyException();
    }

    @Test
    void 주문한_수량만큼_재고가_줄어든다() {
        Product product = aProduct().stock(5).build();

        product.decrease(2);

        assertThat(product.getStock()).isEqualTo(3);
    }

    @Test
    void 재고보다_많이_줄일_수_없다() {
        Product product = aProduct().stock(1).build();

        assertThatThrownBy(() -> product.decrease(2))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
        assertThat(product.getStock()).isEqualTo(1);
    }
}
