package nextstep.acceptance.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSteps {

    private final ScenarioContext context;

    public OrderSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("회원 {string}(이)(가) 상품 {string} {int}개를 주문한다")
    public void 주문한다(String 이름, String 상품, int 수량) {
        context.response = 주문한다(이름, 상품, 수량, null);
    }

    @When("회원 {string}(이)(가) 상품 {string} {int}개를 쿠폰 {string}(으)로 주문한다")
    public void 쿠폰으로_주문한다(String 이름, String 상품, int 수량, String 쿠폰) {
        context.response = 주문한다(이름, 상품, 수량, 쿠폰);
    }

    @Then("결제 금액은 {int}원이다")
    public void 결제_금액(int 금액) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("total")).as("결제 금액").isEqualTo(금액);
    }

    @Then("주문이 거절되고 이유는 {string}이다")
    public void 주문이_거절된다(String 이유) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(400);
        assertThat(context.response.jsonPath().getString("message")).as("거절 이유").isEqualTo(이유);
    }

    @Then("주문이 실패한다")
    public void 주문이_실패한다() {
        assertThat(context.response.statusCode()).as("주문 응답").isNotEqualTo(200);
    }

    private ExtractableResponse<Response> 주문한다(String 이름, String 상품, int 수량, String 쿠폰) {
        return OrderApi.주문한다(context.회원(이름), ProductApi.이름으로_id를_찾는다(상품), 수량, 쿠폰);
    }
}
