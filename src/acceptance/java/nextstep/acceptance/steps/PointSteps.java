package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.PointApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioContext;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;

import static nextstep.acceptance.support.GradeNames.등급;
import static org.assertj.core.api.Assertions.assertThat;

/** 포인트 지급 API 는 없으므로 Given 에서는 리포지토리로 직접 넣는다. */
public class PointSteps {

    private final ScenarioContext context;

    @Autowired
    private MemberRepository memberRepository;

    private ExtractableResponse<Response> 주문_응답;

    public PointSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("등급이 {string}이고 포인트가 {int}점인 회원 {string}(이)(가) 있다")
    public void 포인트를_가진_회원이_있다(String 등급, int 포인트, String 이름) {
        Member member = memberRepository.save(new Member(이름, 등급(등급), "1234-5678", 이름 + "@nextstep.camp"));
        member.earn(포인트);
        memberRepository.save(member);
        context.회원을_기억한다(이름, member.getId());
    }

    @When("회원 {string}(이)(가) 상품 {string} {int}개를 포인트 {int}점으로 주문한다")
    public void 포인트로_주문한다(String 이름, String 상품, int 수량, int 포인트) {
        주문_응답 = OrderApi.주문한다(context.회원(이름), ProductApi.이름으로_id를_찾는다(상품), 수량, null, 포인트);
    }

    @Then("적립 포인트는 {int}점이다")
    public void 적립_포인트(int 포인트) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(주문_응답.jsonPath().getInt("earnedPoint")).as("적립 포인트").isEqualTo(포인트);
    }

    @Then("주문이 실패한다고 응답한다")
    public void 주문이_실패한다() {
        assertThat(주문_응답.statusCode()).as("주문 응답").isNotEqualTo(200);
    }

    @Then("회원 {string}의 포인트는 {int}점이다")
    public void 보유_포인트(String 이름, int 포인트) {
        ExtractableResponse<Response> response = PointApi.조회한다(context.회원(이름));
        assertThat(response.statusCode()).as("포인트 조회 응답").isEqualTo(200);
        assertThat(response.jsonPath().getInt("point")).as("보유 포인트").isEqualTo(포인트);
    }
}
