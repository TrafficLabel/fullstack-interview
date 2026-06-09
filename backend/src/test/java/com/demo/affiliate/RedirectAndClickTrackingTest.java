package com.demo.affiliate;

import com.demo.affiliate.entity.Affiliate;
import com.demo.affiliate.entity.Link;
import com.demo.affiliate.repository.AffiliateRepository;
import com.demo.affiliate.repository.ClickEventRepository;
import com.demo.affiliate.repository.LinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.HttpURLConnection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class RedirectAndClickTrackingTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("jwt.secret", () -> "test-secret-key-for-hs256-algorithm-min32chars");
        registry.add("jwt.expiration", () -> "86400000");
    }

    @LocalServerPort
    int port;

    @Autowired
    AffiliateRepository affiliateRepo;
    @Autowired
    LinkRepository linkRepo;
    @Autowired
    ClickEventRepository clickRepo;

    private final RestTemplate rest;
    private final RestTemplate noThrowRest;

    {
        var factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws java.io.IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
            }
        };
        noThrowRest = new RestTemplate(factory);
        noThrowRest.setErrorHandler(new org.springframework.web.client.DefaultResponseErrorHandler() {
            @Override
            public boolean hasError(org.springframework.http.client.ClientHttpResponse response) { return false; }
        });
        rest = new RestTemplate(factory);
    }

    private Link testLink;

    @BeforeEach
    void setup() {
        clickRepo.deleteAll();
        linkRepo.deleteAll();
        affiliateRepo.deleteAll();

        var aff = new Affiliate();
        aff.setName("Test");
        aff.setEmail("test@test.com");
        aff = affiliateRepo.save(aff);

        var link = new Link();
        link.setAffiliateId(aff.getId());
        link.setName("Test Link");
        link.setKey("testkey1");
        link.setTargetUrl("https://example.com");
        testLink = linkRepo.save(link);
    }

    @Test
    void redirectReturns302WithCorrectLocation() {
        var response = noThrowRest.getForEntity(url("/r/" + testLink.getKey()), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        assertThat(response.getHeaders().getLocation().toString()).isEqualTo("https://example.com");
    }

    @Test
    void clickEventRecordedAfterRedirect() throws Exception {
        noThrowRest.getForEntity(url("/r/" + testLink.getKey()), String.class);
        Thread.sleep(500);
        assertThat(clickRepo.countByLinkId(testLink.getId())).isGreaterThan(0);
    }

    @Test
    void nonExistentKeyReturns404() {
        assertThatThrownBy(() -> rest.getForEntity(url("/r/nonexistent"), String.class))
            .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void affiliatesEndpointWithoutAuthReturns401() {
        assertThatThrownBy(() -> rest.getForEntity(url("/api/affiliates"), String.class))
            .isInstanceOf(HttpClientErrorException.Unauthorized.class);
    }

    @Test
    void loginSetsHttpOnlyCookieAndMeReturns200() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        var loginReq = new HttpEntity<>("{\"email\":\"admin@demo.com\",\"password\":\"password123\"}", headers);
        var loginResp = rest.exchange(url("/api/auth/login"), HttpMethod.POST, loginReq, String.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        List<String> cookies = loginResp.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertThat(cookies).isNotNull();
        String cookieHeader = cookies.stream().filter(c -> c.startsWith("token=")).findFirst().orElse("");
        assertThat(cookieHeader).contains("HttpOnly");

        HttpHeaders authedHeaders = new HttpHeaders();
        authedHeaders.set(HttpHeaders.COOKIE, cookieHeader.split(";")[0]);
        var meResp = rest.exchange(url("/api/auth/me"), HttpMethod.GET, new HttpEntity<>(authedHeaders), String.class);
        assertThat(meResp.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
