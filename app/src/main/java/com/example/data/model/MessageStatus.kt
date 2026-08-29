package com.example.data.model

enum class MessageStatus {
    SCHEDULED,       // Queued to be sent at a future scheduled timestamp
    PENDING_OFFLINE, // Immediate message waiting for internet connectivity
    SENT,            // Dispatched to server (Single tick)
    DELIVERED,       // Reached recipient device (Double grey ticks)
    READ,            // Recipient viewed the message (Double blue ticks)
    CANCELLED,       // Cancelled by user before scheduled time
    FAILED           // Delivery failed
}
