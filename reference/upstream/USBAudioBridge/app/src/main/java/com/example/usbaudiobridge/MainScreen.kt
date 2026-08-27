package com.example.usbaudiobridge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.usbaudiobridge.service.ServiceState
import com.example.usbaudiobridge.ui.theme.*
import com.example.usbaudiobridge.usb.USBDeviceState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val activity = context as? MainActivity
    val audioService = activity?.getAudioService()
    
    var selectedTab by remember { mutableStateOf(0) }
    var autoStartEnabled by remember { mutableStateOf(false) }
    var monitorOutputEnabled by remember { mutableStateOf(false) }
    var inputGain by remember { mutableStateOf(50f) }
    var sampleRate by remember { mutableStateOf("44.1 kHz") }
    var bitDepth by remember { mutableStateOf("16-bit") }
    
    // Observe service state
    val serviceState by audioService?.serviceState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(ServiceState.Stopped) }
    
    // Observe USB device state
    val usbDeviceState by audioService?.getUSBDeviceManager()?.deviceState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(USBDeviceState.Disconnected) }
    
    // Observe audio levels
    val audioLevels by audioService?.getAudioRouter()?.audioLevels?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(com.example.usbaudiobridge.audio.AudioLevels(0f, 0f)) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBlue)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        HeaderSection(serviceState = serviceState)

        // USB Device Section
        USBDeviceSection(
            usbDeviceState = usbDeviceState,
            onSearchDevices = {
                audioService?.scanForUSBDevices()
            }
        )

        // Audio Stream Section
        AudioStreamSection(
            serviceState = serviceState,
            audioLevels = audioLevels
        )

        // Tabs
        TabsSection(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

        // Capture Control Section
        CaptureControlSection(
            serviceState = serviceState,
            autoStartEnabled = autoStartEnabled,
            onAutoStartChanged = { 
                autoStartEnabled = it
                audioService?.setAutoStartEnabled(it)
            },
            monitorOutputEnabled = monitorOutputEnabled,
            onMonitorOutputChanged = { monitorOutputEnabled = it },
            onStartCapture = {
                audioService?.startAudioRouting()
            },
            onStopCapture = {
                audioService?.stopAudioRouting()
            }
        )

        // Audio Settings Section
        AudioSettingsSection(
            sampleRate = sampleRate,
            onSampleRateChanged = { sampleRate = it },
            bitDepth = bitDepth,
            onBitDepthChanged = { bitDepth = it },
            inputGain = inputGain,
            onInputGainChanged = { 
                inputGain = it
                audioService?.getAudioRouter()?.setInputGain(it)
            }
        )
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🔧",
                fontSize = 20.sp
            )
            Column {
                Text(
                    text = "USB Audio Bridge",
                    color = AccentBlue,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Professional Audio Routing for Android",
                    color = TextTertiary,
                    fontSize = 12.sp
                )
            }
        }

        Card(
            modifier = Modifier.width(220.dp),
            colors = CardDefaults.cardColors(containerColor = CardBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(RedAccent)
                )
                Column {
                    Text(
                        text = "Background Service",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Stopped",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun USBDeviceSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🔧", fontSize = 16.sp)
                    Text(
                        text = "USB Device",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Connect your VD-F9 audio interface",
                    color = TextTertiary,
                    fontSize = 12.sp
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MediumGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🔧", fontSize = 20.sp, color = TextTertiary)
                }
                Text(
                    text = "No USB audio device detected",
                    color = TextTertiary,
                    fontSize = 10.sp
                )
            }

            Button(
                onClick = { /* TODO: Implementar busca de dispositivos */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "🔍 Search for Devices",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}


@Composable
fun AudioStreamSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "📊", fontSize = 16.sp)
                        Text(
                            text = "Audio Stream",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Real-time audio visualization and level monitoring",
                        color = TextTertiary,
                        fontSize = 12.sp
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TextPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Idle",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = CardBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MediumGray),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "44.1kHz/16bit",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGray),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "🔇", fontSize = 20.sp, color = TextTertiary)
                    Text(
                        text = "No audio signal",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                }
            }

            // Left Channel Level
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "L",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "0%",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MediumGray)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(0.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(TextTertiary)
                    )
                }
            }

            // Right Channel Level
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "R",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "0%",
                        color = TextTertiary,
                        fontSize = 10.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MediumGray)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(0.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(TextTertiary)
                    )
                }
            }
        }
    }
}

@Composable
fun TabsSection(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            TabButton(
                text = "⚙️ Controls",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) },
                modifier = Modifier.weight(1f),
                isFirst = true
            )
            TabButton(
                text = "📡 Routing",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) },
                modifier = Modifier.weight(1f),
                enabled = false
            )
            TabButton(
                text = "⚡ Advanced",
                isSelected = selectedTab == 2,
                onClick = { onTabSelected(2) },
                modifier = Modifier.weight(1f),
                isLast = true,
                enabled = false
            )
        }
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    enabled: Boolean = true
) {
    val shape = when {
        isFirst -> RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
        isLast -> RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
        else -> RoundedCornerShape(0.dp)
    }

    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) PrimaryBlue else Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        shape = shape,
        enabled = enabled
    ) {
        Text(
            text = text,
            color = if (isSelected) TextPrimary else if (enabled) TextTertiary else TextTertiary.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


@Composable
fun CaptureControlSection(
    autoStartEnabled: Boolean,
    onAutoStartChanged: (Boolean) -> Unit,
    monitorOutputEnabled: Boolean,
    onMonitorOutputChanged: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🎤", fontSize = 16.sp)
                    Text(
                        text = "Capture Control",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Start and stop audio capture from USB device",
                    color = TextTertiary,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = { /* TODO: Implementar start capture */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "▶️ Start Capture",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwitchRow(
                    label = "Auto-start on Connect",
                    checked = autoStartEnabled,
                    onCheckedChange = onAutoStartChanged
                )
                SwitchRow(
                    label = "Monitor Output",
                    checked = monitorOutputEnabled,
                    onCheckedChange = onMonitorOutputChanged
                )
            }
        }
    }
}

@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = PrimaryBlue,
                uncheckedThumbColor = TextPrimary,
                uncheckedTrackColor = MediumGray
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioSettingsSection(
    sampleRate: String,
    onSampleRateChanged: (String) -> Unit,
    bitDepth: String,
    onBitDepthChanged: (String) -> Unit,
    inputGain: Float,
    onInputGainChanged: (Float) -> Unit
) {
    var sampleRateExpanded by remember { mutableStateOf(false) }
    var bitDepthExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBlue),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "⚙️", fontSize = 16.sp)
                    Text(
                        text = "Audio Settings",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Configure audio quality and processing",
                    color = TextTertiary,
                    fontSize = 12.sp
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sample Rate Dropdown
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Sample Rate",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    ExposedDropdownMenuBox(
                        expanded = sampleRateExpanded,
                        onExpandedChange = { sampleRateExpanded = !sampleRateExpanded }
                    ) {
                        OutlinedTextField(
                            value = sampleRate,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sampleRateExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkGray,
                                unfocusedContainerColor = DarkGray,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = sampleRateExpanded,
                            onDismissRequest = { sampleRateExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("44.1 kHz") },
                                onClick = {
                                    onSampleRateChanged("44.1 kHz")
                                    sampleRateExpanded = false
                                }
                            )
                        }
                    }
                }

                // Bit Depth Dropdown
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Bit Depth",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    ExposedDropdownMenuBox(
                        expanded = bitDepthExpanded,
                        onExpandedChange = { bitDepthExpanded = !bitDepthExpanded }
                    ) {
                        OutlinedTextField(
                            value = bitDepth,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bitDepthExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkGray,
                                unfocusedContainerColor = DarkGray,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = bitDepthExpanded,
                            onDismissRequest = { bitDepthExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("16-bit") },
                                onClick = {
                                    onBitDepthChanged("16-bit")
                                    bitDepthExpanded = false
                                }
                            )
                        }
                    }
                }

                // Input Gain Slider
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Input Gain",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = inputGain,
                        onValueChange = onInputGainChanged,
                        valueRange = 0f..100f,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryBlue,
                            activeTrackColor = PrimaryBlue,
                            inactiveTrackColor = DarkGray
                        )
                    )
                }
            }
        }
    }
}

