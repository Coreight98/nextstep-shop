package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.OrderAmount;
import nextstep.order.domain.OrderResult;
import nextstep.order.domain.OrderLines;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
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

    public OrderResult order(Long memberId, List<Long> productIds, List<Integer> quantities,
                             String couponCode, int usedPoint) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderLines lines = new OrderLines(productIds, quantities, productRepository::findById);
        lines.validateStock();

        OrderAmount amount = new OrderAmount(lines.total(), member.getGrade());
        amount = applyCoupon(amount, couponCode, member.getGrade());
        amount = amount.addShippingFee(member.getGrade());
        amount = amount.applySundayDiscount(LocalDate.now(clock));
        amount = amount.pay(usedPoint);
        member.usePoint(usedPoint);

        int payment = amount.payment();
        paymentClient.pay(member.getCardNo(), payment);
        lines.decreaseStock();
        int earnedPoint = member.earnFrom(amount.earnableAmount());
        emailSender.send(member.getEmail(), "주문 완료: " + payment);
        return new OrderResult(payment, usedPoint, earnedPoint);
    }

    private OrderAmount applyCoupon(OrderAmount amount, String couponCode, Grade grade) {
        if (couponCode == null) {
            return amount;
        }
        return couponRepository.findByCode(couponCode).applyTo(amount, grade);
    }
}
