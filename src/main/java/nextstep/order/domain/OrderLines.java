package nextstep.order.domain;

import nextstep.product.domain.Product;

import java.util.List;
import java.util.function.LongFunction;
import java.util.stream.IntStream;

/** 주문 항목 묶음. 상품과 수량이 따로 다니지 않도록 만들 때 한 번만 짝지어 둔다. */
public class OrderLines {

    private final List<OrderLine> lines;

    private OrderLines(List<OrderLine> lines) {
        this.lines = lines;
    }

    public static OrderLines of(List<Long> productIds, List<Integer> quantities, LongFunction<Product> finder) {
        if (productIds.size() != quantities.size()) {
            throw new IllegalArgumentException(
                    "상품과 수량의 개수가 다르다: " + productIds.size() + ", " + quantities.size());
        }
        return new OrderLines(IntStream.range(0, productIds.size())
                .mapToObj(i -> new OrderLine(finder.apply(productIds.get(i)), quantities.get(i)))
                .toList());
    }

    public int total() {
        return lines.stream().mapToInt(OrderLine::price).sum();
    }

    public void validateStock() {
        lines.forEach(OrderLine::validateStock);
    }

    public void decreaseStock() {
        lines.forEach(OrderLine::decreaseStock);
    }
}
