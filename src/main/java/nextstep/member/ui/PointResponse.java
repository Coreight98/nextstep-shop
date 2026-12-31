package nextstep.member.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.member.domain.Member;

@Getter
@AllArgsConstructor
public class PointResponse {

    private Long memberId;
    private int point;

    public static PointResponse from(Member member) {
        return new PointResponse(member.getId(), member.point());
    }
}
