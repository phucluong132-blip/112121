package com.example

import java.security.MessageDigest

/**
 * Cấu hình trung tâm của LDP STORE.
 *
 * HƯỚNG DẪN DÀNH CHO CHỦ CỬA HÀNG (ADMIN):
 * 1. DEFAULT_STORE_FEED_URL:
 *    Dán link GitHub Raw tới file store.json trên repo Public của bạn, ví dụ:
 *    "https://raw.githubusercontent.com/phucluong132-blip/ldp-store-feed/main/store.json"
 *
 * 2. ADMIN_PIN_SHA256:
 *    TUYỆT ĐỐI KHÔNG lưu mã PIN dạng văn bản thường.
 *    Mặc định hiện tại là SHA-256 của PIN "231210".
 *    Trước khi phát hành chính thức, hãy đổi sang hash PIN riêng của bạn bằng lệnh:
 *      printf 'MA_PIN_CUA_BAN' | sha256sum
 *
 * 3. ENABLE_ADMIN_MODE:
 *    Đặt thành `false` trước khi build APK phát hành công khai cho người dùng thường
 *    để vô hiệu hóa hoàn toàn mọi lối vào Admin ở mức biên dịch.
 */
object StoreConfig {
    const val DEFAULT_STORE_FEED_URL: String = ""

    const val ENABLE_ADMIN_MODE: Boolean = true

    // SHA-256 của PIN mặc định "231210" — hãy thay bằng hash riêng trước khi phát hành!
    const val ADMIN_PIN_SHA256: String =
        "1f173621d7ee66c3a80fdcefa48c1815c15376cf480cf6313b81047ce3d129a8"

    const val ADMIN_MAX_FAILED_ATTEMPTS: Int = 5
    const val ADMIN_LOCKOUT_SECONDS: Int = 60
    const val ADMIN_TAP_COUNT_TO_UNLOCK: Int = 7

    fun isValidConfiguredFeedUrl(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (url.isEmpty()) return false
        val lower = url.lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        if (url.contains('<') || url.contains('>') || url.contains("...")) return false
        return true
    }

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        return buildString(digest.size * 2) {
            for (byte in digest) {
                val hex = (byte.toInt() and 0xFF).toString(16)
                if (hex.length == 1) append('0')
                append(hex)
            }
        }
    }

    fun verifyAdminPin(candidatePin: String): Boolean {
        if (!ENABLE_ADMIN_MODE) return false
        val cleaned = candidatePin.trim()
        if (cleaned.isEmpty()) return false
        val candidateBytes = sha256Hex(cleaned).lowercase().toByteArray(Charsets.UTF_8)
        val expectedBytes = ADMIN_PIN_SHA256.trim().lowercase().toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(candidateBytes, expectedBytes)
    }

    /**
     * Ứng dụng chính thức duy nhất được nạp sẵn trong LDP STORE.
     * Sử dụng id cố định "pkg_com.ldp.vpn" để tránh trùng lặp khi đồng bộ lại từ DEFAULT_STORE_FEED_URL.
     * Hãy cập nhật downloadUrl (link .apk GitHub Releases) và iconUri (.png nếu có) trong store.json hoặc chế độ Admin.
     */
    fun buildOfficialLdpVpn(now: Long = System.currentTimeMillis()): com.example.data.model.StoreApp =
        com.example.data.model.StoreApp(
            id = "pkg_com.ldp.vpn",
            name = "LDP VPN",
            developer = "LDP",
            type = com.example.data.model.AppType.APP,
            category = com.example.data.model.AppCategory.TOOLS,
            packageName = "com.ldp.vpn",
            version = "1.0.0",
            versionCode = 1,
            sizeMb = 12f,
            description = "Ứng dụng VPN và tường lửa bảo mật gọn nhẹ giúp kiểm soát kết nối, ẩn IP và bảo vệ quyền riêng tư khi truy cập mạng.",
            whatsNew = "Phát hành phiên bản đầu tiên trên LDP STORE.",
            downloadUrl = "",
            iconUri = "",
            screenshotUris = emptyList(),
            isFeaturedBanner = true,
            accentColorIndex = 0,
            isRemote = true,
            createdAt = now,
            updatedAt = now
        )
}
