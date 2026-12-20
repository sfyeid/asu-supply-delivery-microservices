package ru.asu.order;
import org.springframework.boot.ApplicationRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.kafka.core.KafkaAdmin;import org.apache.kafka.clients.admin.NewTopic;import org.springframework.context.annotation.Profile;
@Configuration public class OrderServiceApplicationRunner {@Bean NewTopic orderCreatedTopic(){return new NewTopic("order-created",3,(short)1);}}
