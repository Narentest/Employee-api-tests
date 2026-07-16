package api.clients;

import api.config.ApiConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class EmployeeClient {
    private static final Logger log = LogManager.getLogger(EmployeeClient.class);
    private String token;

    public EmployeeClient() {
        RestAssured.baseURI = ApiConfig.BASE_URL;
    }

    private RequestSpecification request() {
        RequestSpecification spec = given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON);

        if (token != null) {
            spec.header("Authorization", "Bearer " + token);
        }
        return spec;
    }

    public void login(String username, String password) {
        log.info("Attempting authentication setup for user: {}", username);
        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);

        Response response = request()
                .body(credentials)
                .when()
                .post("/hr/login");

        this.token = response.path("token");
        log.info("Authentication completed successfully.");
    }

    // Handles text/plain responses safely by skipping content-type filters
    public Response getAllEmployeesWithoutAuth() {
        log.info("Sending non-authenticated GET call to /employees");
        return given()
                .filter(new AllureRestAssured())
                .when()
                .get("/employees");
    }

    public Response createEmployee(Map<String, Object> payload) {
        log.info("Posting new user entity payload to /employees");
        return request().body(payload).when().post("/employees");
    }

    public Response getEmployee(String employeeId) {
        log.info("Fetching employee profile data using Identifier: {}", employeeId);
        return request().pathParam("id", employeeId).when().get("/employees/{id}");
    }

    public Response getAllEmployees() {
        log.info("Requesting full enterprise workspace employee registry dump.");
        return request().when().get("/employees");
    }

    public Response updateEmployee(String employeeId, Map<String, Object> payload) {
        log.info("Sending record adjustment transaction update package for ID: {}", employeeId);
        return request().pathParam("id", employeeId).body(payload).when().put("/employees/{id}");
    }

    public Response deleteEmployee(String employeeId) {
        log.info("Issuing termination deletion workflow execution for Target ID: {}", employeeId);
        return request().pathParam("id", employeeId).when().delete("/employees/{id}");
    }
}