package demo.bdd;

import com.sun.net.httpserver.HttpServer;
import demo.App;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import java.net.URI;
import java.net.http.*;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

public class TransactionSteps {

    private final HttpClient client = HttpClient.newHttpClient();
    private HttpServer server;
    private String baseUrl;
    private HttpResponse<String> response;

    @Before
    public void startServer() throws Exception {
        server = App.start(0);
        baseUrl = "http://localhost:" + server.getAddress().getPort() + "/transactions";
    }

    @After
    public void stopServer() {
        server.stop(0);
    }

    @Given("the transaction service is running")
    public void serviceIsRunning() {
        assertNotNull(server);
    }

    @When("I request all transactions")
    public void requestAll() throws Exception {
        response = client.send(HttpRequest.newBuilder(URI.create(baseUrl)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @When("I create a transaction {string} for {double}")
    public void create(String description, double amount) throws Exception {
        String body = String.format(Locale.ROOT, "{\"description\":\"%s\",\"amount\":%s}", description, amount);
        response = client.send(HttpRequest.newBuilder(URI.create(baseUrl))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Then("the response status is {int}")
    public void statusIs(int expected) {
        assertEquals(expected, response.statusCode());
    }

    @Then("the response contains {string}")
    public void bodyContains(String text) {
        assertTrue(response.body().contains(text), "Body was: " + response.body());
    }
}