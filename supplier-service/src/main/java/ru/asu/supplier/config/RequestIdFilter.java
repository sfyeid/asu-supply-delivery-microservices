package ru.asu.supplier.config;
import jakarta.servlet.FilterChain;import jakarta.servlet.ServletException;import jakarta.servlet.http.*;
import org.slf4j.*;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;import java.util.UUID;
@Component
public class RequestIdFilter extends OncePerRequestFilter {
 private static final Logger log=LoggerFactory.getLogger(RequestIdFilter.class);
 protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  String id=request.getHeader("X-Request-ID");if(id==null||id.isBlank())id=UUID.randomUUID().toString();
  MDC.put("requestId",id);response.setHeader("X-Request-ID",id);log.info("Supplier request {} {}",request.getMethod(),request.getRequestURI());
  try{chain.doFilter(request,response);}finally{MDC.remove("requestId");}
 }
}
