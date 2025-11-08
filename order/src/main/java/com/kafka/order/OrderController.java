package com.kafka.order;






import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/orders")
public class OrderController {

    private final OrderProducer orderProducer;
    private final OrderRepository orderRepository;

    @Autowired
    public OrderController(OrderProducer orderProducer, OrderRepository orderRepository) {
        this.orderProducer = orderProducer;
        this.orderRepository = orderRepository;
    }

    // 🟢 Create Order
    @PostMapping(path = "/produce")
    public ResponseEntity<OrderResponse> saveAndProduceOrder(@RequestBody Order order) {
        order.setStatus("PLACED");
        Order savedOrder = orderRepository.save(order);
        orderProducer.produceOrder(savedOrder);

        OrderResponse response = new OrderResponse(
                "✅ Order saved successfully and sent to Kafka",
                savedOrder.getId(),
                savedOrder.getCustomerName(),
                savedOrder.getTotalCost(),
                savedOrder.getAddress(),
                savedOrder.isShipped(),
                savedOrder.getStatus()
        );
        return ResponseEntity.ok(response);
    }

    // ❌ Cancel Order and send data to Shipping
    @PostMapping("/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@RequestParam Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("❌ Order not found with ID: " + orderId));

        // ✅ Update order and prepare message
        order.setStatus("CANCELLED");
        order.setShipped(false);
        orderRepository.save(order);

        // ✅ Produce cancel event to Kafka (goes to Shipping)
        orderProducer.sendCancelEvent(order);
        System.out.println("🛑 Sent cancel event to Kafka: " + order);

        // ✅ Return order data as confirmation
        OrderResponse response = new OrderResponse(
                "❌ Order cancelled successfully and cancel event sent to Shipping Service.",
                order.getId(),
                order.getCustomerName(),
                order.getTotalCost(),
                order.getAddress(),
                order.isShipped(),
                order.getStatus()
        );

        return ResponseEntity.ok(response);
    }
}
