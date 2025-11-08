package com.kafka.order;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ShippedOrderIdConsumer {

    @Autowired
    private KafkaTemplate<String, Long> kafkaTemplate;

    public void produceOrderId(Long orderId) {
        System.out.println("##########\nProduced shipped order ID -> " + orderId + "\n##########");
        kafkaTemplate.send(AppConstants.SHIPPED_ORDER_TOPIC, orderId);
    }
}
