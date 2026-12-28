package com.example.data

import android.annotation.SuppressLint
import android.os.Build
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Performs safe, read-only on-device inspection using public Android APIs,
 * standard filesystem existence checks, and read-only system properties.
 * Does NOT attempt any exploit or privilege escalation.
 */
object DeviceInspector {

    private val suPaths = listOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su",
        "/system/xbin/daemonsu",
    )

    private val magiskPaths = listOf(
        "/sbin/.magisk",
        "/data/adb/magisk",
        "/cache/magisk.log",
        "/data/adb/ksu",
        "/data/adb/ap",
    )

    suspend fun inspect(): DeviceDiagnosticReport = withContext(Dispatchers.IO) {
        val foundSuPath = suPaths.firstOrNull { path ->
            runCatching { File(path).exists() }.getOrDefault(false)
        }
        val whichSu = runCatching { checkWhichSu() }.getOrNull()
        val foundMagiskPath = magiskPaths.firstOrNull { path ->
            runCatching { File(path).exists() }.getOrDefault(false)
        }
        val buildTags = Build.TAGS.orEmpty().ifBlank { "অজানা" }
        val hasTestKeys = buildTags.contains("test-keys", ignoreCase = true)

        val selinuxRaw = readSelinuxMode()
        val isSelinuxPermissive = selinuxRaw.equals("Permissive", ignoreCase = true)

        val slotSuffix = readSystemProperty("ro.boot.slot_suffix")
        val abUpdate = readSystemProperty("ro.build.ab_update")
        val isAbDevice = slotSuffix.isNotBlank() || abUpdate.equals("true", ignoreCase = true)
        val abSlotDisplay = when {
            slotSuffix.isNotBlank() -> "সমর্থিত (সক্রিয় স্লট: ${slotSuffix.removePrefix("_").uppercase()})"
            abUpdate.equals("true", ignoreCase = true) -> "সমর্থিত (A/B Seamless)"
            else -> "A-only বা লুকানো"
        }

        val dynamicProp = readSystemProperty("ro.boot.dynamic_partitions")
        val dynamicDisplay = when {
            dynamicProp.equals("true", ignoreCase = true) -> "হ্যাঁ (Super Partition)"
            dynamicProp.equals("false", ignoreCase = true) -> "না (Legacy)"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> "সম্ভবত হ্যাঁ (Android 10+)"
            else -> "না"
        }

        val flashLocked = readSystemProperty("ro.boot.flash.locked")
        val vbmetaState = readSystemProperty("ro.boot.vbmeta.device_state")
        val bootloaderDisplay = when {
            vbmetaState.equals("unlocked", ignoreCase = true) || flashLocked == "0" -> "আনলকড (Unlocked)"
            vbmetaState.equals("locked", ignoreCase = true) || flashLocked == "1" -> "লকড (Locked)"
            else -> "লুকানো / অজানা (SELinux সুরক্ষিত)"
        }

        val verifiedBoot = readSystemProperty("ro.boot.verifiedbootstate").ifBlank { "অজানা" }
        val verifiedBootDisplay = when (verifiedBoot.lowercase()) {
            "green" -> "Green (সম্পূর্ণ স্টক ও যাচাইকৃত)"
            "yellow" -> "Yellow (কাস্টম কী)"
            "orange" -> "Orange (বুটলোডার আনলকড)"
            "red" -> "Red (সতর্কতা: যাচাই ব্যর্থ)"
            else -> "সিস্টেম দ্বারা লুকানো"
        }

        val firstApiLevel = readSystemProperty("ro.product.first_api_level").toIntOrNull()
            ?: readSystemProperty("ro.vendor.api_level").toIntOrNull()
            ?: Build.VERSION.SDK_INT

        val patchTarget = if (firstApiLevel >= Build.VERSION_CODES.TIRAMISU) {
            "init_boot.img (Android 13+ লঞ্চ ডিভাইস)"
        } else {
            "boot.img (প্রাথমিকভাবে — না থাকলে init_boot.img দেখুন)"
        }

        val rootManagerHint = when {
            foundMagiskPath?.contains("ksu") == true -> "KernelSU ফাইল শনাক্ত"
            foundMagiskPath?.contains("ap") == true -> "APatch ফাইল শনাক্ত"
            foundMagiskPath?.contains("magisk") == true -> "Magisk ফাইল শনাক্ত"
            else -> "কোনো রুট ম্যানেজার ফাইল পাওয়া যায়নি"
        }

        val isRooted = foundSuPath != null || !whichSu.isNullOrBlank() || foundMagiskPath != null

        val checks = listOf(
            RootCheckItem(
                id = "su_binary",
                titleBn = "SU বাইনারি পরীক্ষা",
                valueText = foundSuPath ?: whichSu ?: "পাওয়া যায়নি",
                detailBn = if (foundSuPath != null || !whichSu.isNullOrBlank()) {
                    "সিস্টেম পাথে su বাইনারি উপস্থিত আছে।"
                } else {
                    "কোনো সাধারণ ডিরেক্টরিতে su বাইনারি নেই।"
                },
                isFlagged = foundSuPath != null || !whichSu.isNullOrBlank(),
            ),
            RootCheckItem(
                id = "root_manager",
                titleBn = "Magisk / KernelSU ফাইল",
                valueText = foundMagiskPath ?: "পাওয়া যায়নি",
                detailBn = rootManagerHint,
                isFlagged = foundMagiskPath != null,
            ),
            RootCheckItem(
                id = "build_tags",
                titleBn = "Build Tags সিগনেচার",
                valueText = buildTags,
                detailBn = if (hasTestKeys) {
                    "test-keys পাওয়া গেছে (কাস্টম বা এমুলেটর বিল্ড)।"
                } else {
                    "release-keys (অফিশিয়াল রিলিজ বিল্ড)।"
                },
                isFlagged = hasTestKeys,
            ),
            RootCheckItem(
                id = "selinux",
                titleBn = "SELinux নিরাপত্তা মোড",
                valueText = selinuxRaw,
                detailBn = if (isSelinuxPermissive) {
                    "Permissive মোডে রয়েছে (স্টক ফোনে সাধারণত Enforcing থাকে)।"
                } else {
                    "Android সিস্টেম স্যান্ডবক্স সক্রিয় রয়েছে।"
                },
                isFlagged = isSelinuxPermissive,
            ),
            RootCheckItem(
                id = "ab_slot",
                titleBn = "A/B স্লট আর্কিটেকচার",
                valueText = if (isAbDevice) "A/B সমর্থিত" else "A-only / অজানা",
                detailBn = abSlotDisplay,
                isFlagged = false,
            ),
        )

        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val brand = Build.BRAND.orEmpty().replaceFirstChar { it.uppercase() }
        val combinedBrand = "$manufacturer $brand ${Build.MODEL.orEmpty()}".lowercase()
        val matchedBrandKey = when {
            combinedBrand.contains("pixel") || combinedBrand.contains("google") -> "pixel"
            combinedBrand.contains("xiaomi") || combinedBrand.contains("redmi") || combinedBrand.contains("poco") -> "xiaomi"
            combinedBrand.contains("samsung") -> "samsung"
            combinedBrand.contains("oneplus") || combinedBrand.contains("nothing") -> "oneplus"
            combinedBrand.contains("motorola") || combinedBrand.contains("moto") || combinedBrand.contains("asus") -> "motorola"
            combinedBrand.contains("realme") || combinedBrand.contains("oppo") || combinedBrand.contains("vivo") || combinedBrand.contains("iqoo") -> "oppo_vivo"
            else -> ""
        }

        val kernel = System.getProperty("os.version").orEmpty().ifBlank { "অজানা" }
        val abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "অজানা" }
        val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH.orEmpty().ifBlank { "অজানা" }
        } else {
            "অজানা"
        }

        DeviceDiagnosticReport(
            isRooted = isRooted,
            manufacturer = manufacturer.ifBlank { "Android" },
            brand = brand.ifBlank { "Generic" },
            model = Build.MODEL.orEmpty().ifBlank { "Unknown" },
            deviceCodeName = Build.DEVICE.orEmpty().ifBlank { "unknown" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            sdkInt = Build.VERSION.SDK_INT,
            buildId = Build.DISPLAY.orEmpty().ifBlank { Build.ID.orEmpty() },
            buildTags = buildTags,
            securityPatch = securityPatch,
            cpuAbi = abi,
            kernelVersion = kernel,
            bootloaderStatus = bootloaderDisplay,
            verifiedBootState = verifiedBootDisplay,
            selinuxMode = selinuxRaw,
            abSlotStatus = abSlotDisplay,
            dynamicPartitions = dynamicDisplay,
            recommendedPatchTarget = patchTarget,
            rootManagerHint = rootManagerHint,
            matchedBrandKey = matchedBrandKey,
            checks = checks,
            scannedAtMillis = System.currentTimeMillis(),
        )
    }

    private fun checkWhichSu(): String? {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val line = reader.readLine()?.trim()
            if (!line.isNullOrBlank()) line else null
        } catch (_: Exception) {
            null
        } finally {
            process?.destroy()
        }
    }

    private fun readSelinuxMode(): String {
        return try {
            val file = File("/sys/fs/selinux/enforce")
            if (file.exists() && file.canRead()) {
                when (file.readText().trim()) {
                    "1" -> "Enforcing"
                    "0" -> "Permissive"
                    else -> "সুরক্ষিত"
                }
            } else {
                "Enforcing (সুরক্ষিত)"
            }
        } catch (_: Exception) {
            "Enforcing (সুরক্ষিত)"
        }
    }

    @SuppressLint("PrivateApi")
    private fun readSystemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String).orEmpty().trim()
        } catch (_: Exception) {
            ""
        }
    }
}
