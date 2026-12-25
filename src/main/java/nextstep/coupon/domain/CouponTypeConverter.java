package nextstep.coupon.domain;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

/** coupon.type 컬럼은 INTEGER 그대로 두고 도메인만 enum 으로 다룬다. */
@Converter(autoApply = true)
public class CouponTypeConverter implements AttributeConverter<CouponType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(CouponType type) {
        return type.getCode();
    }

    @Override
    public CouponType convertToEntityAttribute(Integer code) {
        return CouponType.from(code);
    }
}
