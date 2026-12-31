package nextstep.member.domain;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.MemberBuilder.aMember;
import static org.assertj.core.api.Assertions.assertThat;

class MemberPointTest {

    @Test
    void 일반_회원은_1퍼센트를_적립한다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        member.earnFrom(30_000);

        assertThat(member.point()).isEqualTo(300);
    }

    @Test
    void 골드_회원은_2퍼센트를_적립한다() {
        Member member = aMember().grade(Grade.GOLD).build();

        member.earnFrom(52_000);

        assertThat(member.point()).isEqualTo(1_040);
    }

    @Test
    void VIP_회원은_3퍼센트를_적립한다() {
        Member member = aMember().grade(Grade.VIP).build();

        member.earnFrom(15_000);

        assertThat(member.point()).isEqualTo(450);
    }

    @Test
    void 적립_포인트의_1점_미만은_버린다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        member.earnFrom(1_050);

        assertThat(member.point()).isEqualTo(10);
    }

    @Test
    void 사용하면_보유_포인트가_줄어든다() {
        Member member = aMember().grade(Grade.GOLD).build();
        member.earn(10_000);

        member.usePoint(5_000);

        assertThat(member.point()).isEqualTo(5_000);
    }
}
