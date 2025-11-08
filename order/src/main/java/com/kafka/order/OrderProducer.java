package com.kafka.order;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // For new orders
    public void produceOrder(Order order) {
        try {
            String json = objectMapper.writeValueAsString(order);
            kafkaTemplate.send(AppConstants.ORDER_TOPIC, json);
            System.out.println("📦 Sent new order to Kafka: " + json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // For cancelled orders
    public void sendCancelEvent(Order order) {
        try {
            String json = objectMapper.writeValueAsString(order);
            kafkaTemplate.send(AppConstants.CANCEL_ORDER_TOPIC, json);
            System.out.println("🛑 Sent cancel event to Kafka: " + json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
