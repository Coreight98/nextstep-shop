package nextstep.order.domain;

import nextstep.product.domain.Product;

/** 주문 한 줄. 상품 하나와 그 수량. */
public class OrderLine {

    private final Product product;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public int price() {
        return product.priceOf(quantity);
    }

    public void validateStock() {
        product.validateStock(quantity);
    }

    public void decreaseStock() {
        product.decrease(quantity);
    }
}
