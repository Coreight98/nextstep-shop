package nextstep.order.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeEmailSender;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentClient;
import nextstep.fake.FakeProductRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 주문 금액 계산의 동작을 고정하는 테스트. 2단계 리팩터링의 안전망으로 시작했다.
 *
 * <p>기대값은 함부로 고치지 않는다. 고치고 싶어지면 동작을 바꿨다는 뜻이므로,
 * 요구사항이 바뀌었는지 먼저 확인한다.
 *
 * <p>3단계에서 결제 금액이 음수가 되는 것이 버그로 확정되어 기대값 두 개를 고쳤다.
 * 해당 테스트에는 무엇이 어떻게 바뀌었는지 주석을 달아 두었다.
 */
class OrderServiceTest {

    private static final Clock 월요일 = 시계(LocalDate.of(2026, 6, 15));
    private static final Clock 일요일 = 시계(LocalDate.of(2026, 6, 14));

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final FakePaymentClient paymentClient = new FakePaymentClient();
    private final FakeEmailSender emailSender = new FakeEmailSender();

    private final OrderService orderService = 주문_서비스(월요일);

    @Nested
    @DisplayName("등급 할인")
    class 등급_할인 {

        @Test
        void 일반_회원은_할인이_없다() {
            assertThat(주문한다(Grade.NORMAL, 60_000)).isEqualTo(60_000);
        }

        @Test
        void 골드_회원은_5퍼센트_할인받는다() {
            assertThat(주문한다(Grade.GOLD, 60_000)).isEqualTo(57_000);
        }

        @Test
        void VIP_회원은_10퍼센트_할인받는다() {
            assertThat(주문한다(Grade.VIP, 60_000)).isEqualTo(54_000);
        }

        @Test
        void 할인_금액에_소수점이_생기면_버린다() {
            // 10,005 × 0.9 = 9,004.5 → 9,004. VIP 라 배송비도 없다
            assertThat(주문한다(Grade.VIP, 10_005)).isEqualTo(9_004);
        }
    }

    @Nested
    @DisplayName("배송비")
    class 배송비 {

        @Test
        void 정확히_5만원이면_배송비가_없다() {
            assertThat(주문한다(Grade.NORMAL, 50_000)).isEqualTo(50_000);
        }

        @Test
        void 금액이_5만원에서_1원_모자라면_배송비_3000원이_붙는다() {
            assertThat(주문한다(Grade.NORMAL, 49_999)).isEqualTo(52_999);
        }

        @Test
        void VIP_회원은_5만원_미만이어도_배송비를_내지_않는다() {
            assertThat(주문한다(Grade.VIP, 10_000)).isEqualTo(9_000);
        }

        @Test
        void 배송비_판단은_쿠폰까지_할인한_금액으로_한다() {
            // 55,000 → 등급 52,250 → 쿠폰 47,025. 5만원 밑으로 내려가 배송비가 붙는다
            쿠폰을_둔다(aCoupon().code("TEN").rate(10).build());
            assertThat(주문한다(Grade.GOLD, 55_000, "TEN")).isEqualTo(50_025);
        }
    }

    @Nested
    @DisplayName("정액 쿠폰")
    class 정액_쿠폰 {

        @Test
        void 등급을_할인한_금액에서_뺀다() {
            // 60,000 → 등급 57,000 → 쿠폰 52,000
            쿠폰을_둔다(aCoupon().code("FIVE").fixedAmount(5_000).build());
            assertThat(주문한다(Grade.GOLD, 60_000, "FIVE")).isEqualTo(52_000);
        }

        @Test
        void 깎은_만큼_배송비가_붙어_제자리로_돌아온다() {
            // 30,000 → 쿠폰 27,000 → 배송비 30,000
            쿠폰을_둔다(aCoupon().code("THREE").fixedAmount(3_000).build());
            assertThat(주문한다(Grade.NORMAL, 30_000, "THREE")).isEqualTo(30_000);
        }

        @Test
        void 주문_금액보다_큰_쿠폰을_써도_0원까지만_깎인다() {
            // 3단계에서 고친 버그. 전에는 1,000 → -4,000 → 배송비 -1,000 이었다
            // 지금은 1,000 → 0 → 배송비 3,000
            쿠폰을_둔다(aCoupon().code("BIG").fixedAmount(5_000).build());
            assertThat(주문한다(Grade.NORMAL, 1_000, "BIG")).isEqualTo(3_000);
        }
    }

    @Nested
    @DisplayName("정률 쿠폰")
    class 정률_쿠폰 {

        @Test
        void 등급을_할인한_금액에_다시_적용된다() {
            // 상품의 10% 는 10,000 원이지만 95,000 원의 10% 인 9,500 원만 깎인다
            쿠폰을_둔다(aCoupon().code("TEN").rate(10).build());
            assertThat(주문한다(Grade.GOLD, 100_000, "TEN")).isEqualTo(85_500);
        }
    }

    @Nested
    @DisplayName("무료 배송 쿠폰")
    class 무료_배송_쿠폰 {

        @Test
        void 할인_전_금액이_1만원_이상이면_배송비를_없앤다() {
            쿠폰을_둔다(aCoupon().code("FREE").freeShipping().build());
            assertThat(주문한다(Grade.NORMAL, 10_000, "FREE")).isEqualTo(10_000);
        }

        @Test
        void 할인_전_금액이_1만원_미만이면_배송비가_그대로_붙는다() {
            쿠폰을_둔다(aCoupon().code("FREE").freeShipping().build());
            assertThat(주문한다(Grade.NORMAL, 9_999, "FREE")).isEqualTo(12_999);
        }

        @Test
        void 무료_배송_기준은_등급_할인_전_금액으로_본다() {
            // 등급 할인 후에는 9,500 원이지만 할인 전 10,000 원이라 무료 배송이 된다
            쿠폰을_둔다(aCoupon().code("FREE").freeShipping().build());
            assertThat(주문한다(Grade.GOLD, 10_000, "FREE")).isEqualTo(9_500);
        }

        @Test
        void VIP_회원은_쓸_수_없다() {
            쿠폰을_둔다(aCoupon().code("FREE").freeShipping().build());
            assertThatThrownBy(() -> 주문한다(Grade.VIP, 10_000, "FREE"))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    @Nested
    @DisplayName("일요일 할인")
    class 일요일_할인 {

        @Test
        void 일요일에는_1000원이_빠진다() {
            Member member = 회원을_둔다(Grade.GOLD);
            Product product = 상품을_둔다(60_000, 10);
            assertThat(주문_서비스(일요일).order(member.getId(), List.of(product.getId()), List.of(1), null, 0).getPayment())
                    .isEqualTo(56_000);
        }

        @Test
        void 배송비_뒤에_빠지지만_0원_밑으로_내려가지_않는다() {
            // 3단계에서 고친 버그. 전에는 -2,000 이었다
            // 지금은 1,000 → 0 → 배송비 3,000 → 일요일 2,000
            쿠폰을_둔다(aCoupon().code("BIG").fixedAmount(5_000).build());
            Member member = 회원을_둔다(Grade.NORMAL);
            Product product = 상품을_둔다(1_000, 10);
            assertThat(주문_서비스(일요일).order(member.getId(), List.of(product.getId()), List.of(1), "BIG", 0).getPayment())
                    .isEqualTo(2_000);
        }
    }

    @Nested
    @DisplayName("재고")
    class 재고 {

        @Test
        void 주문한_수량만큼_줄어든다() {
            Member member = 회원을_둔다(Grade.NORMAL);
            Product product = 상품을_둔다(10_000, 5);

            orderService.order(member.getId(), List.of(product.getId()), List.of(2), null, 0);

            assertThat(product.getStock()).isEqualTo(3);
        }

        @Test
        void 재고보다_많이_주문하면_거절되고_재고는_그대로다() {
            Member member = 회원을_둔다(Grade.NORMAL);
            Product product = 상품을_둔다(10_000, 1);

            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(2), null, 0))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("재고 부족");
            assertThat(product.getStock()).isEqualTo(1);
            // 재고를 먼저 확인하므로 결제도 메일도 나가지 않는다
            assertThat(paymentClient.amount()).isNull();
            assertThat(emailSender.content()).isNull();
        }
    }

    @Nested
    @DisplayName("포인트")
    class 포인트 {

        @Test
        void 사용_조건을_어기면_재고도_결제도_포인트도_바뀌지_않는다() {
            Member member = 회원을_둔다(Grade.NORMAL);
            member.earn(2_000);
            Product product = 상품을_둔다(30_000, 5);

            assertThatThrownBy(() -> orderService.order(
                    member.getId(), List.of(product.getId()), List.of(1), null, 3_000))
                    .isInstanceOf(IllegalArgumentException.class);

            assertThat(member.point()).as("보유 포인트").isEqualTo(2_000);
            assertThat(product.getStock()).as("재고").isEqualTo(5);
            assertThat(paymentClient.amount()).as("결제").isNull();
            assertThat(emailSender.content()).as("메일").isNull();
        }

        @Test
        void 결제_금액보다_많은_포인트를_쓰면_아무것도_바뀌지_않는다() {
            Member member = 회원을_둔다(Grade.VIP);
            member.earn(100_000);
            Product product = 상품을_둔다(20_000, 5);

            assertThatThrownBy(() -> orderService.order(
                    member.getId(), List.of(product.getId()), List.of(1), null, 20_000))
                    .isInstanceOf(IllegalArgumentException.class);

            assertThat(member.point()).isEqualTo(100_000);
            assertThat(product.getStock()).isEqualTo(5);
            assertThat(paymentClient.amount()).isNull();
        }
    }

    @Nested
    @DisplayName("외부 호출")
    class 외부_호출 {

        @Test
        void 최종_금액으로_결제하고_결과를_메일로_보낸다() {
            Member member = memberRepository.save(
                    aMember().grade(Grade.GOLD).cardNo("1111-2222").email("chulsoo@nextstep.camp").build());
            Product product = 상품을_둔다(60_000, 10);

            orderService.order(member.getId(), List.of(product.getId()), List.of(1), null, 0);

            assertThat(paymentClient.cardNo()).isEqualTo("1111-2222");
            assertThat(paymentClient.amount()).isEqualTo(57_000);
            assertThat(emailSender.to()).isEqualTo("chulsoo@nextstep.camp");
            assertThat(emailSender.content()).isEqualTo("주문 완료: 57000");
        }
    }

    @Nested
    @DisplayName("알려진 결함")
    class 알려진_결함 {

        /** 없는 쿠폰 코드를 주면 findByCode 가 null 을 돌려주고 그대로 쓴다. 3단계에서 고친다. */
        @Test
        void 없는_쿠폰_코드를_주면_NullPointerException_이_난다() {
            Member member = 회원을_둔다(Grade.NORMAL);
            Product product = 상품을_둔다(10_000, 10);

            assertThatThrownBy(() -> orderService.order(
                    member.getId(), List.of(product.getId()), List.of(1), "없는코드", 0))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    // ---- 도우미 ----

    private static Clock 시계(LocalDate 날짜) {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(날짜.atStartOfDay(zone).toInstant(), zone);
    }

    private OrderService 주문_서비스(Clock clock) {
        return new OrderService(memberRepository, productRepository, couponRepository,
                paymentClient, emailSender, clock);
    }

    private Member 회원을_둔다(Grade 등급) {
        return memberRepository.save(aMember().grade(등급).build());
    }

    private Product 상품을_둔다(int 가격, int 재고) {
        return productRepository.save(aProduct().price(가격).stock(재고).build());
    }

    private void 쿠폰을_둔다(nextstep.coupon.domain.Coupon 쿠폰) {
        couponRepository.save(쿠폰);
    }

    private int 주문한다(Grade 등급, int 가격) {
        return 주문한다(등급, 가격, null);
    }

    private int 주문한다(Grade 등급, int 가격, String 쿠폰_코드) {
        Member member = 회원을_둔다(등급);
        Product product = 상품을_둔다(가격, 10);
        return orderService.order(member.getId(), List.of(product.getId()), List.of(1), 쿠폰_코드, 0)
                .getPayment();
    }
}
