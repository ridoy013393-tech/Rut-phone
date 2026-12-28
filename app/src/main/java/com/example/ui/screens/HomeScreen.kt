package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeviceDiagnosticReport
import com.example.data.RootCheckItem
import com.example.ui.components.InfoPill
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalStatusColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun HomeScreen(
    report: DeviceDiagnosticReport?,
    isScanning: Boolean,
    completedCount: Int,
    totalSteps: Int,
    onRescan: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenBrands: () -> Unit,
    onCopyReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = LocalStatusColors.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero_banner") {
                HeroBannerCard(onOpenGuide = onOpenGuide)
            }

            item(key = "root_status") {
                RootStatusCard(
                    report = report,
                    isScanning = isScanning,
                    onRescan = onRescan,
                    onCopyReport = { report?.let { onCopyReport(it.toPlainTextReport()) } },
                    onShareReport = { report?.let { onShareReport(it.toPlainTextReport()) } },
                )
            }

            item(key = "reality_card") {
                RealityDisclosureCard()
            }

            item(key = "progress_preview") {
                GuideProgressShortcutCard(
                    completedCount = completedCount,
                    totalSteps = totalSteps,
                    matchedBrand = report?.manufacturer,
                    onOpenGuide = onOpenGuide,
                    onOpenBrands = onOpenBrands,
                    onOpenDeveloperOptions = onOpenDeveloperOptions,
                )
            }

            if (report != null) {
                item(key = "specs_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "ডিভাইস আর্কিটেকচার ও বুট তথ্য",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        SpecGrid(report = report)
                    }
                }

                item(key = "checks_breakdown") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "নিরাপত্তা ও রুট সিগন্যাল পরীক্ষা",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                report.checks.forEachIndexed { index, item ->
                                    CheckSignalRow(item = item)
                                    if (index < report.checks.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp)
                                                .height(1.dp)
                                                .background(MaterialTheme.colorScheme.outlineVariant),
                                        )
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
private fun HeroBannerCard(
    onOpenGuide: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_root_hero_1798473028987)
    } else {
        null
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = Color(0xFF0B1117),
        border = BorderStroke(1.dp, statusColors.safe.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_root_hero_1798473028987,
                contentDescription = stringResource(R.string.hero_banner_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xF00B0F14),
                                0.56f to Color(0xCC0B0F14),
                                1.0f to Color(0x330B0F14),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                InfoPill(
                    label = stringResource(R.string.hero_badge),
                    icon = Icons.Rounded.Security,
                    containerColor = Color(0xCC083822),
                    contentColor = Color(0xFF7BFFB0),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF1F5F9),
                    )
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        modifier = Modifier.fillMaxWidth(0.76f),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = onOpenGuide,
                        modifier = Modifier.testTag("hero_start_guide_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E676),
                            contentColor = Color(0xFF00391A),
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.action_start_guide),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RootStatusCard(
    report: DeviceDiagnosticReport?,
    isScanning: Boolean,
    onRescan: () -> Unit,
    onCopyReport: () -> Unit,
    onShareReport: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val isRooted = report?.isRooted == true

    val accentColor by animateColorAsState(
        targetValue = when {
            isScanning -> statusColors.command
            isRooted -> statusColors.safe
            else -> statusColors.warning
        },
        label = "status_accent",
    )
    val badgeBg = when {
        isScanning -> statusColors.commandContainer
        isRooted -> statusColors.safeContainer
        else -> statusColors.warningContainer
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = accentColor,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (isRooted) Icons.Rounded.VerifiedUser else Icons.Rounded.GppGood,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = when {
                            isScanning -> stringResource(R.string.action_checking)
                            isRooted -> stringResource(R.string.status_rooted)
                            else -> stringResource(R.string.status_not_rooted)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                    )
                    Text(
                        text = if (report != null) {
                            "${report.manufacturer} ${report.model} • Android ${report.androidVersion}"
                        } else {
                            "হার্ডওয়্যার ও সিস্টেম সিগন্যাল পড়া হচ্ছে…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (report != null) {
                        Text(
                            text = "প্যাচ টার্গেট: ${report.recommendedPatchTarget}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = statusColors.command,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRescan,
                    enabled = !isScanning,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rescan_device_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_recheck),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = onCopyReport,
                    enabled = report != null,
                    modifier = Modifier.testTag("copy_report_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy_report),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "কপি", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShareReport,
                    enabled = report != null,
                    modifier = Modifier.testTag("share_report_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.action_share_report),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RealityDisclosureCard() {
    val statusColors = LocalStatusColors.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = statusColors.warningContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, statusColors.warning.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = statusColors.warning,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.reality_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = statusColors.onWarningContainer,
                )
                Text(
                    text = stringResource(R.string.reality_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.onWarningContainer.copy(alpha = 0.92f),
                )
            }
        }
    }
}

@Composable
private fun GuideProgressShortcutCard(
    completedCount: Int,
    totalSteps: Int,
    matchedBrand: String?,
    onOpenGuide: () -> Unit,
    onOpenBrands: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
) {
    val ratio = if (totalSteps > 0) completedCount.toFloat() / totalSteps else 0f
    val percent = (ratio * 100).toInt()
    val statusColors = LocalStatusColors.current

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "আপনার A–Z রুট অগ্রগতি",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$completedCount / $totalSteps টি ধাপ সম্পন্ন হয়েছে",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "$percent%",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = statusColors.safe,
                )
            }

            LinearProgressIndicator(
                progress = { ratio },
                color = statusColors.safe,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenBrands,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_brands_shortcut"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (!matchedBrand.isNullOrBlank()) "$matchedBrand গাইড" else "ব্র্যান্ড গাইড",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onOpenDeveloperOptions,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_dev_options_shortcut"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeveloperMode,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ডেভেলপার",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecGrid(report: DeviceDiagnosticReport) {
    val rows = listOf(
        listOf(
            Triple("মডেল / কোডনেম", "${report.model} (${report.deviceCodeName})", Icons.Rounded.PhoneAndroid),
            Triple("Android / API", "${report.androidVersion} (API ${report.sdkInt})", Icons.Rounded.Memory),
        ),
        listOf(
            Triple("Bootloader", report.bootloaderStatus, Icons.Rounded.Shield),
            Triple("Verified Boot", report.verifiedBootState, Icons.Rounded.Security),
        ),
        listOf(
            Triple("Security Patch", report.securityPatch, Icons.Rounded.VerifiedUser),
            Triple("CPU ABI", report.cpuAbi, Icons.Rounded.Memory),
        ),
        listOf(
            Triple("A/B স্লট", report.abSlotStatus, Icons.Rounded.Info),
            Triple("Dynamic Partition", report.dynamicPartitions, Icons.Rounded.Info),
        ),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { (label, value, icon) ->
                    SpecMiniCard(
                        label = label,
                        value = value,
                        icon = icon,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        SpecMiniCard(
            label = "Build ID ও Kernel",
            value = "${report.buildId} • ${report.kernelVersion}",
            icon = Icons.Rounded.Memory,
            mono = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SpecMiniCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = if (mono) {
                    MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily)
                } else {
                    MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                },
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CheckSignalRow(item: RootCheckItem) {
    val statusColors = LocalStatusColors.current
    val tint = if (item.isFlagged) statusColors.safe else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (item.isFlagged) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (item.isFlagged) statusColors.warning else tint.copy(alpha = 0.7f),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.valueText,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = if (item.isFlagged) statusColors.warning else statusColors.command,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = item.detailBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
