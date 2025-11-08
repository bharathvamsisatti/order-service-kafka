package com.kafka.shipping;



public class AppConstants {
    // consume topic
    public static final String ORDER_TOPIC = "order_topic";

    // produce topic (for Delivery)
    public static final String SHIPPED_ORDER_TOPIC = "shipped_order_topic";

    // consume cancel events from Order Service
    public static final String CANCEL_ORDER_TOPIC = "cancel_order_topic";

    // produce cancel notifications for Notification Service
    public static final String CANCEL_NOTIFICATION_TOPIC = "cancel_notification_topic";
}



