package com.sathya.kafka;



public class AppConstants {

    // 🔹 Consumed from Shipping Service (when order is shipped)
    public static final String SHIPPED_ORDER_TOPIC = "shipped_order_topic";

    // 🔹 Produced for Notification Service (after assigning delivery boy)
    public static final String DELIVERY_TOPIC = "delivery_topic";

    // 🆕 (Optional: for cancel flow, future use)
    // If Delivery Service also needs to handle cancelled deliveries
    public static final String CANCEL_NOTIFICATION_TOPIC = "cancel_notification_topic";

    // Group IDs (for better organization, optional)
    public static final String DELIVERY_GROUP = "delivery-group";
    public static final String SHIPPED_GROUP = "shipping-group";
}


