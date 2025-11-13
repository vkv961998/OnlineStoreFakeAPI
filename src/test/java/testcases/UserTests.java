package testcases;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payloads.Payload;
import pojo.User;
import routes.Routes;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

import static org.hamcrest.MatcherAssert.*;
public class UserTests extends BaseClass{
	
	//1) Fetch all the users	
	@Test
	public void getAllUsers() {
		given()
		.when()
			.get(Routes.GET_ALL_USERS)
		.then()
			.statusCode(200)
			.contentType(ContentType.JSON)
			.body("size()", greaterThan(0))
			.log().body();
	}
	
	//2) Fetch users by ID
	@Test
	public void testUserByID() {
		int userId=configReader.getIntProperty("userId");
		
		given()
			.pathParam("id", userId)
		.when()
			.get(Routes.GET_USER_BY_ID)
		.then()
			.statusCode(200)
			.log().body();
	}
	@Test
	public void testGetUserWithLimit() {
		int limit=configReader.getIntProperty("limit");
		given()
			.pathParam("limit", limit)
		.when()
			.get(Routes.GET_USERS_WITH_LIMIT)
		.then()
			.statusCode(200)
			.body("size()", equalTo(3))
			.log().body();
	}
	
	//4) Fetch users sorted in descending order
	@Test
	public void testGetUsersSorted() {
		Response response=given()
			.pathParam("order", "desc")
		.when()
			.get(Routes.GET_USERS_SORTED)
		.then()
			.statusCode(200)
			.log().body()
			.extract().response();
		
		List<Integer> userIds=response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedDescending(userIds), is(true));
	}
	@Test
	public void testGetUsersSortedAsc() {
		Response response=given()
			.pathParam("order", "desc")
		.when()
			.get(Routes.GET_USERS_SORTED)
		.then()
			.statusCode(200)
			.log().body()
			.extract().response();
		
		List<Integer> userIds=response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedAscending(userIds), is(true));
	}
	//6) Test add create a new user
	@Test
	public void testCreateUser() {
		User newUser=Payload.userPayload();	
		int id=given()
			.contentType(ContentType.JSON)
			.body(newUser)
		.when()
			.post(Routes.CREATE_USER)
		.then()
			.statusCode(201)
			.log().body()
			.body("id", notNullValue())
			.extract().jsonPath().getInt("id");
		System.out.println(id);
	}
	@Test
	public void testToUpdateUser() {
		int userId=configReader.getIntProperty("userId");
		User updateUserPayload=Payload.userPayload();	
		given()
			.pathParam("id", userId)
			.contentType(ContentType.JSON)
			.body(updateUserPayload)
		.when()
			.put(Routes.UPDATE_USER)
		.then()
			.statusCode(200)
			.log().body()
			.body("username", equalTo(updateUserPayload.getUsername()));
	}
	@Test
	public void deleteUser() {
		int userId=configReader.getIntProperty("userId");
		given()
			.pathParam("id", userId)
		.when()
			.get(Routes.DELETE_USER)
		.then()
			.statusCode(200)
			.log().body();
	}
}
