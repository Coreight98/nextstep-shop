package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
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

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        int productTotal = validateStockAndSum(productIds, quantities);
        int total = applyGradeDiscount(productTotal, member.getGrade());

        // 금액과 무료 배송 여부를 같이 바꾸므로 메서드로 떼어낼 수 없다
        boolean freeShipping = false;
        if (couponCode != null) {
            Coupon c = couponRepository.findByCode(couponCode);
            if (c.getType() == 1) total -= c.getAmount();
            else if (c.getType() == 2) total = total - total * c.getRate() / 100;
            else if (c.getType() == 3) {
                if (member.getGrade().name().equals("VIP"))
                    throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                freeShipping = productTotal >= 10000;
            }
        }

        total = addShippingFee(total, member.getGrade(), freeShipping);
        total = applySundayDiscount(total);

        paymentClient.pay(member.getCardNo(), total);
        decreaseStock(productIds, quantities);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    /** 금액을 합하면서 재고도 확인한다. 두 가지 일을 한다. */
    private int validateStockAndSum(List<Long> productIds, List<Integer> quantities) {
        int total = 0;
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            if (p.getStock() < quantities.get(i)) throw new RuntimeException("재고 부족");
            total += p.getPrice() * quantities.get(i);
        }
        return total;
    }

    private int applyGradeDiscount(int total, Grade grade) {
        if (grade.name().equals("VIP")) return (int) (total * 0.9);
        if (grade.name().equals("GOLD")) return (int) (total * 0.95);
        return total;
    }

    private int addShippingFee(int total, Grade grade, boolean freeShipping) {
        if (!freeShipping && total < 50000 && !grade.name().equals("VIP")) return total + 3000;
        return total;
    }

    private int applySundayDiscount(int total) {
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) return total - 1000;
        return total;
    }

    private void decreaseStock(List<Long> productIds, List<Integer> quantities) {
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            p.setStock(p.getStock() - quantities.get(i));
        }
    }
}
