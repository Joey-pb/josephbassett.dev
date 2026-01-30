package dev.josephbassett.portfoliowebsite;

import dev.josephbassett.portfoliowebsite.security.SendMailRateLimitFilter;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class SendMailRateLimitFilterTest {

    @Test
    void allowsRequestsUpToCapacity_thenBlocksWith429() throws ServletException, IOException {
        // Given: small capacity so the test is fast
        SendMailRateLimitFilter filter = new SendMailRateLimitFilter(2, 1);

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/sendMail");
        request.setRemoteAddr("203.0.113.10");

        // 1st request: allowed
        MockHttpServletResponse resp1 = new MockHttpServletResponse();
        MockFilterChain chain1 = new MockFilterChain();
        filter.doFilter(request, resp1, chain1);
        assertThat(resp1.getStatus()).isNotEqualTo(429);

        // 2nd request: allowed (capacity = 2)
        MockHttpServletResponse resp2 = new MockHttpServletResponse();
        MockFilterChain chain2 = new MockFilterChain();
        filter.doFilter(request, resp2, chain2);
        assertThat(resp2.getStatus()).isNotEqualTo(429);

        // 3rd request: blocked
        MockHttpServletResponse resp3 = new MockHttpServletResponse();
        MockFilterChain chain3 = new MockFilterChain();
        filter.doFilter(request, resp3, chain3);

        assertThat(resp3.getStatus()).isEqualTo(429);
        assertThat(resp3.getHeader("Retry-After")).isEqualTo("60");
        assertThat(resp3.getContentAsString()).contains("Too many requests");
        assertThat(resp3.getContentType()).startsWith("text/plain");
    }

    @Test
    void doesNotFilterOtherRequests() throws ServletException, IOException {
        SendMailRateLimitFilter filter = new SendMailRateLimitFilter(1, 1);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/");
        request.setRemoteAddr("203.0.113.10");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        // Filter should pass through untouched
        assertThat(response.getStatus()).isNotEqualTo(429);
        assertThat(response.getHeader("Retry-After")).isNull();
    }

    @Test
    void usesXForwardedForAsClientKey() throws ServletException, IOException {
        SendMailRateLimitFilter filter = new SendMailRateLimitFilter(1, 1);

        // Client A (via XFF) consumes its 1 token
        MockHttpServletRequest requestA1 = new MockHttpServletRequest("POST", "/sendMail");
        requestA1.addHeader("X-Forwarded-For", "198.51.100.1");
        requestA1.setRemoteAddr("203.0.113.10"); // should be ignored because XFF is present
        MockHttpServletResponse responseA1 = new MockHttpServletResponse();
        filter.doFilter(requestA1, responseA1, new MockFilterChain());
        assertThat(responseA1.getStatus()).isNotEqualTo(429);

        // Client A again: blocked (capacity = 1)
        MockHttpServletRequest requestA2 = new MockHttpServletRequest("POST", "/sendMail");
        requestA2.addHeader("X-Forwarded-For", "198.51.100.1");
        requestA2.setRemoteAddr("203.0.113.10");
        MockHttpServletResponse responseA2 = new MockHttpServletResponse();
        filter.doFilter(requestA2, responseA2, new MockFilterChain());
        assertThat(responseA2.getStatus()).isEqualTo(429);

        // Client B (different XFF): should still be allowed
        MockHttpServletRequest requestB = new MockHttpServletRequest("POST", "/sendMail");
        requestB.addHeader("X-Forwarded-For", "198.51.100.2");
        requestB.setRemoteAddr("203.0.113.10");
        MockHttpServletResponse responseB = new MockHttpServletResponse();
        filter.doFilter(requestB, responseB, new MockFilterChain());
        assertThat(responseB.getStatus()).isNotEqualTo(429);
    }
}
