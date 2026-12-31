package nextstep.member.domain;

/** 회원 등급. 등급마다 할인율과 적립률이 다르고, 배송비를 내지 않는 등급이 있다. */
public enum Grade {

    NORMAL(1.0, false, 1),
    GOLD(0.95, false, 2),
    VIP(0.9, true, 3);

    private final double discountRate;
    private final boolean freeShipping;
    private final int earnRate;

    Grade(double discountRate, boolean freeShipping, int earnRate) {
        this.discountRate = discountRate;
        this.freeShipping = freeShipping;
        this.earnRate = earnRate;
    }

    /** 적립 대상 금액에서 쌓이는 포인트. 1점 미만은 버린다. */
    public int earnedFrom(int amount) {
        return amount * earnRate / 100;
    }

    /** 등급 할인을 적용한 금액. 1원 미만은 버린다. */
    public int discount(int amount) {
        return (int) (amount * discountRate);
    }

    public boolean hasFreeShipping() {
        return freeShipping;
    }
}
