package com.kafka.shipping;



import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ShippingCancelConsumer {

    @Autowired
    private ShippingRepository shippingRepository;

    @Autowired
    private ShipmentProducer shipmentProducer;

    private final ObjectMapper mapper = new ObjectMapper();

    @KafkaListener(topics = AppConstants.CANCEL_ORDER_TOPIC, groupId = "shipping-cancel-group")
    public void consumeCancelOrder(String message) {
        try {
            System.out.println("🛑 Shipping Service received cancel event: " + message);

            // ✅ Deserialize full order JSON into Shipping object
            Shipping cancelledShipping = mapper.readValue(message, Shipping.class);

            // ✅ Update shipping record (or insert if new)
            cancelledShipping.setShipped(false);
            cancelledShipping.setStatus("CANCELLED");

            shippingRepository.save(cancelledShipping);
            System.out.println("🚫 Shipping DB updated: shipped=false, status=CANCELLED for Order ID " + cancelledShipping.getId());

            // ✅ Produce message to Notification Service
            shipmentProducer.sendCancelNotification(cancelledShipping);

        } catch (Exception e) {
            System.err.println("❌ Error processing cancel event in Shipping: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

