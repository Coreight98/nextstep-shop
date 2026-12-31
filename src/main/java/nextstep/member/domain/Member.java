package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.AttributeOverride;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private String cardNo;

    private String email;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "point"))
    private Point point = new Point(0);

    public Member(String name, Grade grade, String cardNo, String email) {
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
    }

    public static Member join(String name) {
        return new Member(name, Grade.NORMAL, null, null);
    }

    public void changeGrade(Grade grade) {
        this.grade = grade;
    }

    /** 적립 대상 금액에서 등급 비율만큼 쌓고, 쌓은 포인트를 돌려준다. */
    public int earnFrom(int amount) {
        int earned = grade.earnedFrom(amount);
        this.point = point.earn(earned);
        return earned;
    }

    public void earn(int earned) {
        this.point = point.earn(earned);
    }

    public void usePoint(int used) {
        this.point = point.use(used);
    }

    public int point() {
        return point.value();
    }
}
