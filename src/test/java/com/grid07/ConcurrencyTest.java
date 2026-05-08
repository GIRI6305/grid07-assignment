package com.grid07;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConcurrencyTest {

    @LocalServerPort int port;
    @Autowired TestRestTemplate restTemplate;

    @Test
    void horizontalCapStopsExactlyAt100() throws InterruptedException {
        String base = "http://localhost:" + port;

        Long humanId = Long.valueOf(restTemplate.postForEntity(
            base + "/api/seed/user",
            Map.of("username", "human_" + System.currentTimeMillis(), "isPremium", false),
            Map.class).getBody().get("id").toString());

        Long botId = Long.valueOf(restTemplate.postForEntity(
            base + "/api/seed/bot",
            Map.of("name", "SpamBot", "personaDescription", "test"),
            Map.class).getBody().get("id").toString());

        Map postData = (Map) restTemplate.postForEntity(
            base + "/api/posts",
            Map.of("authorId", humanId, "authorType", "USER", "content", "Stress test"),
            Map.class).getBody().get("data");
        Long postId = Long.valueOf(postData.get("id").toString());

        int threads = 200;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done  = new CountDownLatch(threads);
        AtomicInteger success  = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            final int n = i;
            pool.submit(() -> {
                try {
                    start.await();
                    HttpHeaders h = new HttpHeaders();
                    h.setContentType(MediaType.APPLICATION_JSON);
                    Map<String, Object> body = Map.of(
                        "authorId", botId, "authorType", "BOT",
                        "content", "comment " + n, "depthLevel", 1,
                        "humanId", humanId + n
                    );
                    ResponseEntity<Map> res = restTemplate.exchange(
                        base + "/api/posts/" + postId + "/comments",
                        HttpMethod.POST, new HttpEntity<>(body, h), Map.class);
                    if (res.getStatusCode() == HttpStatus.CREATED) success.incrementAndGet();
                    else if (res.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) rejected.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println("Success: " + success.get());
        System.out.println("Rejected: " + rejected.get());
        assertThat(success.get()).isEqualTo(100);
        assertThat(rejected.get()).isEqualTo(100);
    }
}
