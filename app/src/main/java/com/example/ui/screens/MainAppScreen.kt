package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.viewmodel.OceanViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class OceanTab(val title: String) {
    DASHBOARD("الرئيسية"),
    ORDERS("الطلبات وحركات البيع"),
    SHORTAGES("العجز والمطالبات"),
    PRODUCTION("الإنتاج والجودة"),
    CHATS("غرف المراسلات")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: OceanViewModel) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val orders by viewModel.allOrders.collectAsStateWithLifecycle()
    val shortages by viewModel.allShortages.collectAsStateWithLifecycle()
    val batches by viewModel.allBatches.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(OceanTab.DASHBOARD) }
    var showLoginDialog by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var selectedOrderForDetail by remember { mutableStateOf<OrderEntity?>(null) }
    
    // Form States
    var registerRole by remember { mutableStateOf("CUSTOMER_SELF") }
    var registerPhone by remember { mutableStateOf("") }
    var registerName by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerJob by remember { mutableStateOf("") }
    var registerDept by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Build,
                                contentDescription = "شعار المحيط",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "نظام المحيط اللوجستي",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                actions = {
                    if (currentUser != null) {
                        Surface(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { showLoginDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "الملف الشخصي",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        currentUser!!.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        when (currentUser!!.role) {
                                            "EXECUTIVE" -> "الإدارة العليا"
                                            "SALES_MANAGER" -> "مدير المبيعات"
                                            "PRODUCTION_MANAGER" -> "مدير الإنتاج"
                                            "ACCOUNTANT" -> "الحسابات المالية"
                                            "WAREHOUSE_KEEPER" -> "أمين المستودع"
                                            "CUSTOMER_SERVICE" -> "خدمة العملاء"
                                            "REPRESENTATIVE" -> "المندوب"
                                            else -> "عميل"
                                        },
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    Icons.Default.ExitToApp,
                                    contentDescription = "تسجيل الخروج",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            viewModel.logout()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("تم تسجيل الخروج بنجاح")
                                            }
                                        }
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { showLoginDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("تسجيل الدخول", fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding()
            ) {
                OceanTab.values().forEach { tab ->
                    val isSelected = activeTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { activeTab = tab },
                        label = { Text(tab.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    OceanTab.DASHBOARD -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
                                    OceanTab.ORDERS -> if (isSelected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
                                    OceanTab.SHORTAGES -> if (isSelected) Icons.Filled.Info else Icons.Outlined.Info
                                    OceanTab.PRODUCTION -> if (isSelected) Icons.Filled.Build else Icons.Outlined.Build
                                    OceanTab.CHATS -> if (isSelected) Icons.Filled.Email else Icons.Outlined.Email
                                },
                                contentDescription = tab.title
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                        )
                    )
                )
        ) {
            // Role Quick Swapper for Developer Demo ease
            DemoRoleSwapper(users = users, onUserSelect = { u ->
                viewModel.currentUser.value = u
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("تم التبديل إلى دور: ${u.name}")
                }
            })

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "MainTabAnimation"
            ) { tab ->
                when (tab) {
                    OceanTab.DASHBOARD -> DashboardTabScreen(
                        viewModel = viewModel,
                        orders = orders,
                        shortages = shortages,
                        batches = batches,
                        users = users,
                        onViewOrder = { selectedOrderForDetail = it },
                        onRegisterSelfClientClick = {
                            registerRole = "CUSTOMER_SELF"
                            showRegisterDialog = true
                        },
                        onRegisterEmployeeClick = {
                            registerRole = "REPRESENTATIVE"
                            showRegisterDialog = true
                        }
                    )
                    OceanTab.ORDERS -> OrdersTabScreen(
                        viewModel = viewModel,
                        orders = orders,
                        users = users,
                        currentUser = currentUser,
                        onViewOrder = { selectedOrderForDetail = it }
                    )
                    OceanTab.SHORTAGES -> ShortagesTabScreen(
                        viewModel = viewModel,
                        shortages = shortages,
                        currentUser = currentUser
                    )
                    OceanTab.PRODUCTION -> ProductionTabScreen(
                        viewModel = viewModel,
                        batches = batches,
                        currentUser = currentUser
                    )
                    OceanTab.CHATS -> ChatRoomsTabScreen(
                        viewModel = viewModel,
                        currentUser = currentUser
                    )
                }
            }
        }
    }

    // Login Dialog
    if (showLoginDialog) {
        var loginPhone by remember { mutableStateOf("") }
        var isError by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = { Text("تسجيل الدخول للنظام الموحد", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("أدخل رقم الهاتف المسجل لتسجيل الدخول الفوري:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = loginPhone,
                        onValueChange = { loginPhone = it; isError = false },
                        label = { Text("رقم الهاتف (الترميز الموحد للمصنع)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = isError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isError) {
                        Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("الحسابات التجريبية المتوفرة للتبديل السريع:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyColumn(modifier = Modifier.height(120.dp)) {
                        items(users) { u ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { loginPhone = u.id },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${u.jobTitle} - ${u.id}", fontSize = 10.sp)
                                    }
                                    Badge { Text(u.role, fontSize = 8.sp) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (loginPhone.isEmpty()) {
                            isError = true
                            errorMessage = "يرجى إدخال رقم الهاتف"
                            return@Button
                        }
                        viewModel.login(loginPhone) { success, msg ->
                            if (success) {
                                showLoginDialog = false
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("مرحباً بك مجدداً")
                                }
                            } else {
                                isError = true
                                errorMessage = msg
                            }
                        }
                    }
                ) {
                    Text("تسجيل الدخول")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Register Dialog
    if (showRegisterDialog) {
        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            title = { Text("تسجيل مستخدم جديد في النظام", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("املأ البيانات لطلب التسجيل مباشرة:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = registerName,
                        onValueChange = { registerName = it },
                        label = { Text("الاسم الكامل بالكامل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = registerPhone,
                        onValueChange = { registerPhone = it },
                        label = { Text("رقم الهاتف / كود التعريف") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = registerEmail,
                        onValueChange = { registerEmail = it },
                        label = { Text("البريد الإلكتروني") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = registerJob,
                        onValueChange = { registerJob = it },
                        label = { Text("المسمى الوظيفي / الشغل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = registerDept,
                        onValueChange = { registerDept = it },
                        label = { Text("القسم الإداري") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("الدور في نظام النقل والإمداد:", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val rolesList = listOf("EXECUTIVE", "SALES_MANAGER", "PRODUCTION_MANAGER", "ACCOUNTANT", "WAREHOUSE_KEEPER", "CUSTOMER_SERVICE", "REPRESENTATIVE", "CUSTOMER_SELF")
                    LazyRow {
                        items(rolesList) { role ->
                            FilterChip(
                                selected = registerRole == role,
                                onClick = { registerRole = role },
                                label = { Text(role, fontSize = 10.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (registerName.isEmpty() || registerPhone.isEmpty()) return@Button
                        viewModel.registerUser(
                            id = registerPhone,
                            name = registerName,
                            phone = registerPhone,
                            email = registerEmail,
                            department = registerDept,
                            jobTitle = registerJob,
                            role = registerRole
                        ) { success ->
                            if (success) {
                                showRegisterDialog = false
                                registerName = ""
                                registerPhone = ""
                                registerEmail = ""
                                registerJob = ""
                                registerDept = ""
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("تم تقديم الطلب بنجاح في سجلات المصنع")
                                }
                            }
                        }
                    }
                ) {
                    Text("تقديم الطلب")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegisterDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Order Detail Dialog
    if (selectedOrderForDetail != null) {
        val order = selectedOrderForDetail!!
        val parsedItems = remember(order.itemsJson) {
            try {
                Json.decodeFromString<List<OrderItem>>(order.itemsJson)
            } catch (e: Exception) {
                emptyList()
            }
        }
        AlertDialog(
            onDismissRequest = { selectedOrderForDetail = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تفاصيل طلب المبيعات", fontWeight = FontWeight.Bold)
                    Badge { Text(order.status) }
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("رقم المعاملة: ${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("العميل: ${order.customerName}", fontSize = 13.sp)
                    Text("المندوب المسجل: ${order.representativeName}", fontSize = 13.sp)
                    Text("التاريخ: ${order.dateCreated}", fontSize = 11.sp, color = Color.Gray)
                    if (!order.remarks.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("ملاحظات المندوب: ${order.remarks}", fontSize = 12.sp, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("عناصر منتجات الدهان والمعاجين المطلوبة:", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    parsedItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("مطلوب: ${item.quantityRequested}", fontSize = 11.sp)
                                    Text("مفوتر: ${item.quantityInvoiced}", fontSize = 11.sp)
                                    Text("محمّل: ${item.quantityLoaded}", fontSize = 11.sp)
                                    Text("السعر: ${item.priceUnit} ر.س", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    if (order.isSigned) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, "التوقيع المعتمد", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("التوقيع الرقمي معتمد قانونياً", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(order.digitalSignature ?: "", fontSize = 11.sp)
                                Text("تاريخ الاعتماد المالي: ${order.signatureDate ?: ""}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedOrderForDetail = null }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
fun DemoRoleSwapper(
    users: List<UserEntity>,
    onUserSelect: (UserEntity) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                "تبديل الأدوار السريع للأقسام الاستشارية (محاكاة متكاملة):",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(users) { u ->
                    val jobTitleShort = when (u.role) {
                        "EXECUTIVE" -> "المدير 👑"
                        "SALES_MANAGER" -> "مبيعات 💼"
                        "PRODUCTION_MANAGER" -> "إنتاج ⚙️"
                        "ACCOUNTANT" -> "محاسب 🏦"
                        "WAREHOUSE_KEEPER" -> "مخازن 📦"
                        "CUSTOMER_SERVICE" -> "شكاوى 📞"
                        "REPRESENTATIVE" -> "مندوب 🚚"
                        else -> "عميل 🛒"
                    }
                    SuggestionChip(
                        onClick = { onUserSelect(u) },
                        label = { Text(jobTitleShort, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardTabScreen(
    viewModel: OceanViewModel,
    orders: List<OrderEntity>,
    shortages: List<ShortageEntity>,
    batches: List<ProductionBatchEntity>,
    users: List<UserEntity>,
    onViewOrder: (OrderEntity) -> Unit,
    onRegisterSelfClientClick: () -> Unit,
    onRegisterEmployeeClick: () -> Unit
) {
    // KPI Calculations
    val totalSalesValue = remember(orders) {
        orders.filter { it.status == "COMPLETE" || it.status == "LOADED" }.sumOf { o ->
            try {
                Json.decodeFromString<List<OrderItem>>(o.itemsJson).sumOf { it.totalLoadedValue }
            } catch (e: Exception) {
                0.0
            }
        }
    }

    val pendingApprovalsCount = remember(orders) {
        orders.count { it.status == "PENDING_APPROVAL" }
    }

    val totalShortageValue = remember(shortages) {
        shortages.filter { it.status == "PENDING" }.sumOf { it.shortageValue }
    }

    val activeBatchesCount = remember(batches) {
        batches.count { it.status == "ACTIVE" }
    }

    val pendingUsersApproval = remember(users) {
        users.filter { !it.isApproved }
    }

    var showOcrMatcherDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "مؤشرات الأداء اللوجستي والمعالجة الذكية لحسابات مصنع المحيط 📊",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("إجمالي قيمة المبيعات المستلمة", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("${String.format("%.2f", totalSalesValue)} ر.س", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("المصنع متصل بمحرك Gemini AI", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        item {
            Column {
                Text("لوحة مراقبة الأقسام الرئيسية 🎛️", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "تأكيدات مبيعات معلقة",
                        value = "$pendingApprovalsCount",
                        subText = "بانتظار موافقة الإدارة",
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "قيمة عجز التحميل",
                        value = "${String.format("%.1f", totalShortageValue)} ر.س",
                        subText = "نواقص مستهدفة للتعويض",
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "دفعات الإنتاج النشطة",
                        value = "$activeBatchesCount",
                        subText = "خط تعبئة وتجهيز شغال",
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "طلب تسجيل عملاء",
                        value = "${pendingUsersApproval.size}",
                        subText = "بانتظار التفويض والتحقق",
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("عمليات التسجيل الفوري للمؤسسات 🔗", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRegisterSelfClientClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_self_registration_btn")
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "سجل كعميل")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تسجيل عميل جديد (سلف سرفيس)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRegisterEmployeeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_employee_btn")
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "إضافة موظف")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إضافة موظف جديد بالقسم")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showOcrMatcherDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_invoice_ocr_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "رفع")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("رفع فواتير Onyx ERP وتقييم OCR")
                    }
                }
            }
        }

        // Section for Unapproved self-registered clients
        if (pendingUsersApproval.isNotEmpty()) {
            item {
                Text("طلبات تسجيل بانتظار موافقة الإدارة العليا:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            items(pendingUsersApproval) { client ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(client.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("المسمى: ${client.jobTitle}", fontSize = 11.sp)
                            Text("الهاتف لربطه بالتطبيق الأساسي: ${client.phone}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Button(
                            onClick = { viewModel.approveCustomer(client.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("تفعيل واعتماد", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Section for orders needing signing and approvals (Executive / Sales Manager Perspective)
        val ordersNeedingApproval = orders.filter { it.status == "PENDING_APPROVAL" }
        if (ordersNeedingApproval.isNotEmpty()) {
            item {
                Text("طلبات تنتظر التوقيع والاعتماد المالي 🖋️", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            items(ordersNeedingApproval) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewOrder(order) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("معاملة طلب: ${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Badge { Text(order.status) }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("العميل: ${order.customerName}", fontSize = 12.sp)
                        Text("تاريخ المعاملة الميدانية: ${order.dateCreated}", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = { viewModel.approveOrder(order.id, "أحمد الشريف") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "توقيع", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("توقيع رقمي للموافقة", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showOcrMatcherDialog) {
        var simulateOcrText by remember { mutableStateOf(
            """
            ONYX ERP INVOICE - OCEAN PAINTS
            Invoice No: INVC-9092
            Client Name: مؤسسة الرياض للدهانات والديكور
            Date: 2026-05-29
            ---
            C-011: معجون الجدران الفاخر وايت شيلد | Qty: 275 BAG | Price: 20 SAR
            C-012: دهان المحيط بلاستيك داخلي مطفي | Qty: 150 CAN | Price: 45 SAR
            C-013: دهان أساس مقاوم للرطوبة وسريع الجفاف | Qty: 0 CAN | Price: 35 SAR
            ---
            Total Value: 12250 SAR
            Loaded By: صالح السالم
            """.trimIndent()
        ) }

        val ocrResultState by viewModel.ocrResult.collectAsStateWithLifecycle()
        val ocrLoadingState by viewModel.isOcrLoading.collectAsStateWithLifecycle()

        Dialog(
            onDismissRequest = { showOcrMatcherDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .statusBarsPadding(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("التحليل الذكي ومطابقة OCR للفاتورة", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { showOcrMatcherDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("يقوم Gemini AI بقراءة صور فواتير Onyx ERP الممسوحة ضوئياً بالـ OCR واستخراج البيانات لمطابقتها مع ما تم تحميله وصرفه تفادياً للتسريب المالي:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = simulateOcrText,
                        onValueChange = { simulateOcrText = it },
                        label = { Text("نص الفاتورة ERP المستخرج بالـ OCR") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.scanOcrAndMatch(simulateOcrText) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !ocrLoadingState
                    ) {
                        if (ocrLoadingState) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Text("بدء التحليل والمطابقة الذكية عبر الهامش")
                        }
                    }

                    if (ocrResultState != null) {
                        val res = ocrResultState!!
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(res.extractedTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Badge(containerColor = if (res.matchRate > 85) Color(0xFF26A69A) else Color(0xFFFF7043)) {
                                        Text("تطابق: ${res.matchRate}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("عدد العناصر المفسرة: ${res.itemsDetectedCount}", fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("الفروقات المكتشفة بالتدقيق الجنائي المالي والمخازن:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                res.mismatches.forEach { d ->
                                    Text("• $d", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("استجابة Gemini AI الكاملة:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(res.rawResponse, fontSize = 10.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subText: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subText, fontSize = 9.sp, color = Color.Gray)
        }
    }
}

@Composable
fun OrdersTabScreen(
    viewModel: OceanViewModel,
    orders: List<OrderEntity>,
    users: List<UserEntity>,
    currentUser: UserEntity?,
    onViewOrder: (OrderEntity) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("حركات وطلبات مبيعات المحيط", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            
            // Only representatives can raise new orders
            if (currentUser != null && (currentUser.role == "REPRESENTATIVE" || currentUser.role == "EXECUTIVE" || currentUser.role == "CUSTOMER_SELF")) {
                Button(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("رفع طلب جديد", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (orders.isEmpty()) {
            EmptyState(text = "لا توجد معاملات مبيعات مسجلة حالياً")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders) { order ->
                    val totalSum = remember(order.itemsJson) {
                        try {
                            Json.decodeFromString<List<OrderItem>>(order.itemsJson).sumOf { it.totalRequestedValue }
                        } catch (e: Exception) {
                            0.0
                        }
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onViewOrder(order) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("طلب: ${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Badge { Text(order.status) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("العميل المعتمد: ${order.customerName}", fontSize = 12.sp)
                            Text("المندوب الميداني: ${order.representativeName}", fontSize = 11.sp, color = Color.Gray)
                            Text("قيمة الفاتورة الميدانية: $totalSum ر.س", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Let dynamic roles handle the steps
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (currentUser != null) {
                                    when (order.status) {
                                        "PENDING_APPROVAL" -> {
                                            if (currentUser.role == "EXECUTIVE") {
                                                Button(
                                                    onClick = { viewModel.approveOrder(order.id, currentUser.name) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Text("اعتماد وتوقيع", fontSize = 9.sp)
                                                }
                                            }
                                        }
                                        "APPROVED" -> {
                                            if (currentUser.role == "ACCOUNTANT" || currentUser.role == "EXECUTIVE") {
                                                Button(
                                                    onClick = { viewModel.invoiceOrder(order.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                                ) {
                                                    Text("إصدار الفاتورة للحسابات 🏦", fontSize = 9.sp)
                                                }
                                            }
                                        }
                                        "INVOICED" -> {
                                            if (currentUser.role == "WAREHOUSE_KEEPER" || currentUser.role == "EXECUTIVE") {
                                                var showLoadDialog by remember { mutableStateOf(false) }
                                                Button(
                                                    onClick = { showLoadDialog = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                                ) {
                                                    Text("تحميل وشحن البضاعة 📦", fontSize = 9.sp)
                                                }

                                                if (showLoadDialog) {
                                                    var loaded1 by remember { mutableStateOf(150) }
                                                    var loaded2 by remember { mutableStateOf(80) }
                                                    var loaded3 by remember { mutableStateOf(275) } // deficient loading count

                                                    AlertDialog(
                                                        onDismissRequest = { showLoadDialog = false },
                                                        title = { Text("تحميل كميات البضاعة للشاحنة") },
                                                        text = {
                                                            Column {
                                                                Text("سجل ما تم تحميله وشحنه بالكامل من المستودع لتسليمها لشركة النقل:", fontSize = 12.sp)
                                                                Spacer(modifier = Modifier.height(8.dp))
                                                                
                                                                Text("دهان المحيط بلاستيك داخلي (مطلوب: 150)", fontSize = 11.sp)
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    IconButton(onClick = { if (loaded1 > 0) loaded1-- }) { Icon(Icons.Default.Delete, "ناقص") }
                                                                    Text("$loaded1")
                                                                    IconButton(onClick = { loaded1++ }) { Icon(Icons.Default.Add, "زائد") }
                                                                }

                                                                Text("معجون الجدران الفاخر وايت شيلد (مطلوب: 300)", fontSize = 11.sp)
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    IconButton(onClick = { if (loaded3 > 0) loaded3-- }) { Icon(Icons.Default.Delete, "ناقص") }
                                                                    Text("$loaded3")
                                                                    IconButton(onClick = { loaded3++ }) { Icon(Icons.Default.Add, "زائد") }
                                                                }
                                                            }
                                                        },
                                                        confirmButton = {
                                                            Button(onClick = {
                                                                val originalItems = try {
                                                                    Json.decodeFromString<List<OrderItem>>(order.itemsJson)
                                                                } catch (e: Exception) {
                                                                    emptyList()
                                                                }
                                                                val updatedItems = originalItems.map { item ->
                                                                    when {
                                                                        item.productName.contains("بلاستيك") -> item.copy(quantityLoaded = loaded1)
                                                                        item.productName.contains("معجون") -> item.copy(quantityLoaded = loaded3)
                                                                        else -> item.copy(quantityLoaded = item.quantityRequested)
                                                                    }
                                                                }
                                                                viewModel.loadAndDeliverOrder(order.id, updatedItems)
                                                                showLoadDialog = false
                                                            }) { Text("تأكيد الشحن والمغادرة") }
                                                        },
                                                        dismissButton = {
                                                            TextButton(onClick = { showLoadDialog = false }) { Text("إلغاء") }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        "LOADED" -> {
                                            if (currentUser.role == "CUSTOMER_SERVICE" || currentUser.role == "REPRESENTATIVE" || currentUser.role == "EXECUTIVE") {
                                                Button(
                                                    onClick = { viewModel.completeOrder(order.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26A69A))
                                                ) {
                                                    Text("تأكيد الاستلام والرضاء ✅", fontSize = 9.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var selectedCustomer by remember { mutableStateOf("مؤسسة الرياض للدهانات والديكور") }
        var remarksStr by remember { mutableStateOf("") }
        var inputPaint1Qty by remember { mutableStateOf("150") }
        var inputPutty3Qty by remember { mutableStateOf("300") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("رفع مطالبة مبيعات جديدة للمورد 🚚") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("العميل المستفيد:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = selectedCustomer,
                        onValueChange = { selectedCustomer = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("منتج: دهان المحيط بلاستيك مطفي (وحدة: ر.س 45.0)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = inputPaint1Qty,
                        onValueChange = { inputPaint1Qty = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("منتج: معجون الجدران وايت شيلد (وحدة: ر.س 20.0)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = inputPutty3Qty,
                        onValueChange = { inputPutty3Qty = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = remarksStr,
                        onValueChange = { remarksStr = it },
                        label = { Text("ملاحظات المندوب أو الوكيل") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qtyPaint = inputPaint1Qty.toIntOrNull() ?: 0
                        val qtyPutty = inputPutty3Qty.toIntOrNull() ?: 0
                        val itemsList = mutableListOf<OrderItem>()
                        if (qtyPaint > 0) {
                            itemsList.add(OrderItem("دهان المحيط بلاستيك داخلي مطفي", "دهانات داخلية", qtyPaint, qtyPaint, 0, 45.0))
                        }
                        if (qtyPutty > 0) {
                            itemsList.add(OrderItem("معجون الجدران الفاخر وايت شيلد", "معاجين جدران", qtyPutty, qtyPutty, 0, 20.0))
                        }
                        if (itemsList.isNotEmpty()) {
                            viewModel.createOrder(
                                customerId = "0500000008",
                                customerName = selectedCustomer,
                                items = itemsList,
                                remarks = if (remarksStr.isEmpty()) null else remarksStr
                            )
                        }
                        showCreateDialog = false
                    }
                ) {
                    Text("تقديم المعاملة للمراجعة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun ShortagesTabScreen(
    viewModel: OceanViewModel,
    shortages: List<ShortageEntity>,
    currentUser: UserEntity?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("عجز التحميل ونشاط معالجة النواقص 🚨", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text("تقارير مستودعات المحيط حول بضائع تم شحنها للمقاولين بكميات ناقصة لتوجيه قسم الإنتاج بتصنيعها كأولوية قصوى:", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (shortages.isEmpty()) {
            EmptyState(text = "لا توجد تقارير عجز مستودعات حالية")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shortages) { shortage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(shortage.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Badge(containerColor = if (shortage.status == "PENDING") MaterialTheme.colorScheme.errorContainer else Color(0xFF26A69A)) {
                                    Text(shortage.status, fontSize = 8.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("العميل: ${shortage.customerName} | معاملة الطلب: ${shortage.orderId}", fontSize = 11.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("مطلوب: ${shortage.quantityRequested} | مسلّم: ${shortage.quantityDelivered} | عجز: ${shortage.quantityRemaining}", fontSize = 11.sp)
                                Text("القيمة المالية للعجز: ${shortage.shortageValue} ر.س", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("السبب والتعليمات: ${shortage.shortageReason}", fontSize = 11.sp, color = Color.Gray)

                            if (shortage.status == "PENDING" && currentUser != null && (currentUser.role == "PRODUCTION_MANAGER" || currentUser.role == "EXECUTIVE" || currentUser.role == "WAREHOUSE_KEEPER")) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { viewModel.updateShortageStatus(shortage.id, "RESOLVED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26A69A))
                                    ) {
                                        Text("معالجة العجز وإعادة الصرف 📦", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductionTabScreen(
    viewModel: OceanViewModel,
    batches: List<ProductionBatchEntity>,
    currentUser: UserEntity?
) {
    var showCreateBatchDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("تسجيل دفعات الإنتاج وضبط الجودة ⚙️", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("تعبئة المعاجين والدهانات بالوزن القياسي بموجب المطالبات", fontSize = 10.sp, color = Color.Gray)
            }
            if (currentUser != null && (currentUser.role == "PRODUCTION_MANAGER" || currentUser.role == "EXECUTIVE")) {
                Button(onClick = { showCreateBatchDialog = true }) {
                    Text("إطلاق دفعة جديدة", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (batches.isEmpty()) {
            EmptyState(text = "لا توجد دفعات إنتاج معلنة")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(batches) { batch ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(batch.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Badge { Text(batch.status) }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("رقم الدفعة المعتمد: ${batch.batchNumber}", fontSize = 11.sp)
                            Text("تاريخ الانطلاق: ${batch.productionDate} | الكمية المنتجة: ${batch.quantity} كيس/جالون", fontSize = 11.sp)

                            if (batch.status == "ACTIVE" && currentUser != null && (currentUser.role == "PRODUCTION_MANAGER" || currentUser.role == "EXECUTIVE")) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.updateBatchStatus(batch.batchNumber, "COMPLETED") }
                                    ) {
                                        Text("اكتمال التعبئة وضبط الجودة ✅", fontSize = 9.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.updateBatchStatus(batch.batchNumber, "RELEASED") }
                                    ) {
                                        Text("الإفراج والترحيل للمستودعات 🚚", fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateBatchDialog) {
        var prodName by remember { mutableStateOf("معجون الجدران الفاخر وايت شيلد") }
        var prodQty by remember { mutableStateOf("1000") }

        AlertDialog(
            onDismissRequest = { showCreateBatchDialog = false },
            title = { Text("إطلاق خط تكرير وتعبئة إنتاجي") },
            text = {
                Column {
                    Text("حدد صنف منتج دهانات أو معاجين مصنع المحيط:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text("اسم المنتج للصرف") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = prodQty,
                        onValueChange = { prodQty = it },
                        label = { Text("الكمية المستهدفة لخط الإنتاج") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = prodQty.toIntOrNull() ?: 500
                        viewModel.createProductionBatch(prodName, qty)
                        showCreateBatchDialog = false
                    }
                ) {
                    Text("ترحيل للآلات والتشغيل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateBatchDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun ChatRoomsTabScreen(
    viewModel: OceanViewModel,
    currentUser: UserEntity?
) {
    var selectedRoom by remember { mutableStateOf("general") }
    var inputMsgText by remember { mutableStateOf("") }
    val messages by viewModel.getMessagesForRoom(selectedRoom).collectAsStateWithLifecycle(emptyList())

    val roomsList = remember {
        listOf(
            "general" to "تنسيق عام",
            "production" to "خطوط التوريد",
            "accounts" to "صندوق الحسابات",
            "shortages" to "مكتب العجز"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("مركز المراسلات المعني بالكامل 📨", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text("تنسيق داخلي سريع بين المناديب والحسابات والمستودعات والإنتاج لتحديث حركة البضاعة الميدانية:", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(roomsList) { room ->
                FilterChip(
                    selected = selectedRoom == room.first,
                    onClick = { selectedRoom = room.first },
                    label = { Text(room.second, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
                .padding(10.dp)
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("اكتب أول رسالة لبدء التنسيق بقسم ${roomsList.find { it.first == selectedRoom }?.second}", fontSize = 12.sp, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        val isMe = currentUser != null && msg.senderId == currentUser.id
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            msg.senderName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                        )
                                        Badge { Text(msg.senderRole, fontSize = 8.sp) }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(msg.messageText, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputMsgText,
                onValueChange = { inputMsgText = it },
                placeholder = { Text("أكتب رسالة التنسيق العاجلة...", fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputMsgText.isNotEmpty()) {
                        viewModel.sendMessage(selectedRoom, inputMsgText)
                        inputMsgText = ""
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .size(48.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "إرسال", tint = Color.White)
            }
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Face,
            contentDescription = "مكتمل",
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center
        )
    }
}
