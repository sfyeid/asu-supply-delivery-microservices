package ru.asu.order.config;
import feign.RequestInterceptor;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.slf4j.MDC;
@Configuration public class FeignRequestIdConfig {@Bean RequestInterceptor requestIdInterceptor(){return template->{String id=MDC.get("requestId");if(id!=null)template.header("X-Request-ID",id);};}}
