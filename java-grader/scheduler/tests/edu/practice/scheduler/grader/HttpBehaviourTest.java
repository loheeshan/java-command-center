package edu.practice.scheduler.grader;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.annotation.DirtiesContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/** Real HTTP against the running app: Task 4 (controller + handler) and Section B. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HttpBehaviourTest {

    @Autowired
    Environment env;

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String BASE_PLAN = "{\"nowTick\":0,\"horizon\":6,\"cpuCapacity\":6,\"memoryCapacity\":10000}";

    record Res(int status, String body) {
        JsonNode json() {
            try {
                return JSON.readTree(body);
            } catch (RuntimeException e) {
                throw new AssertionError("Response body is not JSON: " + body);
            }
        }
    }

    private String base() { return "http://localhost:" + env.getProperty("local.server.port") + "/api/workloads"; }

    private Res get(String path) throws Exception {
        HttpResponse<String> r = CLIENT.send(HttpRequest.newBuilder(URI.create(base() + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
        return new Res(r.statusCode(), r.body());
    }

    private Res post(String path, String json) throws Exception {
        HttpResponse<String> r = CLIENT.send(HttpRequest.newBuilder(URI.create(base() + path))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString());
        return new Res(r.statusCode(), r.body());
    }

    private static String text(JsonNode n, String field) {
        JsonNode v = n == null ? null : n.get(field);
        return v == null || v.isNull() ? null : v.asString();
    }

    private static List<Long> ids(JsonNode arr) {
        List<Long> out = new ArrayList<>();
        for (JsonNode n : arr) out.add(n.get("id").asLong());
        return out;
    }

    private static void assertApiError(Res r, int status, String code) {
        assertEquals(status, r.status(), "expected " + status + "; body: " + r.body());
        JsonNode j = r.json();
        assertEquals(code, text(j, "code"), "ApiError code; body: " + r.body());
        assertNotNull(text(j, "message"), "ApiError message; body: " + r.body());
    }

    // ---------- Task 4: endpoints exist ----------
    @Test @Order(1)
    void t4_endpoints_mapped() throws Exception {
        Res[] calls = {
                get("/1/urgency?nowTick=0"),
                get("/ranked?nowTick=0"),
                post("/preview", BASE_PLAN),
                post("/commit", "{\"runKey\":\"probe\",\"nowTick\":0,\"horizon\":0,\"cpuCapacity\":6,\"memoryCapacity\":10000}"),
                get("/reservations"),
        };
        String[] names = {"GET /{id}/urgency", "GET /ranked", "POST /preview", "POST /commit", "GET /reservations"};
        for (int i = 0; i < calls.length; i++) {
            int st = calls[i].status();
            assertTrue(st != 404 && st != 405, names[i] + " is not mapped (got " + st + ")");
        }
    }

    // ---------- Task 4: exception handler ----------
    @Test @Order(2)
    void t4_handler_404() throws Exception {
        Res r = get("/999/urgency?nowTick=0");
        assertApiError(r, 404, "NOT_FOUND");
        assertTrue(text(r.json(), "message").contains("999"), "message should name the id: " + r.body());
    }

    @Test @Order(3)
    void t4_handler_400() throws Exception {
        assertApiError(get("/ranked?nowTick=-1"), 400, "BAD_REQUEST");
        assertApiError(get("/ranked?nowTick=abc"), 400, "BAD_REQUEST");
        assertApiError(get("/ranked"), 400, "BAD_REQUEST");
        assertApiError(post("/preview", "{not json"), 400, "BAD_REQUEST");
    }

    // ---------- Section B ----------
    @Test @Order(4)
    void b1_get_all_200_four_workloads() throws Exception {
        Res r = get("");
        assertEquals(200, r.status(), r.body());
        Set<Long> got = new TreeSet<>(ids(r.json()));
        assertEquals(Set.of(1L, 2L, 3L, 4L), got, "four seeded workloads");
        for (JsonNode n : r.json()) {
            if (n.get("id").asLong() == 2) {
                assertNotNull(n.get("deadlineTick"), "workload 2 must expose deadlineTick: " + n);
                assertEquals(4, n.get("deadlineTick").asInt());
            }
        }
    }

    @Test @Order(5)
    void b2_urgency_endpoint_200() throws Exception {
        Res r = get("/4/urgency?nowTick=0");
        assertEquals(200, r.status(), r.body());
        assertEquals(4, r.json().get("id").asLong());
        assertEquals(0, r.json().get("nowTick").asInt());
        assertEquals(985, r.json().get("urgency").asInt());
        assertEquals(110, get("/1/urgency?nowTick=5").json().get("urgency").asInt());
    }

    @Test @Order(6)
    void b3_ranked_endpoint_order() throws Exception {
        Res r = get("/ranked?nowTick=0");
        assertEquals(200, r.status(), r.body());
        assertEquals(List.of(2L, 4L, 1L, 3L), ids(r.json()));
    }

    @Test @Order(7)
    void b4_preview_endpoint_200() throws Exception {
        Res r = post("/preview", BASE_PLAN);
        assertEquals(200, r.status(), r.body());
        JsonNode sel = r.json().get("selected");
        assertNotNull(sel, "SchedulePlan.selected missing: " + r.body());
        assertEquals(List.of(2L, 4L, 1L, 3L), ids(sel));
        List<Integer> starts = new ArrayList<>();
        for (JsonNode n : sel) starts.add(n.get("startTick").asInt());
        assertEquals(List.of(0, 2, 0, 3), starts);
        assertEquals(0, r.json().get("rejected").size());

        Res tight = post("/preview", "{\"nowTick\":0,\"horizon\":3,\"cpuCapacity\":3,\"memoryCapacity\":10000}");
        List<String> reasons = new ArrayList<>();
        for (JsonNode n : tight.json().get("rejected")) reasons.add(text(n, "reason"));
        assertEquals(List.of("EXCEEDS_CAPACITY", "RELEASE_OUTSIDE_WINDOW", "NO_SLOT"), reasons, tight.body());
    }

    @Test @Order(8)
    void b6_invalid_input_400_not_500() throws Exception {
        assertApiError(post("/preview", "{\"nowTick\":0,\"horizon\":25,\"cpuCapacity\":6,\"memoryCapacity\":10000}"), 400, "BAD_REQUEST");
        assertApiError(post("/preview", "{\"nowTick\":0,\"horizon\":6,\"cpuCapacity\":0,\"memoryCapacity\":10000}"), 400, "BAD_REQUEST");
        assertApiError(post("/commit", "{\"runKey\":\"\",\"nowTick\":0,\"horizon\":6,\"cpuCapacity\":6,\"memoryCapacity\":10000}"), 400, "BAD_REQUEST");
        Res res = get("/reservations");
        assertEquals(200, res.status(), res.body());
        assertEquals(0, res.json().size(), "invalid requests must not book anything");
    }

    @Test @Order(9)
    void b5_commit_then_reservations() throws Exception {
        String body = "{\"runKey\":\"run-1\",\"nowTick\":0,\"horizon\":6,\"cpuCapacity\":6,\"memoryCapacity\":10000}";
        Res first = post("/commit", body);
        assertEquals(200, first.status(), first.body());
        assertEquals(List.of(2L, 4L, 1L, 3L), ids(first.json().get("selected")));

        Res res = get("/reservations");
        assertEquals(200, res.status(), res.body());
        assertEquals(List.of(1L, 2L, 4L, 3L), ids(res.json()), "sorted by startTick, then id");

        Res retry = post("/commit", body);
        assertEquals(200, retry.status(), retry.body());
        assertEquals(first.json(), retry.json(), "identical retry returns the same plan");
        assertEquals(4, get("/reservations").json().size(), "identical retry must not book again");
    }

    @Test @Order(10)
    void t4_handler_409() throws Exception {
        String a = "{\"runKey\":\"run-409\",\"nowTick\":100,\"horizon\":5,\"cpuCapacity\":8,\"memoryCapacity\":20000}";
        String b = "{\"runKey\":\"run-409\",\"nowTick\":100,\"horizon\":6,\"cpuCapacity\":8,\"memoryCapacity\":20000}";
        assertEquals(200, post("/commit", a).status());
        assertApiError(post("/commit", b), 409, "CONFLICT");
    }
}
