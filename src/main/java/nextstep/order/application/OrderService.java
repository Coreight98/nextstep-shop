package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponType;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.OrderAmount;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.domain.Product;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    /** 무료 배송 쿠폰이 먹히는 최소 상품 금액. */
    private static final int FREE_SHIPPING_COUPON_MINIMUM = 10_000;
    private static final int SUNDAY_DISCOUNT = 1_000;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderAmount amount = OrderAmount.of(validateStockAndSum(productIds, quantities), member.getGrade());
        amount = applyCoupon(amount, couponCode, member.getGrade());
        amount = amount.addShippingFee(member.getGrade());
        amount = applySundayDiscount(amount);

        int payment = amount.payment();
        paymentClient.pay(member.getCardNo(), payment);
        decreaseStock(productIds, quantities);
        emailSender.send(member.getEmail(), "주문 완료: " + payment);
        return payment;
    }

    private OrderAmount applyCoupon(OrderAmount amount, String couponCode, Grade grade) {
        if (couponCode == null) {
            return amount;
        }
        Coupon coupon = couponRepository.findByCode(couponCode);
        if (coupon.getType() == CouponType.FIXED_AMOUNT) {
            return amount.minus(coupon.getAmount());
        }
        if (coupon.getType() == CouponType.RATE) {
            return amount.discountRate(coupon.getRate());
        }
        if (grade.hasFreeShipping()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
        return amount.applyFreeShipping(FREE_SHIPPING_COUPON_MINIMUM);
    }

    /** 금액을 합하면서 재고도 확인한다. 두 가지 일을 한다. */
    private int validateStockAndSum(List<Long> productIds, List<Integer> quantities) {
        int total = 0;
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            product.validateStock(quantities.get(i));
            total += product.priceOf(quantities.get(i));
        }
        return total;
    }

    private OrderAmount applySundayDiscount(OrderAmount amount) {
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) {
            return amount.minus(SUNDAY_DISCOUNT);
        }
        return amount;
    }

    private void decreaseStock(List<Long> productIds, List<Integer> quantities) {
        for (int i = 0; i < productIds.size(); i++) {
            productRepository.findById(productIds.get(i)).decrease(quantities.get(i));
        }
    }
}
