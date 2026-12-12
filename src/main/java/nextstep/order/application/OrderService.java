package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.domain.Product;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        int total = 0;
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            if (p.getStock() < quantities.get(i)) throw new RuntimeException("재고 부족");
            total += p.getPrice() * quantities.get(i);
        }
        int itemTotal = total;  // 상품 금액 합계 (할인 전)
        if (member.getGrade().name().equals("VIP")) total = (int) (total * 0.9);
        else if (member.getGrade().name().equals("GOLD")) total = (int) (total * 0.95);

        boolean freeShipping = false;
        if (couponCode != null) {
            Coupon c = couponRepository.findByCode(couponCode);
            if (c.getType() == 1) total -= c.getAmount();
            else if (c.getType() == 2) total = total - total * c.getRate() / 100;
            else if (c.getType() == 3) {    // 무료 배송 쿠폰
                if (member.getGrade().name().equals("VIP"))
                    throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                if (itemTotal >= 10000) freeShipping = true;    // 10,000원 미만이면 쿠폰 미적용
            }
        }
        if (total < 50000 && !member.getGrade().name().equals("VIP") && !freeShipping) total += 3000;
        if (LocalDate.now().getDayOfWeek() == DayOfWeek.SUNDAY) total -= 1000;

        PaymentClient.pay(member.getCardNo(), total);   // static 외부 호출
        for (int i = 0; i < productIds.size(); i++) {   // 재고 차감
            Product p = productRepository.findById(productIds.get(i));
            p.setStock(p.getStock() - quantities.get(i));
        }
        EmailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }
}
