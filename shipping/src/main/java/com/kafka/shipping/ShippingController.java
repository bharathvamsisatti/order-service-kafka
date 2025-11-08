package com.kafka.shipping;




import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/shipping")
public class ShippingController {

    @Autowired
    private ShipmentProducer shipmentProducer;

    @Autowired
    private ShippingRepository shippingRepository;

    // ✅ Called automatically by ShippingConsumer after consuming from order-topic
    public void saveShipping(Shipping shippingOrder) {

        // ✅ Mark as shipped before saving
        shippingOrder.setShipped(true);

        // ✅ Save updated order in DB
        shippingRepository.save(shippingOrder);
        System.out.println("✅ Saved in Shipping DB with shipped=true");

        // ✅ Produce message to Delivery Service (shipped_order_topic)
        shipmentProducer.sendShipmentNotification(shippingOrder);
    }

    // ✅ REST API: Manually trigger shipping and Kafka message
    @DeleteMapping(path = "/shipped/{orderId}")
    public String shipAndNotify(@PathVariable Long orderId) {
        Shipping order = shippingRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("❌ Order not found with ID: " + orderId));

        // ✅ Mark as shipped
        order.setShipped(true);

        // ✅ Send full order details to Kafka topic for Delivery Service
        shipmentProducer.sendShipmentNotification(order);

        // ✅ Delete shipped order from DB (optional)
        shippingRepository.deleteById(orderId);

        return "✅ Order shipped (shipped=true) and sent to Kafka topic 'shipped_order_topic'. Deleted from Shipping DB.";
    }

    // ✅ View all shipping orders still pending
    @GetMapping
    public List<Shipping> getOrdersToShip() {
        return shippingRepository.findAll();
    }
}


