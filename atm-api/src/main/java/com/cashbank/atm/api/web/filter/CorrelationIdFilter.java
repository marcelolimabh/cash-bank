package com.cashbank.atm.api.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

  public static final String HEADER_NAME = "X-Correlation-Id";
  public static final String ATTRIBUTE_NAME = "correlationId";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {
    UUID correlationId;
    try {
      correlationId = correlationIdOrNew(request.getHeader(HEADER_NAME));
    } catch (IllegalArgumentException e) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Correlation-Id header");
      return;
    }

    request.setAttribute(ATTRIBUTE_NAME, correlationId);
    response.setHeader(HEADER_NAME, correlationId.toString());

    MDC.put(ATTRIBUTE_NAME, correlationId.toString());
    try {
      filterChain.doFilter(request, response);
    } finally {
      MDC.remove(ATTRIBUTE_NAME);
    }
  }

  private static UUID correlationIdOrNew(String correlationIdHeader) {
    if (correlationIdHeader == null || correlationIdHeader.isBlank()) {
      return UUID.randomUUID();
    }
    return UUID.fromString(correlationIdHeader);
  }
}
