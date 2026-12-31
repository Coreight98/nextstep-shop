package nextstep.acceptance.support;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public final class OrderApi {

    private OrderApi() {
    }

    public static ExtractableResponse<Response> 주문한다(Long 회원_id, Long 상품_id, int 수량, String 쿠폰_코드) {
        return 주문한다(회원_id, 상품_id, 수량, 쿠폰_코드, 0);
    }

    public static ExtractableResponse<Response> 주문한다(Long 회원_id, Long 상품_id, int 수량, String 쿠폰_코드,
                                                    int 사용_포인트) {
        Map<String, Object> body = new HashMap<>();
        body.put("memberId", 회원_id);
        body.put("productIds", List.of(상품_id));
        body.put("quantities", List.of(수량));
        body.put("couponCode", 쿠폰_코드);
        body.put("usedPoint", 사용_포인트);
        return given().contentType(JSON).body(body)
                .when().post("/orders")
                .then().extract();
    }
}
