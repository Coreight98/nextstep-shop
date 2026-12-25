package nextstep.coupon.domain;

import lombok.Getter;

import java.util.Arrays;

/** 쿠폰 종류. 코드 값은 coupon.type 컬럼에 그대로 저장된다. */
@Getter
public enum CouponType {

    FIXED_AMOUNT(1),
    RATE(2),
    FREE_SHIPPING(3);

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    public static CouponType from(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 쿠폰 종류다: " + code));
    }
}
