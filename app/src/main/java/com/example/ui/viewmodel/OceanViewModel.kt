package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OceanViewModel(application: Application) : AndroidViewModel(application) {

    val repository: Repository
    val geminiService = GeminiService()

    // State Variables
    val allUsers: StateFlow<List<UserEntity>>
    val allOrders: StateFlow<List<OrderEntity>>
    val allShortages: StateFlow<List<ShortageEntity>>
    val allBatches: StateFlow<List<ProductionBatchEntity>>

    val currentUser = MutableStateFlow<UserEntity?>(null)
    
    // OCR Screen State
    val ocrResult = MutableStateFlow<OcrMatchResult?>(null)
    val isOcrLoading = MutableStateFlow(false)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = Repository(database)

        // Flows
        allUsers = repository.allUsers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allOrders = repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allShortages = repository.allShortages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allBatches = repository.allBatches.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed data
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            // Auto-login executive to make visual experience ready
            val exec = repository.getUserById("0500000001")
            currentUser.value = exec
        }
    }

    fun getMessagesForRoom(roomId: String): Flow<List<MessageEntity>> =
        repository.getMessagesForRoom(roomId)

    // User Operations
    fun login(phone: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserById(phone)
            if (user != null) {
                if (user.isApproved) {
                    currentUser.value = user
                    onResult(true, "تم تسجيل الدخول بنجاح")
                } else {
                    onResult(false, "بانتظار موافقة الإدارة على الحساب")
                }
            } else {
                onResult(false, "المستخدم غير موجود. الرجاء التسجيل أولاً")
            }
        }
    }

    fun logout() {
        currentUser.value = null
    }

    fun registerUser(
        id: String,
        name: String,
        phone: String,
        email: String,
        department: String,
        jobTitle: String,
        role: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val isApproved = (role != "CUSTOMER_SELF") // self registered customer needs approval, others approved for demo ease
            val user = UserEntity(
                id = id,
                name = name,
                phone = phone,
                email = email,
                department = department,
                jobTitle = jobTitle,
                role = role,
                isApproved = isApproved
            )
            repository.insertUser(user)
            onResult(true)
        }
    }

    fun approveCustomer(userId: String) {
        viewModelScope.launch {
            repository.setUserApproval(userId, true)
        }
    }

    // Order Operations
    fun createOrder(
        customerId: String,
        customerName: String,
        items: List<OrderItem>,
        remarks: String?
    ) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            val orderId = "ORD-${System.currentTimeMillis() % 1000000}"
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val currentDate = dateFormat.format(Date())

            val order = OrderEntity(
                id = orderId,
                customerId = customerId,
                customerName = customerName,
                representativeId = user.id,
                representativeName = user.name,
                dateCreated = currentDate,
                itemsJson = Json.encodeToString(items),
                status = "PENDING_APPROVAL",
                remarks = remarks
            )
            repository.insertOrder(order)
            
            // Add system log chat
            sendMessage("general", "طلب مبيعات جديد $orderId تم رفعه بواسطة المندوب ${user.name} للعميل $customerName")
        }
    }

    fun approveOrder(orderId: String, signatureName: String) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val currentDate = dateFormat.format(Date())

            val updated = order.copy(
                status = "APPROVED",
                digitalSignature = "$signatureName - معتمد رقمياً بالتفويض المالي لشركة المحيط",
                signatureDate = currentDate,
                isSigned = true
            )
            repository.insertOrder(updated)
            
            sendMessage("general", "تم اعتماد طلب المبيعات $orderId رقمياً بواسطة الإدارة العليا بنجاح.")
        }
    }

    fun invoiceOrder(orderId: String) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            val updated = order.copy(status = "INVOICED")
            repository.insertOrder(updated)
            sendMessage("accounts", "تمت فوترة الطلب $orderId بنجاح وجاهز للتحميل من المخستودعات.")
        }
    }

    fun loadAndDeliverOrder(orderId: String, loadedItems: List<OrderItem>) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            val updated = order.copy(
                status = "LOADED",
                itemsJson = Json.encodeToString(loadedItems)
            )
            repository.insertOrder(updated)

            // Detect and record shortages
            loadedItems.forEach { item ->
                if (item.diffQuantity > 0) {
                    val shortage = ShortageEntity(
                        orderId = orderId,
                        customerId = order.customerId,
                        customerName = order.customerName,
                        productName = item.productName,
                        category = item.category,
                        quantityRequested = item.quantityRequested,
                        quantityDelivered = item.quantityLoaded,
                        quantityRemaining = item.diffQuantity,
                        pricePerUnit = item.priceUnit,
                        shortageValue = item.diffValue,
                        shortageReason = "عجز تعبئة أثناء التحميل من المخازن"
                    )
                    repository.insertShortage(shortage)
                    
                    sendMessage("shortages", "تنبيه عجز: تم تسجيل عجز تحميل لـ ${item.productName} بمقدار ${item.diffQuantity} كيس/جالون للطلب $orderId")
                }
            }

            sendMessage("general", "الطلب $orderId غادر المستودعات ومتوجه للعميل ${order.customerName}.")
        }
    }

    fun completeOrder(orderId: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, "COMPLETE")
            sendMessage("general", "تم اكتمال تسليم الطلب $orderId وتأكيد رضاء العميل.")
        }
    }

    fun updateShortageStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateShortageStatus(id, status)
            sendMessage("shortages", "تم معالجة وتوفير مستحقات العجز رقم #$id ومطابقتها.")
        }
    }

    // Production Operations
    fun createProductionBatch(productName: String, quantity: Int) {
        viewModelScope.launch {
            val batchNo = "PB-${System.currentTimeMillis() % 100000}"
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val currentDate = dateFormat.format(Date())

            val batch = ProductionBatchEntity(
                batchNumber = batchNo,
                productName = productName,
                productionDate = currentDate,
                quantity = quantity,
                status = "ACTIVE"
            )
            repository.insertBatch(batch)
            sendMessage("production", "تم إطلاق خط إنتاج جديد لتعبئة $quantity وحدة من $productName برقم دفعة $batchNo")
        }
    }

    fun updateBatchStatus(batchNumber: String, status: String) {
        viewModelScope.launch {
            val batches = allBatches.value
            val match = batches.find { it.batchNumber == batchNumber }
            if (match != null) {
                val updated = match.copy(status = status)
                repository.insertBatch(updated)
                sendMessage("production", "تم تحديث حالة دفعة الإنتاج $batchNumber لتصبح: $status")
            }
        }
    }

    // Message Operations
    fun sendMessage(roomId: String, text: String) {
        val user = currentUser.value ?: UserEntity("GUEST", "زائر مجهول", "", "", "عام", "زائر", "GUEST")
        viewModelScope.launch {
            val msg = MessageEntity(
                roomId = roomId,
                senderId = user.id,
                senderName = user.name,
                senderRole = user.role,
                messageText = text
            )
            repository.insertMessage(msg)
        }
    }

    // OCR Matcher Trigger
    fun scanOcrAndMatch(invoiceText: String) {
        viewModelScope.launch {
            isOcrLoading.value = true
            val response = geminiService.analyzeInvoiceOcr(invoiceText)
            ocrResult.value = response
            isOcrLoading.value = false
        }
    }

    // Factory Provider
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OceanViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return OceanViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
