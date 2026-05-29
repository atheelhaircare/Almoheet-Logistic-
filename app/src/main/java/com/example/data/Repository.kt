package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Repository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val orderDao = database.orderDao()
    private val shortageDao = database.shortageDao()
    private val productionBatchDao = database.productionBatchDao()
    private val messageDao = database.messageDao()

    // Flows
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val allShortages: Flow<List<ShortageEntity>> = shortageDao.getAllShortages()
    val allBatches: Flow<List<ProductionBatchEntity>> = productionBatchDao.getAllBatches()

    fun getMessagesForRoom(roomId: String): Flow<List<MessageEntity>> =
        messageDao.getMessagesForRoom(roomId)

    // User Operations
    suspend fun getUserById(id: String): UserEntity? = userDao.getUserById(id)
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun setUserApproval(id: String, approved: Boolean) = userDao.setUserApproval(id, approved)
    suspend fun deleteUser(user: UserEntity) = userDao.deleteUser(user)

    // Order Operations
    suspend fun getOrderById(id: String): OrderEntity? = orderDao.getOrderById(id)
    suspend fun insertOrder(order: OrderEntity) = orderDao.insertOrder(order)
    suspend fun updateOrder(order: OrderEntity) = orderDao.updateOrder(order)
    suspend fun updateOrderStatus(id: String, status: String) = orderDao.updateOrderStatus(id, status)
    suspend fun deleteOrderById(id: String) = orderDao.deleteOrderById(id)

    // Shortages Operations
    suspend fun insertShortage(shortage: ShortageEntity) = shortageDao.insertShortage(shortage)
    suspend fun updateShortage(shortage: ShortageEntity) = shortageDao.updateShortage(shortage)
    suspend fun updateShortageStatus(id: Int, status: String) = shortageDao.updateShortageStatus(id, status)

    // Production Operations
    suspend fun insertBatch(batch: ProductionBatchEntity) = productionBatchDao.insertBatch(batch)
    suspend fun updateBatch(batch: ProductionBatchEntity) = productionBatchDao.updateBatch(batch)

    // Messages Operations
    suspend fun insertMessage(message: MessageEntity) = messageDao.insertMessage(message)

    // Prepopulate Database with beautiful initial demo data
    suspend fun prepopulateIfEmpty() {
        // We will run this inside a coroutine when app starts
        val testUser = userDao.getUserById("0500000001")
        if (testUser == null) {
            val demoUsers = listOf(
                UserEntity("0500000001", "أحمد الشريف", "0500000001", "shereef@ocean.com", "الإدارة العليا", "المدير التنفيذي", "EXECUTIVE"),
                UserEntity("0500000002", "خالد الحربي", "0500000002", "khalid@ocean.com", "المبيعات", "مدير قسم المبيعات", "SALES_MANAGER"),
                UserEntity("0500000003", "محمد سليم", "0500000003", "saleem@ocean.com", "الإنتاج والتصنيع", "مدير هندسة الإنتاج", "PRODUCTION_MANAGER"),
                UserEntity("0500000004", "عمر الفاروق", "0500000004", "farooq@ocean.com", "الحسابات المالية", "رئيس الدائرة المالية", "ACCOUNTANT"),
                UserEntity("0500000005", "صالح السالم", "0500000005", "saleh@ocean.com", "المستودعات والخدمات اللوجستية", "أمين مستودع المنتجات الجاهزة", "WAREHOUSE_KEEPER"),
                UserEntity("0500000006", "هدى يوسف", "0500000006", "hoda@ocean.com", "خدمة العملاء والشكاوى", "أخصائي علاقات الموردين والعملاء", "CUSTOMER_SERVICE"),
                UserEntity("0500000007", "سامي نجيب", "0500000007", "sami@ocean.com", "مندوب مبيعات ميداني", "مندوب مبيعات المنطقة الغربية", "REPRESENTATIVE"),
                UserEntity("0500000008", "مؤسسة الرياض للدهانات والديكور", "0500000008", "customer_riyadh@gmail.com", "العملاء", "الوكيل المعتمد بالرياض", "CUSTOMER_SELF")
            )
            for (user in demoUsers) {
                userDao.insertUser(user)
            }

            // Products
            val p1Name = "دهان المحيط بلاستيك داخلي مطفي"
            val p2Name = "دهان المحيط زيتي لامع خارجي"
            val p3Name = "معجون الجدران الفاخر وايت شيلد"
            val p4Name = "برايمر أساس مقاوم للرطوبة وسريع الجفاف"

            val item1 = OrderItem(p1Name, "دهانات داخلية", 150, 150, 150, 45.0)
            val item2 = OrderItem(p2Name, "دهانات خارجية", 80, 80, 80, 65.0)
            val item3 = OrderItem(p3Name, "معاجين جدران", 300, 300, 275, 20.0) // Has loading shortage
            val item4 = OrderItem(p4Name, "أساسات ومعالجة", 50, 0, 0, 35.0) // Fails accounting/invoice shortage

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val currentDate = dateFormat.format(Date())

            val itemsOrder1 = listOf(item1, item2, item3)
            val itemsOrder2 = listOf(item1, item4)

            val order1 = OrderEntity(
                id = "ORD-2026-101",
                customerId = "0500000008",
                customerName = "مؤسسة الرياض للدهانات والديكور",
                representativeId = "0500000007",
                representativeName = "سامي نجيب",
                dateCreated = currentDate,
                itemsJson = Json.encodeToString(itemsOrder1),
                status = "LOADED",
                digitalSignature = "أحمد الشريف - معتمد رقمياً بالتفويض المالي",
                signatureDate = currentDate,
                isSigned = true,
                remarks = "أهمية التسليم قبل نهاية الأسبوع تلبية لالتزامات المقاول"
            )

            val order2 = OrderEntity(
                id = "ORD-2026-102",
                customerId = "0500000008",
                customerName = "مؤسسة الرياض للدهانات والديكور",
                representativeId = "0500000007",
                representativeName = "سامي نجيب",
                dateCreated = currentDate,
                itemsJson = Json.encodeToString(itemsOrder2),
                status = "PENDING_APPROVAL",
                remarks = "طلب عاجل من قسم المبيعات"
            )

            orderDao.insertOrder(order1)
            orderDao.insertOrder(order2)

            // Shortages (المسترجعات أو العجز الحاصل)
            val shortage1 = ShortageEntity(
                orderId = "ORD-2026-101",
                customerId = "0500000008",
                customerName = "مؤسسة الرياض للدهانات والديكور",
                productName = p3Name,
                category = "معاجين جدران",
                quantityRequested = 300,
                quantityDelivered = 275,
                quantityRemaining = 25,
                pricePerUnit = 20.0,
                shortageValue = 500.0,
                shortageReason = "نفاد مخزون المعجون الفاخر أثناء تحميل الشاحنة بالمستودع رقم 4",
                status = "PENDING"
            )
            shortageDao.insertShortage(shortage1)

            // Production Batches (دفعات الإنتاج)
            val batch1 = ProductionBatchEntity("PB-2026-001", p1Name, "2026-05-20", 500, "COMPLETED")
            val batch2 = ProductionBatchEntity("PB-2026-002", p3Name, "2026-05-25", 1000, "ACTIVE")
            val batch3 = ProductionBatchEntity("PB-2026-003", p4Name, "2026-05-28", 300, "ACTIVE")
            
            productionBatchDao.insertBatch(batch1)
            productionBatchDao.insertBatch(batch2)
            productionBatchDao.insertBatch(batch3)

            // Chat Prepopulation to make the tabs feel alive
            val chatMessages = listOf(
                MessageEntity(roomId = "general", senderId = "0500000001", senderName = "أحمد الشريف", senderRole = "EXECUTIVE", messageText = "السلام عليكم ورحمة الله وبركاته، نرحب بجميع الزملاء في منصة المحيط اللوجستية الموحدة لتسريع حركات الإمداد والتوريد."),
                MessageEntity(roomId = "general", senderId = "0500000002", senderName = "خالد الحربي", senderRole = "SALES_MANAGER", messageText = "أهلاً وسهلاً بك سعادة المدير العام. قمنا بتسجيل طلب جديد لوكيل الرياض، يرجى الموافقة في لوحتك الاستشارية."),
                MessageEntity(roomId = "general", senderId = "0500000003", senderName = "محمد سليم", senderRole = "PRODUCTION_MANAGER", messageText = "تنبيه للجميع: جاري العمل على تصنيع دفعة 1000 كيس معجون جدران فاخر لتعويض نواقص السوق وسيكون متوفراً غداً للمستودعات."),
                
                MessageEntity(roomId = "production", senderId = "0500000003", senderName = "محمد سليم", senderRole = "PRODUCTION_MANAGER", messageText = "تم بدء خط التعبئة للمخازن اليوم لدفعة PB-2026-002."),
                MessageEntity(roomId = "production", senderId = "0500000005", senderName = "صالح السالم", senderRole = "WAREHOUSE_KEEPER", messageText = "ممتاز جداً يا باش مهندسين، شاحنات التحميل جاهزة للاستلام من رصيف قسم التعبئة مباشرة فور إطلاق الدفعة."),

                MessageEntity(roomId = "accounts", senderId = "0500000004", senderName = "عمر الفاروق", senderRole = "ACCOUNTANT", messageText = "يرجى من جميع المناديب عدم تسليم أي بضاعة للعملاء ذوي السقوف الائتمانية المنخفضة دون توقيع سند قبض أو الحصول على موافقة مالية مسبقة.")
            )

            for (msg in chatMessages) {
                messageDao.insertMessage(msg)
            }
        }
    }
}
