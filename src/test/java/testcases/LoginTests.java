package testcases;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import payloads.Payload;
import pojo.Login;
import routes.Routes;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class LoginTests extends BaseClass{
	@Test
	public void testInvalidUserLogin() {
		Login login=Payload.loginPayload();
		given()
			.contentType(ContentType.JSON)
			.body(login)
		.when()
			.post(Routes.AUTH_LOGIN)
		.then()
			.log().body()
			.statusCode(401)
			.body(equalTo("username or password is incorrect"));
	}
	@Test
	public void testValidUserLogin() {
		String username=configReader.getProperty("username");
		String password=configReader.getProperty("password");
		Login login=new Login(username, password);

		given()
			.contentType(ContentType.JSON)
			.body(login)
		.when()
			.post(Routes.AUTH_LOGIN)
		.then()
			.log().body()
			.statusCode(201)
			.body("token", notNullValue());
	}
	
}
