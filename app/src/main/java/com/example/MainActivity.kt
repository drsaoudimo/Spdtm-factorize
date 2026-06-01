package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*

enum class ToolType(
    val title: String,
    val subtitle: String,
    val placeholder: String,
    val icon: String
) {
    FACTORIZATION("تحليل العوامل الأولية", "Matrix A₁", "أدخل الرقم المراد تحليله...", "⚗︎"),
    NTH_PRIME("العدد الأولي النوني", "Pₙ", "أدخل المرتبة N...", "Pₙ"),
    PRIMALITY("اختبار الأولية", "19×6 طوبولوجي", "أدخل الرقم لاختباره...", "A₁");

    fun getIconBg(): Color = when(this) {
        FACTORIZATION -> PrimaryDark
        NTH_PRIME -> OnPrimaryDark
        PRIMALITY -> Color(0xFF333527)
    }
    fun getIconColor(): Color = when(this) {
        FACTORIZATION -> OnPrimaryDark
        NTH_PRIME -> PrimaryDark
        PRIMALITY -> Color(0xFFE1E3D1)
    }
    fun getGridSubtitle(): String = when(this) {
        FACTORIZATION -> "تحليل العوامل"
        NTH_PRIME -> "إيجاد المرتبة P(x)"
        PRIMALITY -> "19×6 طوبولوجي"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = { TopBar() },
                    bottomBar = { BottomNavBar() }
                ) { innerPadding ->
                    MainContent(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .border(width = 1.dp, color = BorderDark, shape = RoundedCornerShape(0.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(PrimaryDark, OnPrimaryDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Ψ", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D1B20))
            }
            Column {
                Text(
                    text = "مختبر PMQT",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "طوبولوجيا الكم الأولي",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(modifier: Modifier = Modifier) {
    val viewModel: CalculatorViewModel = viewModel()
    val logs by viewModel.logs.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    
    var selectedTool by remember { mutableStateOf(ToolType.FACTORIZATION) }
    var inputValue by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Primary Computation Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceVariantDark)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedTool.icon} ${selectedTool.title}",
                        color = PrimaryDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(OnPrimaryDark)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = selectedTool.subtitle, fontSize = 10.sp, color = PrimaryDark)
                    }
                }

                OutlinedTextField(
                    value = inputValue,
                    onValueChange = { inputValue = it },
                    placeholder = { Text(selectedTool.placeholder, color = BorderLight) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        unfocusedBorderColor = OutlineDark,
                        focusedBorderColor = PrimaryDark,
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    singleLine = true,
                    enabled = !isProcessing,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Button(
                    onClick = { 
                        viewModel.processInput(inputValue, selectedTool.ordinal)
                        inputValue = "" 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isProcessing && inputValue.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryDark,
                        contentColor = OnPrimaryDark,
                        disabledContainerColor = PrimaryDark.copy(alpha = 0.5f)
                    )
                ) {
                    Text(if (isProcessing) "جاري المعالجة..." else "بدء المعالجة الفورية", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Secondary Tools Grid
        val unselectedTools = ToolType.values().filter { it != selectedTool }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            unselectedTools.forEach { tool ->
                ToolCard(
                    icon = tool.icon,
                    iconBg = tool.getIconBg(),
                    iconColor = tool.getIconColor(),
                    title = tool.title,
                    subtitle = tool.getGridSubtitle(),
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTool = tool; inputValue = "" }
                )
            }
        }

        // Real-time Status Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderDark, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SuccessGreen))
                Text(
                    text = "سجل العمليات الأخير",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(logs) { log ->
                    val color = when(log.colorType) {
                        0 -> SuccessGreen
                        1 -> PrimaryDark
                        else -> ErrorRed
                    }
                    StatusRow(status = log.status, color = color, detail = log.detail, secondaryDetail = log.secondaryDetail)
                }
                if (logs.isEmpty()) {
                    item {
                         StatusRow(status = "⌛ انتظار", color = MaterialTheme.colorScheme.onSurfaceVariant, detail = "---", secondaryDetail = "Queue", alpha = 0.5f)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("دقة المصفوفة A₁", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("99.999%", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BorderDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .fillMaxHeight()
                        .background(PrimaryDark)
                )
            }
        }
    }
}

@Composable
fun StatusRow(status: String, color: Color, detail: String, secondaryDetail: String, alpha: Float = 1f) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .height(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(status, color = color.copy(alpha = alpha), fontSize = 11.sp)
        Text(detail, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha), fontSize = 11.sp)
        Text(secondaryDetail, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha), fontSize = 11.sp)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BorderDark)
            .padding(bottom = 8.dp)
    )
}

@Composable
fun ToolCard(icon: String, iconBg: Color, iconColor: Color, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1D1B20))
            .border(1.dp, BorderDark, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = iconColor)
        }
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun BottomNavBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(SurfaceDark)
            .border(1.dp, BorderDark),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(icon = "⚗︎", label = "المختبر", selected = true)
        BottomNavItem(icon = "⌬", label = "الذرات", selected = false)
        BottomNavItem(icon = "≋", label = "الطيفي", selected = false)
        BottomNavItem(icon = "⊞", label = "الدوري", selected = false)
    }
}

@Composable
fun BottomNavItem(icon: String, label: String, selected: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable { }
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) Color(0xFFE8DEF8) else Color.Transparent)
                .padding(horizontal = 20.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                icon,
                fontSize = 20.sp,
                color = if (selected) Color(0xFF1D192B) else MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
