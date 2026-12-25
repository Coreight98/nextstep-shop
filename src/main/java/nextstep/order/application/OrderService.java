package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.OrderAmount;
import nextstep.order.domain.OrderLines;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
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

    private static final int SUNDAY_DISCOUNT = 1_000;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderLines lines = OrderLines.of(productIds, quantities, productRepository::findById);
        lines.validateStock();

        OrderAmount amount = OrderAmount.of(lines.total(), member.getGrade());
        amount = applyCoupon(amount, couponCode, member.getGrade());
        amount = amount.addShippingFee(member.getGrade());
        amount = applySundayDiscount(amount);

        int payment = amount.payment();
        paymentClient.pay(member.getCardNo(), payment);
        lines.decreaseStock();
        emailSender.send(member.getEmail(), "주문 완료: " + payment);
        return payment;
    }

    private OrderAmount applyCoupon(OrderAmount amount, String couponCode, Grade grade) {
        if (couponCode == null) {
            return amount;
        }
        return couponRepository.findByCode(couponCode).applyTo(amount, grade);
    }

    private OrderAmount applySundayDiscount(OrderAmount amount) {
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) {
            return amount.minus(SUNDAY_DISCOUNT);
        }
        return amount;
    }
}
