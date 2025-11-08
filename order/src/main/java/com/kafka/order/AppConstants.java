package com.kafka.order;




public class AppConstants {

    // 🔹 Topic for producing new orders
    public static final String ORDER_TOPIC = "order_topic";

    // 🔹 Topic for consuming shipped order updates
    public static final String SHIPPED_ORDER_TOPIC = "shipped_order_topic";

    // 🆕 Topic for producing order cancellation events
    public static final String CANCEL_ORDER_TOPIC = "cancel_order_topic";
}

