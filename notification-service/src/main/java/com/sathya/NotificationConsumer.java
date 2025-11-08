package com.sathya;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    @Autowired
    private JavaMailSender mailSender;

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Kafka listener that consumes messages from shipped_order_topic.
     * It supports both full Order JSON or just an orderId.
     */
    @KafkaListener(topics = "shipped_order_topic", groupId = "notification-group")
    public void consumeOrder(String message) {
        System.out.println("📦 Received shipping notification message: " + message);

        try {
            // Try parsing full order JSON (if available)
            Order order = mapper.readValue(message, Order.class);

            String subject = "Order Shipped Successfully!";
            String body = String.format(
                    "Dear %s,\n\nYour order with ID %d has been shipped successfully.\n\n" +
                    "📍 Delivery Address: %s\n💰 Total Cost: ₹%.2f\n\n" +
                    "Thank you for shopping with us!\n\n- Kafka Notification Service",
                    order.getCustomerName(), order.getId(), order.getAddress(), order.getTotalCost()
            );

            // Send to actual customer email
            sendEmail(order.getEmail(), subject, body);

        } catch (Exception e) {
            // If not a full JSON, assume it’s just the orderId
            System.out.println("⚠️ Message not full order JSON. Using fallback method.");
            String subject = "Order Shipped Successfully!";
            String body = "Dear Customer,\n\nYour order with ID " + message
                    + " has been shipped successfully.\n\nThank you for shopping with us!\n\n- Kafka Notification Service";

            // Fallback email (for testing)
            sendEmail("customeremail@gmail.com", subject, body);
        }
    }

    /**
     * Helper method to send an email
     */
    private void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(text);
            mailSender.send(mail);
            System.out.println("✅ Email sent successfully to: " + to);
        } catch (Exception e) {
            System.out.println("❌ Error sending email: " + e.getMessage());
        }
    }
}
