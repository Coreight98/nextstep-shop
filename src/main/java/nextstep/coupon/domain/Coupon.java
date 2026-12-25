package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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
}
