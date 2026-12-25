package nextstep.fixture;

import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponType;

/**
 * 테스트용 쿠폰 빌더. 쿠폰 종류는 메서드 이름으로 고른다.
 * <pre>
 * Coupon fixed = aCoupon().fixedAmount(6_000).build();   // 정액
 * Coupon rate  = aCoupon().rate(10).build();             // 정률 10%
 * Coupon free  = aCoupon().freeShipping().build();       // 무료 배송
 * </pre>
 */
public class CouponBuilder {

    private String code = "COUPON-001";
    private CouponType type = CouponType.FIXED_AMOUNT;
    private int amount = 1_000;
    private int rate = 0;

    public static CouponBuilder aCoupon() {
        return new CouponBuilder();
    }

    public CouponBuilder code(String code) {
        this.code = code;
        return this;
    }

    public CouponBuilder fixedAmount(int amount) {
        this.type = CouponType.FIXED_AMOUNT;
        this.amount = amount;
        this.rate = 0;
        return this;
    }

    public CouponBuilder rate(int rate) {
        this.type = CouponType.RATE;
        this.rate = rate;
        this.amount = 0;
        return this;
    }

    public CouponBuilder freeShipping() {
        this.type = CouponType.FREE_SHIPPING;
        this.amount = 0;
        this.rate = 0;
        return this;
    }

    public Coupon build() {
        return new Coupon(code, type, amount, rate);
    }
}
