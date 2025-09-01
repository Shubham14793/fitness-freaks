package com.example.fitnessfreaks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfreaks.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    onNavigateToContentManagement: () -> Unit,
    onNavigateToExerciseManagement: () -> Unit,
    onNavigateToPackageManagement: () -> Unit,
    onLogout: () -> Unit
) {
    val currentAdmin by adminViewModel.currentAdmin.collectAsState()
    val exercises by adminViewModel.exercises.collectAsState()
    val packages by adminViewModel.packages.collectAsState()
    val coupons by adminViewModel.coupons.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Admin Dashboard",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Welcome, ${currentAdmin?.username}",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                }
            }
        }

        item {
            // Stats Cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(200.dp)
            ) {
                items(getAdminStats(exercises.size, packages.size, coupons.size, 0)) { stat ->
                    AdminStatCard(
                        title = stat.title,
                        value = stat.value,
                        icon = stat.icon,
                        color = stat.color
                    )
                }
            }
        }

        item {
            Text(
                text = "Management",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminMenuItem(
                    title = "Content Management",
                    subtitle = "Manage app content and copy",
                    icon = Icons.AutoMirrored.Filled.Article,
                    onClick = onNavigateToContentManagement
                )

                AdminMenuItem(
                    title = "Exercise Library",
                    subtitle = "Add and manage exercises",
                    icon = Icons.Default.FitnessCenter,
                    onClick = onNavigateToExerciseManagement
                )

                AdminMenuItem(
                    title = "Subscription Packages",
                    subtitle = "Manage packages and coupons",
                    icon = Icons.Default.CardMembership,
                    onClick = onNavigateToPackageManagement
                )

                AdminMenuItem(
                    title = "User Management",
                    subtitle = "View and manage users",
                    icon = Icons.Default.People,
                    onClick = { /* Navigate to user management */ }
                )

                AdminMenuItem(
                    title = "Analytics",
                    subtitle = "View app analytics",
                    icon = Icons.Default.BarChart,
                    onClick = { /* Navigate to analytics */ }
                )
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = color
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun AdminMenuItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null
            )
        }
    }
}

private data class AdminStat(
    val title: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Suppress("UNUSED_PARAMETER")
private fun getAdminStats(
    exerciseCount: Int,
    packageCount: Int,
    couponCount: Int,
    userCount: Int
): List<AdminStat> {
    return listOf(
        AdminStat(
            title = "Exercises",
            value = exerciseCount.toString(),
            icon = Icons.Default.FitnessCenter,
            color = Color(0xFF6750A4)
        ),
        AdminStat(
            title = "Users",
            value = userCount.toString(),
            icon = Icons.Default.People,
            color = Color(0xFF386641)
        ),
        AdminStat(
            title = "Packages",
            value = packageCount.toString(),
            icon = Icons.Default.CardMembership,
            color = Color(0xFF006A6A)
        ),
        AdminStat(
            title = "Coupons",
            value = couponCount.toString(),
            icon = Icons.Default.LocalOffer,
            color = Color(0xFFB3261E)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentManagementScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val appContent by adminViewModel.appContent.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }

                Text(
                    text = "Content Management",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Content")
                }
            }
        }

        items(appContent.size) { index ->
            val content = appContent[index]
            ContentItemCard(
                content = content,
                onEdit = { /* Handle edit */ }
            )
        }
    }

    if (showAddDialog) {
        AddContentDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { key, value, type ->
                adminViewModel.updateContent(key, value, type)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ContentItemCard(
    content: com.example.fitnessfreaks.data.model.AppContent,
    onEdit: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = content.key,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = content.value.take(100) + if (content.value.length > 100) "..." else "",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    text = "Type: ${content.type}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddContentDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("TEXT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Content") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("Key") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("TEXT", "HTML", "JSON").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    type = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(key, value, type) },
                enabled = key.isNotBlank() && value.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseManagementScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val exercises by adminViewModel.exercises.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }

                Text(
                    text = "Exercise Management",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Exercise")
                }
            }
        }

        items(exercises.size) { index ->
            val exercise = exercises[index]
            ExerciseManagementCard(exercise = exercise)
        }
    }

    if (showAddDialog) {
        AddExerciseDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, description, instructions, bodyPart, equipment, difficulty, calories, gifUrl ->
                adminViewModel.addExercise(name, description, instructions, bodyPart, equipment, difficulty, calories, gifUrl)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ExerciseManagementCard(exercise: com.example.fitnessfreaks.data.model.Exercise) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = exercise.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = exercise.difficulty,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${exercise.bodyPart} • ${exercise.equipment}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = "${exercise.caloriesBurned} cal/hour",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, Int, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var bodyPart by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Beginner") }
    var calories by remember { mutableStateOf("") }
    var gifUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exercise") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Exercise Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instructions") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bodyPart,
                            onValueChange = { bodyPart = it },
                            label = { Text("Body Part") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = equipment,
                            onValueChange = { equipment = it },
                            label = { Text("Equipment") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories/Hour") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = gifUrl,
                        onValueChange = { gifUrl = it },
                        label = { Text("GIF URL (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        name, description, instructions, bodyPart, equipment,
                        difficulty, calories.toIntOrNull() ?: 0, gifUrl.takeIf { it.isNotBlank() }
                    )
                },
                enabled = name.isNotBlank() && description.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageManagementScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val packages by adminViewModel.packages.collectAsState()
    val coupons by adminViewModel.coupons.collectAsState()
    var showAddPackageDialog by remember { mutableStateOf(false) }
    var showAddCouponDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }

                Text(
                    text = "Package Management",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddPackageDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Package")
                }

                OutlinedButton(
                    onClick = { showAddCouponDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Coupon")
                }
            }
        }

        item {
            Text(
                text = "Subscription Packages",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(packages.size) { index ->
            PackageCard(pkg = packages[index])
        }

        item {
            Text(
                text = "Coupons",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(coupons.size) { index ->
            CouponCard(coupon = coupons[index])
        }
    }

    if (showAddPackageDialog) {
        AddPackageDialog(
            onDismiss = { showAddPackageDialog = false },
            onAdd = { name, description, price, duration, features ->
                adminViewModel.addSubscriptionPackage(name, description, price, duration, features)
                showAddPackageDialog = false
            }
        )
    }

    if (showAddCouponDialog) {
        AddCouponDialog(
            onDismiss = { showAddCouponDialog = false },
            onAdd = { code, discount, maxDiscount, minAmount, validFrom, validTo, usageLimit ->
                adminViewModel.addCoupon(code, discount, maxDiscount, minAmount, validFrom, validTo, usageLimit)
                showAddCouponDialog = false
            }
        )
    }
}

@Composable
private fun PackageCard(pkg: com.example.fitnessfreaks.data.model.SubscriptionPackage) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = pkg.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = pkg.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${pkg.price}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "${pkg.durationDays} days",
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun CouponCard(coupon: com.example.fitnessfreaks.data.model.Coupon) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = coupon.code,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${coupon.discountPercentage}% off",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Used: ${coupon.usedCount}/${coupon.usageLimit}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            if (coupon.isActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "Active",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPackageDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Float, Int, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var features by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Package") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Package Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price ($)") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration (days)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = features,
                    onValueChange = { features = it },
                    label = { Text("Features (comma separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        name,
                        description,
                        price.toFloatOrNull() ?: 0f,
                        duration.toIntOrNull() ?: 30,
                        features.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    )
                },
                enabled = name.isNotBlank() && description.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCouponDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Float, Float, Float, String, String, Int) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var discountPercentage by remember { mutableStateOf("") }
    var maxDiscount by remember { mutableStateOf("") }
    var minAmount by remember { mutableStateOf("") }
    var validFrom by remember { mutableStateOf("") }
    var validTo by remember { mutableStateOf("") }
    var usageLimit by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Coupon") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Coupon Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = discountPercentage,
                            onValueChange = { discountPercentage = it },
                            label = { Text("Discount (%)") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = maxDiscount,
                            onValueChange = { maxDiscount = it },
                            label = { Text("Max Discount ($)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = minAmount,
                        onValueChange = { minAmount = it },
                        label = { Text("Min Amount ($)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = validFrom,
                            onValueChange = { validFrom = it },
                            label = { Text("Valid From (YYYY-MM-DD)") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = validTo,
                            onValueChange = { validTo = it },
                            label = { Text("Valid To (YYYY-MM-DD)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = usageLimit,
                        onValueChange = { usageLimit = it },
                        label = { Text("Usage Limit") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        code,
                        discountPercentage.toFloatOrNull() ?: 0f,
                        maxDiscount.toFloatOrNull() ?: 0f,
                        minAmount.toFloatOrNull() ?: 0f,
                        validFrom,
                        validTo,
                        usageLimit.toIntOrNull() ?: 1
                    )
                },
                enabled = code.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
