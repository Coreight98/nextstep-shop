package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @Convert(converter = CouponTypeConverter.class)
    private CouponType type;

    private int amount;

    private int rate;

    public Coupon(String code, CouponType type, int amount, int rate) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    /** 쿠폰 종류에 맞게 할인한 금액을 돌려준다. */
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return type.applyTo(amount, this, grade);
    }
}
