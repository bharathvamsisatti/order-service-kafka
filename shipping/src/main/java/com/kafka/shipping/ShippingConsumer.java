package com.kafka.shipping;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ShippingConsumer {

    private final ShippingController shippingController;
    private final ObjectMapper mapper = new ObjectMapper();

    public ShippingConsumer(ShippingController shippingController) {
        this.shippingController = shippingController;
    }

    @KafkaListener(topics = AppConstants.ORDER_TOPIC, groupId = "shipping-group")
    public void consumeOrder(String orderJson) {
        try {
            System.out.println("##########");
            System.out.println("Consumed Order -> " + orderJson);
            System.out.println("##########");

            // Convert JSON to Shipping object
            Shipping shippingOrder = mapper.readValue(orderJson, Shipping.class);

            // ✅ Automatically save and then produce shipped order
            shippingController.saveShipping(shippingOrder);

        } catch (Exception e) {
            System.err.println("❌ Error while consuming order: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


