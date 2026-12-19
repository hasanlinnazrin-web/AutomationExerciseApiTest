package ApiTest;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

    public class ApiTest {

        static final long TS = System.currentTimeMillis();
        static final String EMAIL = "main" + TS + "@mail.com";    // API 7, 13, 14 ucun
        static final String EMAIL2 = "second" + TS + "@mail.com"; // API 11, 12 ucun
        static final String PASSWORD = "Test12345";

        @BeforeClass
        public void setup() {
            RestAssured.baseURI = "https://automationexercise.com/api";
            Response r = withUserFields(given(), EMAIL, "Main User").post("/createAccount");
            Assert.assertEquals(code(r), 201, "Hazirlig: esas hesab yaradila bilmedi");
        }

        @AfterClass
        public void cleanup() {
            given().formParam("email", EMAIL).formParam("password", PASSWORD).delete("/deleteAccount");
        }

        // ---- komekci metodlar ----
        private static int code(Response r) {
            return JsonPath.from(r.asString()).getInt("responseCode");
        }

        private static String message(Response r) {
            return JsonPath.from(r.asString()).getString("message");
        }

        private static RequestSpecification withUserFields(RequestSpecification spec, String email, String name) {
            return spec
                    .formParam("name", name)
                    .formParam("email", email)
                    .formParam("password", PASSWORD)
                    .formParam("title", "Mr")
                    .formParam("birth_date", "10")
                    .formParam("birth_month", "5")
                    .formParam("birth_year", "1995")
                    .formParam("firstname", "Test")
                    .formParam("lastname", "User")
                    .formParam("company", "QA Co")
                    .formParam("address1", "Street 1")
                    .formParam("address2", "Street 2")
                    .formParam("country", "Azerbaijan")
                    .formParam("zipcode", "1000")
                    .formParam("state", "Baku")
                    .formParam("city", "Baku")
                    .formParam("mobile_number", "501234567");
        }

        // ========== API 1: GET /productsList ==========
        @Test(priority = 1)
        public void api1_getAllProducts() {
            Response r = given().get("/productsList");
            Assert.assertEquals(code(r), 200);
            Assert.assertTrue(r.asString().contains("products"));
        }

        // ========== API 2: POST /productsList ==========
        @Test(priority = 2)
        public void api2_postToProductsList() {
            Response r = given().post("/productsList");
            Assert.assertEquals(code(r), 405);
            Assert.assertEquals(message(r), "This request method is not supported.");
        }

        // ========== API 3: GET /brandsList ==========
        @Test(priority = 3)
        public void api3_getAllBrands() {
            Response r = given().get("/brandsList");
            Assert.assertEquals(code(r), 200);
            Assert.assertTrue(r.asString().contains("brands"));
        }

        // ========== API 4: PUT /brandsList ==========
        @Test(priority = 4)
        public void api4_putToBrandsList() {
            Response r = given().put("/brandsList");
            Assert.assertEquals(code(r), 405);
            Assert.assertEquals(message(r), "This request method is not supported.");
        }

        // ========== API 5: POST /searchProduct ==========
        @Test(priority = 5)
        public void api5_searchProduct() {
            Response r = given().formParam("search_product", "top").post("/searchProduct");
            Assert.assertEquals(code(r), 200);
            Assert.assertTrue(r.asString().contains("products"));
        }

        // ========== API 6: POST /searchProduct (parametrsiz) ==========
        @Test(priority = 6)
        public void api6_searchProductWithoutParam() {
            Response r = given().post("/searchProduct");
            Assert.assertEquals(code(r), 400);
            Assert.assertEquals(message(r), "Bad request, search_product parameter is missing in POST request.");
        }

        // ========== API 7: POST /verifyLogin (duzgun) ==========
        @Test(priority = 7)
        public void api7_verifyLoginValid() {
            Response r = given().formParam("email", EMAIL).formParam("password", PASSWORD).post("/verifyLogin");
            Assert.assertEquals(code(r), 200);
            Assert.assertEquals(message(r), "User exists!");
        }

        // ========== API 8: POST /verifyLogin (email yoxdur) ==========
        @Test(priority = 8)
        public void api8_verifyLoginWithoutEmail() {
            Response r = given().formParam("password", PASSWORD).post("/verifyLogin");
            Assert.assertEquals(code(r), 400);
            Assert.assertEquals(message(r), "Bad request, email or password parameter is missing in POST request.");
        }

        // ========== API 9: DELETE /verifyLogin ==========
        @Test(priority = 9)
        public void api9_deleteVerifyLogin() {
            Response r = given().delete("/verifyLogin");
            Assert.assertEquals(code(r), 405);
            Assert.assertEquals(message(r), "This request method is not supported.");
        }

        // ========== API 10: POST /verifyLogin (yanlis) ==========
        @Test(priority = 10)
        public void api10_verifyLoginInvalid() {
            Response r = given().formParam("email", "yoxdur@mail.com").formParam("password", "sehv").post("/verifyLogin");
            Assert.assertEquals(code(r), 404);
            Assert.assertEquals(message(r), "User not found!");
        }

        // ========== API 11: POST /createAccount ==========
        @Test(priority = 11)
        public void api11_createAccount() {
            Response r = withUserFields(given(), EMAIL2, "Second User").post("/createAccount");
            Assert.assertEquals(code(r), 201);
            Assert.assertEquals(message(r), "User created!");
        }

        // ========== API 12: DELETE /deleteAccount ==========
        @Test(priority = 12)
        public void api12_deleteAccount() {
            Response r = given().formParam("email", EMAIL2).formParam("password", PASSWORD).delete("/deleteAccount");
            Assert.assertEquals(code(r), 200);
            Assert.assertEquals(message(r), "Account deleted!");
        }

        // ========== API 13: PUT /updateAccount ==========
        @Test(priority = 13)
        public void api13_updateAccount() {
            Response r = withUserFields(given(), EMAIL, "Main User Updated").put("/updateAccount");
            Assert.assertEquals(code(r), 200);
            Assert.assertEquals(message(r), "User updated!");
        }

        // ========== API 14: GET /getUserDetailByEmail ==========
        @Test(priority = 14)
        public void api14_getUserByEmail() {
            Response r = given().queryParam("email", EMAIL).get("/getUserDetailByEmail");
            Assert.assertEquals(code(r), 200);
            Assert.assertTrue(r.asString().contains(EMAIL));
        }
    }

