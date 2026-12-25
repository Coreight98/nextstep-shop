package nextstep.coupon.domain;

import lombok.Getter;
import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

import java.util.Arrays;

/** 쿠폰 종류. 종류마다 할인 방식이 다르다. 코드 값은 coupon.type 컬럼에 그대로 저장된다. */
@Getter
public enum CouponType {

    FIXED_AMOUNT(1) {
        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            return amount.minus(coupon.getAmount());
        }
    },

    RATE(2) {
        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            return amount.discountRate(coupon.getRate());
        }
    },

    FREE_SHIPPING(3) {
        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            if (grade.hasFreeShipping()) {
                throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
            }
            return amount.applyFreeShipping(MINIMUM_PRODUCT_TOTAL);
        }
    };

    /** 무료 배송 쿠폰이 먹히는 최소 상품 금액. */
    private static final int MINIMUM_PRODUCT_TOTAL = 10_000;

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    abstract OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade);

    public static CouponType from(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 쿠폰 종류다: " + code));
    }
}
