package nextstep.acceptance.support;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class PointApi {

    private PointApi() {
    }

    public static ExtractableResponse<Response> 조회한다(Long 회원_id) {
        return given()
                .when().get("/members/{id}/points", 회원_id)
                .then().extract();
    }
}
