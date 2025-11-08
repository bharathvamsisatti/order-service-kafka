package com.kafka.shipping;






import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ShipmentProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // existing shipment notification method (keep it)
    public void sendShipmentNotification(Shipping shipping) {
        try {
            String shippingJson = objectMapper.writeValueAsString(shipping);
            kafkaTemplate.send(AppConstants.SHIPPED_ORDER_TOPIC, shippingJson);
            System.out.println("📦 Produced shipment info to topic '" + AppConstants.SHIPPED_ORDER_TOPIC + "': " + shippingJson);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🆕 new cancel notification method
    public void sendCancelNotification(Shipping shipping) {
        try {
            String cancelJson = objectMapper.writeValueAsString(shipping);
            kafkaTemplate.send(AppConstants.CANCEL_NOTIFICATION_TOPIC, cancelJson);
            System.out.println("📤 Sent cancel info to topic '" + AppConstants.CANCEL_NOTIFICATION_TOPIC + "': " + cancelJson);
        } catch (Exception e) {
            System.err.println("❌ Failed to send cancel notification: " + e.getMessage());
        }
    }
}






