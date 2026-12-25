package nextstep.member.domain;

/** 회원 등급. 등급마다 할인율이 다르고, 배송비를 내지 않는 등급이 있다. */
public enum Grade {

    NORMAL(1.0, false),
    GOLD(0.95, false),
    VIP(0.9, true);

    private final double discountRate;
    private final boolean freeShipping;

    Grade(double discountRate, boolean freeShipping) {
        this.discountRate = discountRate;
        this.freeShipping = freeShipping;
    }

    /** 등급 할인을 적용한 금액. 1원 미만은 버린다. */
    public int discount(int amount) {
        return (int) (amount * discountRate);
    }

    public boolean hasFreeShipping() {
        return freeShipping;
    }
}
