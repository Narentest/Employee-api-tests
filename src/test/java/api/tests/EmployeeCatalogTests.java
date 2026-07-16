package api.tests;

import api.clients.EmployeeClient;
import api.config.ApiConfig;
import api.data.TestDataBuilder;
import io.restassured.response.Response;
import io.qameta.allure.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@Epic("Employee Catalog Management")
@Feature("HR Administrator CRUD Operations")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EmployeeCatalogTests {

    private static final Logger log = LogManager.getLogger(EmployeeCatalogTests.class);
    private EmployeeClient client;
    private String activeEmployeeId;
    private String targetedEmail;

    @BeforeAll
    public void setupSuite() {
        log.info("Initializing segregated architectural API Test Suite Execution Context.");
        client = new EmployeeClient();
        targetedEmail = TestDataBuilder.generateUniqueEmail();
        client.login(ApiConfig.ADMIN_USER, ApiConfig.ADMIN_PASSWORD);
    }

    @Test
    @Order(1)
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify unauthenticated attempts to query the catalog are rejected with 401 Unauthorized plain text")
    public void testSecurityDenialPolicy() {
        log.info("Starting security denial policy check.");
        Response response = client.getAllEmployeesWithoutAuth();

        // Assertions adjusted to support the text/plain "Unauthorized" response body
        response.then().statusCode(401);
        String bodyText = response.asString().trim();
        org.junit.jupiter.api.Assertions.assertEquals("Unauthorized", bodyText);
        log.info("Security access validation confirmed.");
    }

    @Test
    @Order(2)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a valid HR Admin user can successfully provision a brand new employee record")
    public void testEmployeeProvisioningLifecycle() {
        log.info("Starting employee provisioning sequence.");
        Map<String, Object> newEmployee = TestDataBuilder.createEmployeePayload(targetedEmail, "Modular", "Architecture");

        Response response = client.createEmployee(newEmployee);

        // Match the live API message output: "Employee created successfully!"
        response.then()
                .statusCode(anyOf(is(200), is(201)))
                .body("message", equalTo("Employee created successfully!"))
                .body("employeeId", notNullValue());

        activeEmployeeId = response.path("employeeId");
        log.info("System generated active entity reference placeholder: {}", activeEmployeeId);
    }

    @Test
    @Order(3)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify lookup profiles can be evaluated and parsed using dynamic runtime configuration keys")
    public void testFetchProfileById() {
        Assumptions.assumeTrue(activeEmployeeId != null, "Skipping test: Dependent employee record ID creation failed.");
        log.info("Fetching profile by ID.");
        client.getEmployee(activeEmployeeId)
                .then()
                .statusCode(200)
                .body("employeeId", equalTo(activeEmployeeId));
    }

    @Test
    @Order(4)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify global catalog directories array captures newly generated operational profiles")
    public void testGlobalRegistryInclusion() {
        Assumptions.assumeTrue(activeEmployeeId != null, "Skipping test: Dependent employee record ID creation failed.");
        log.info("Verifying registry inclusion.");
        client.getAllEmployees()
                .then()
                .statusCode(200)
                .body("employeeId", hasItem(activeEmployeeId));
    }

    @Test
    @Order(5)
    @Severity(SeverityLevel.NORMAL)
    @Description("Modify employee record attributes and assess tracking system change validation")
    public void testProfileAlterationPayload() {
        Assumptions.assumeTrue(activeEmployeeId != null, "Skipping test: Dependent employee record ID creation failed.");
        log.info("Altering profile attributes.");
        Map<String, Object> updatePayload = TestDataBuilder.createEmployeePayload(targetedEmail, "ChangedName", "Architecture");
        client.updateEmployee(activeEmployeeId, updatePayload)
                .then()
                .statusCode(200);
    }

    @Test
    @Order(6)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Terminate active user profiles ensuring safe structural workflow handling")
    public void testEntityPurgeSequence() {
        Assumptions.assumeTrue(activeEmployeeId != null, "Skipping test: Dependent employee record ID creation failed.");
        log.info("Purging test employee profile.");
        client.deleteEmployee(activeEmployeeId)
                .then()
                .statusCode(200)
                .body("message", equalTo("Employee deleted successfully!"));
    }

    @Test
    @Order(7)
    @Severity(SeverityLevel.MINOR)
    @Description("Confirm deleted record locations point back safely to clean status indicators")
    public void testVerifyEntityAbsence() {
        Assumptions.assumeTrue(activeEmployeeId != null, "Skipping test: Dependent employee record ID creation failed.");
        log.info("Verifying absence of purged data profile.");
        client.getEmployee(activeEmployeeId)
                .then()
                .statusCode(404);
        log.info("Lifecycle verification flow complete.");
    }
}
