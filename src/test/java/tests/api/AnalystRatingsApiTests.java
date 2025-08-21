package api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class AnalystRatingsApiTests {

    private final String API_ENDPOINT = "http://forecast.eu.internal.api.investing.com/v1/instruments/6408/ratings?domain_id=1&limit=5";

    @Test(priority = 1)
    public void testApiReturnsCorrectDataForFirstFiveRatings() {
        Response apiResponse = given()
                .when()
                .get(API_ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();

        JsonPath jsonPath = apiResponse.jsonPath();
        List<Map<String, Object>> apiRatings = jsonPath.getList("");

        Assert.assertEquals(apiRatings.size(), 5, "API did not return the expected number of ratings.");

        Map<String, Object> firstRating = apiRatings.get(0);
        Assert.assertEquals(firstRating.get("firm_name"), "Melius", "Firm name mismatch for first rating.");
        Assert.assertEquals(firstRating.get("rating"), "Buy", "Rating mismatch for first rating.");
        Assert.assertEquals(firstRating.get("price_target"), 260.0, "Price target mismatch for first rating.");

        Map<String, Object> secondRating = apiRatings.get(1);
        Assert.assertEquals(secondRating.get("firm_name"), "BofA Securities", "Firm name mismatch for second rating.");
        Assert.assertEquals(secondRating.get("rating"), "Buy", "Rating mismatch for second rating.");
        Assert.assertEquals(secondRating.get("price_target"), 250.0, "Price target mismatch for second rating.");
    }
}
