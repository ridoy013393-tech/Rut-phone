package com.example.data

enum class RiskLevel(val labelBn: String) {
    SAFE("নিরাপদ"),
    CAUTION("সতর্কতা"),
    DANGER("উচ্চ ঝুঁকি"),
}

enum class CommandCategory(val labelBn: String) {
    ALL("সব"),
    ADB_BASICS("ADB বেসিক"),
    FASTBOOT_INFO("Fastboot তথ্য"),
    UNLOCK_FLASH("আনলক ও ফ্ল্যাশ"),
    RESCUE("বুটলুপ উদ্ধার"),
}

enum class MainTab(val route: String) {
    HOME("home"),
    GUIDE("guide"),
    BRANDS("brands"),
    TOOLS("tools"),
}

data class RootCheckItem(
    val id: String,
    val titleBn: String,
    val valueText: String,
    val detailBn: String,
    val isFlagged: Boolean,
)

data class DeviceDiagnosticReport(
    val isRooted: Boolean,
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceCodeName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val buildId: String,
    val buildTags: String,
    val securityPatch: String,
    val cpuAbi: String,
    val kernelVersion: String,
    val bootloaderStatus: String,
    val verifiedBootState: String,
    val selinuxMode: String,
    val abSlotStatus: String,
    val dynamicPartitions: String,
    val recommendedPatchTarget: String,
    val rootManagerHint: String,
    val matchedBrandKey: String,
    val checks: List<RootCheckItem>,
    val scannedAtMillis: Long,
) {
    fun toPlainTextReport(): String = buildString {
        appendLine("=== RootGuru ডিভাইস রিপোর্ট ===")
        appendLine("স্ট্যাটাস: ${if (isRooted) "রুট শনাক্ত হয়েছে" else "রুট করা নেই (স্টক)"}")
        appendLine("ব্র্যান্ড / মডেল: $manufacturer $model ($deviceCodeName)")
        appendLine("Android ভার্সন: $androidVersion (API $sdkInt)")
        appendLine("Build ID: $buildId")
        appendLine("Security Patch: $securityPatch")
        appendLine("CPU ABI: $cpuAbi")
        appendLine("Kernel: $kernelVersion")
        appendLine("Bootloader: $bootloaderStatus")
        appendLine("Verified Boot: $verifiedBootState")
        appendLine("SELinux: $selinuxMode")
        appendLine("A/B Slot: $abSlotStatus")
        appendLine("Dynamic Partitions: $dynamicPartitions")
        appendLine("সম্ভাব্য প্যাচ ফাইল: $recommendedPatchTarget")
        appendLine("Build Tags: $buildTags")
    }
}

data class GuideStep(
    val id: String,
    val stepNumber: Int,
    val phaseLabel: String,
    val titleBn: String,
    val summaryBn: String,
    val durationBn: String,
    val risk: RiskLevel,
    val instructionsBn: List<String>,
    val warningBn: String? = null,
    val commands: List<String> = emptyList(),
    val opensDeveloperOptions: Boolean = false,
    val opensAboutPhone: Boolean = false,
)

data class BrandGuide(
    val id: String,
    val matchKeys: List<String>,
    val name: String,
    val unlockPolicyBn: String,
    val difficultyBn: String,
    val risk: RiskLevel,
    val toolName: String,
    val imageTarget: String,
    val waitPeriodBn: String,
    val keyStepsBn: List<String>,
    val warningsBn: List<String>,
    val sampleCommands: List<String> = emptyList(),
)

data class CommandItem(
    val id: String,
    val category: CommandCategory,
    val titleBn: String,
    val command: String,
    val explanationBn: String,
    val risk: RiskLevel,
)
