package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class OrderItem(
    val productName: String,
    val category: String,
    val quantityRequested: Int,
    val quantityInvoiced: Int = 0,
    val quantityLoaded: Int = 0,
    val priceUnit: Double
) {
    val totalRequestedValue: Double get() = quantityRequested * priceUnit
    val totalInvoicedValue: Double get() = quantityInvoiced * priceUnit
    val totalLoadedValue: Double get() = quantityLoaded * priceUnit
    val diffQuantity: Int get() = quantityRequested - quantityLoaded
    val diffValue: Double get() = diffQuantity * priceUnit
}

@Entity(tableName = "users")
@Serializable
data class UserEntity(
    @PrimaryKey val id: String, // e.g. Phone or Code
    val name: String,
    val phone: String,
    val email: String,
    val department: String,
    val jobTitle: String,
    val role: String, // EXECUTIVE, SALES_MANAGER, PRODUCTION_MANAGER, ACCOUNTANT, WAREHOUSE_KEEPER, CUSTOMER_SERVICE, REPRESENTATIVE, CUSTOMER_SELF
    val isApproved: Boolean = true
)

@Entity(tableName = "orders")
@Serializable
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val representativeId: String,
    val representativeName: String,
    val dateCreated: String,
    val itemsJson: String, // JSON serialization of List<OrderItem>
    val status: String, // PENDING_APPROVAL, APPROVED, INVOICED, LOADED, COMPLETE, CANCELLED
    val digitalSignature: String? = null,
    val signatureDate: String? = null,
    val isSigned: Boolean = false,
    val remarks: String? = null
)

@Entity(tableName = "shortages")
@Serializable
data class ShortageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: String,
    val customerId: String,
    val customerName: String,
    val productName: String,
    val category: String,
    val quantityRequested: Int,
    val quantityDelivered: Int,
    val quantityRemaining: Int,
    val pricePerUnit: Double,
    val shortageValue: Double,
    val shortageReason: String,
    val status: String = "PENDING" // PENDING, RESOLVED, DELIVERED
)

@Entity(tableName = "production_batches")
@Serializable
data class ProductionBatchEntity(
    @PrimaryKey val batchNumber: String,
    val productName: String,
    val productionDate: String,
    val quantity: Int,
    val status: String = "ACTIVE" // ACTIVE, COMPLETED, RELEASED
)

@Entity(tableName = "messages")
@Serializable
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String, // e.g. "general", "orders", "production", "accounts", "shortages"
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)
