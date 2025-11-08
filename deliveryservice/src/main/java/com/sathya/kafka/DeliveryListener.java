package com.sathya.kafka;






import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class DeliveryListener {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    /**
     * 🎯 Consumes shipped orders from Shipping Service,
     * assigns a delivery boy, and produces to Notification Service.
     */
    @KafkaListener(topics = AppConstants.SHIPPED_ORDER_TOPIC, groupId = AppConstants.DELIVERY_GROUP)
    public void consumeShippedOrder(String message) {
        try {
            System.out.println("📦 Received shipped order from Kafka: " + message);

            // Convert JSON to a map
            Map<String, Object> orderData = objectMapper.readValue(message, Map.class);

            // Assign a random delivery boy
            String[] deliveryBoys = {"Ravi", "Manoj", "Kiran", "Suresh", "Prasad"};
            String assignedBoy = deliveryBoys[random.nextInt(deliveryBoys.length)];

            // Update delivery info
            orderData.put("deliveryBoy", assignedBoy);
            orderData.put("status", "Delivery Assigned");

            // Convert back to JSON
            String updatedOrder = objectMapper.writeValueAsString(orderData);

            // Produce the updated delivery info to Notification Service
            kafkaTemplate.send(AppConstants.DELIVERY_TOPIC, updatedOrder);

            System.out.println("🚚 Assigned delivery boy: " + assignedBoy);
            System.out.println("📤 Sent to topic '" + AppConstants.DELIVERY_TOPIC + "': " + updatedOrder);

        } catch (Exception e) {
            System.err.println("❌ Error processing shipped order: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 🆕 (Optional) Future enhancement:
     * If you later add cancel flow → listen to cancel orders too.
     */
    @KafkaListener(topics = AppConstants.CANCEL_NOTIFICATION_TOPIC, groupId = AppConstants.DELIVERY_GROUP)
    public void consumeCancelledOrder(String message) {
        try {
            System.out.println("🛑 Received cancelled order from Kafka: " + message);

            Map<String, Object> cancelData = objectMapper.readValue(message, Map.class);
            cancelData.put("status", "Delivery Cancelled");

            // Optionally, re-send notification
            String cancelJson = objectMapper.writeValueAsString(cancelData);
            kafkaTemplate.send(AppConstants.DELIVERY_TOPIC, cancelJson);

            System.out.println("📤 Cancel info sent to topic '" + AppConstants.DELIVERY_TOPIC + "': " + cancelJson);

        } catch (Exception e) {
            System.err.println("❌ Error handling cancelled order: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

