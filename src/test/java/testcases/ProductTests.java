package testcases;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payloads.Payload;
import pojo.Product;
import routes.Routes;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.*;

import java.util.List;

public class ProductTests extends BaseClass{
	
	//Test to retrieve all products
	@Test
	public void testGetAllProducts() {
		given()
			
		.when()
			.get(Routes.GET_ALL_PRODUCTS)
		.then()
			.statusCode(200)
			.log().body()
			.body("size()", greaterThan(0));
	}
	
	@Test
	public void testGetSingleProductByIds() {
		int productId=configReader.getIntProperty("productId");
		
		given()
			.pathParam("id", productId)
		.when()
			.get(Routes.GET_PRODUCT_BY_ID)
		.then()
			.log().body();
	}
	@Test
	public void testGetLimitedProducts() {
		
		given()
			.pathParam("limit", 3)
		.when()
			.get(Routes.GET_PRODUCTS_WITH_LIMIT)
		.then()
			.statusCode(200)
			.body("size()", equalTo(3))
			.log().body();
	}
	
	@Test
	public void testGetSortedProductsDescending() {
		
	Response response=given()
			.pathParam("order", "desc")
		.when()
			.get(Routes.GET_PRODUCTS_SORTED)
		.then()
			.statusCode(200)
			.log().body()
			.extract().response();
	
		List<Integer> productId=response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedDescending(productId), is(true));
		
	}
	
	@Test(enabled = true)
	public void testGetSortedProductsAsc() {
		
	Response response=given()
			.pathParam("order", "asc")
		.when()
			.get(Routes.GET_PRODUCTS_SORTED)
		.then()
			.statusCode(200)
			.log().body()
			.extract().response();
	
		List<Integer> productId=response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedAscending(productId), is(true));
		
	}
	
	@Test
	public void testGetAllProductCategories() {
		
		given()
		.when()
			.get(Routes.GET_ALL_CATEGORIES)
		.then()
			.statusCode(200)
			.log().body()
			.body("size()", greaterThan(0));
		
	}
	
	@Test
	public void testGetProductsByCategory() {
		
		given()
			.pathParam("category", "electronics")
		.when()
			.get(Routes.GET_PRODUCTS_BY_CATEGORY)
		.then()
			.statusCode(200)
			.log().body()
			.body("size()", greaterThan(0))
			.body("category", everyItem(notNullValue()))
			.body("category", everyItem(equalTo("electronics")));
		
	}
	
	@Test
	public void testAddNewProduct() {
		
		Product product=Payload.productPayload();
		int productId=given()
			.contentType(ContentType.JSON)
			.body(product)
		.when()
			.post(Routes.CREATE_PRODUCT)
		.then()
			.log().body()
			.statusCode(201)
			.body("id", notNullValue())
			.body("title", equalTo(product.getTitle()))
			.extract().jsonPath().getInt("id");
		
		System.out.println(productId);
		
	}
	
	@Test
	public void testUpdateProduct() {
		int productId=configReader.getIntProperty("productId");

		Product updatedPayload=Payload.productPayload();
		given()
			.contentType(ContentType.JSON)
			.body(updatedPayload)
			.pathParam("id", productId)
		.when()
			.put(Routes.UPDATE_PRODUCT)
		.then()
			.log().body()
			.statusCode(200)
			.body("title", equalTo(updatedPayload.getTitle()));
		
	}

	@Test
	public void testDeleteProduct() {
		int productId=configReader.getIntProperty("productId");

		given()
			.pathParam("id", productId)
		.when()
			.delete(Routes.DELETE_PRODUCT)
		.then()
			.statusCode(200);
		
	}

}
