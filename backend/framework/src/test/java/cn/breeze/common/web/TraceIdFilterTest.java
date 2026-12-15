package cn.breeze.common.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.FilterChain;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void usesIncomingTraceIdAndClearsMdcAfterRequest() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(TraceIdFilter.HEADER, "client.trace-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> duringRequest = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> duringRequest.set(MDC.get(TraceIdFilter.MDC_KEY)));

        assertEquals("client.trace-123", duringRequest.get());
        assertEquals("client.trace-123", response.getHeader(TraceIdFilter.HEADER));
        assertNull(MDC.get(TraceIdFilter.MDC_KEY));
    }

    @Test
    void generatesTraceIdWhenHeaderMissingOrUnsafe() throws Exception {
        MockHttpServletRequest missing = new MockHttpServletRequest();
        MockHttpServletResponse missingResponse = new MockHttpServletResponse();
        filter.doFilter(missing, missingResponse, (req, res) -> {});
        assertNotNull(missingResponse.getHeader(TraceIdFilter.HEADER));
        assertEquals(32, missingResponse.getHeader(TraceIdFilter.HEADER).length());

        MockHttpServletRequest unsafe = new MockHttpServletRequest();
        unsafe.addHeader(TraceIdFilter.HEADER, "bad value!");
        MockHttpServletResponse unsafeResponse = new MockHttpServletResponse();
        filter.doFilter(unsafe, unsafeResponse, (req, res) -> {});
        assertEquals(32, unsafeResponse.getHeader(TraceIdFilter.HEADER).length());
        assertNull(MDC.get(TraceIdFilter.MDC_KEY));
    }

    @Test
    void clearsMdcWhenDownstreamFails() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain failingChain = (req, res) -> {
            throw new IllegalStateException("boom");
        };
        assertThrows(IllegalStateException.class, () -> filter.doFilter(request, response, failingChain));
        assertNull(MDC.get(TraceIdFilter.MDC_KEY));
    }
}
