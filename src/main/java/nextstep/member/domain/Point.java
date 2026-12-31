package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.persistence.Embeddable;

/** 보유 포인트. 1포인트는 1원이고 100점 단위로만 쓸 수 있다. */
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Point {

    private static final int USE_UNIT = 100;

    private int value;

    public Point(int value) {
        this.value = value;
    }

    public Point earn(int earned) {
        return new Point(value + earned);
    }

    public Point use(int used) {
        validate(used);
        return new Point(value - used);
    }

    public int value() {
        return value;
    }

    private void validate(int used) {
        if (used < 0) {
            throw new IllegalArgumentException("사용할 포인트는 0점 이상이어야 한다: " + used);
        }
        if (used % USE_UNIT != 0) {
            throw new IllegalArgumentException("포인트는 " + USE_UNIT + "점 단위로만 쓸 수 있다: " + used);
        }
        if (used > value) {
            throw new IllegalArgumentException("보유 포인트보다 많이 쓸 수 없다: " + used + " / " + value);
        }
    }
}
