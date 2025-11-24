package com.zibran.focusvault.utils.packageclassifier

import com.zibran.focusvault.data.enums.AppCategory

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

object AppCategoryClassifier {

    // Known popular social full package names & common prefixes (keep expanding)
    private val socialExact = setOf(
        "com.facebook.katana",
        "com.facebook.orca",        // Messenger
        "com.instagram.android",
        "com.whatsapp",
        "com.snapchat.android",
        "com.twitter.android",
        "com.x",
        "com.reddit.frontpage",
        "com.reddit",
        "com.discord",
        "org.telegram.messenger",
        "org.thoughtcrime.securesms", // Signal
        "com.zhiliaoapp.musically", // TikTok (legacy package)
        "com.linkedin.android",
        "com.pinterest",
        "com.viber.voip",
        "com.kakao.talk"
    )

    private val socialPrefixes = listOf(
        "com.facebook",
        "com.instagram",
        "com.whatsapp",
        "com.snapchat",
        "com.twitter",
        "com.reddit",
        "com.discord",
        "org.telegram",
        "com.tiktok",
        "com.zhiliaoapp",
        "com.x"
    )

    // Known e-commerce exact / prefixes
    private val ecommerceExact = setOf(
        "in.amazon.mShop.android.shopping",
        "com.amazon.mShop.android.shopping",
        "com.flipkart.android",
        "com.myntra.android",
        "com.ebay.mobile",
        "com.snapdeal.main",
        "com.shopclues",
        "com.aliexpress.mobile"
    )
    private val ecommercePrefixes = listOf(
        "com.amazon",
        "com.flipkart",
        "in.amazon",
        "com.ebay",
        "com.myntra",
        "com.aliexpress",
        "com.shop"
    )

    /**
     * Classify using multiple signals:
     * 1) ApplicationInfo.category if available (SOCIAL constant)
     * 2) Exact package name matches (popular apps)
     * 3) Prefix pattern matches
     * 4) Fallback: OTHER
     *
     * We intentionally prefer ApplicationInfo.category because Play/OS sets it.
     */
    fun classify(context: Context, packageName: String): AppCategory {
        val pm = context.packageManager
        try {
            val ai = pm.getApplicationInfo(packageName, 0)

            // 1) Use ApplicationInfo.category when available (API 26+)
            val cat = try {
                if (ai.category >= 0) ai.category else ApplicationInfo.CATEGORY_UNDEFINED
            } catch (e: Throwable) {
                ApplicationInfo.CATEGORY_UNDEFINED
            }

            when (cat) {
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.OTHER
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.OTHER
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.OTHER
                // continue with others as needed
            }

            val pkg = packageName.lowercase()

            // 2) Exact matches
            if (socialExact.contains(pkg)) return AppCategory.SOCIAL
            if (ecommerceExact.contains(pkg)) return AppCategory.ECOMMERCE

            // 3) Prefix/pattern matches
            if (socialPrefixes.any { pkg.startsWith(it) }) return AppCategory.SOCIAL
            if (ecommercePrefixes.any { pkg.startsWith(it) }) return AppCategory.ECOMMERCE

            // 4) Heuristic: apps that expose ACTION_SEND and have social-like labels could be social.
            // (Optional slower path — can be enabled if needed)

        } catch (e: PackageManager.NameNotFoundException) {
            // ignore
        }

        return AppCategory.OTHER
    }
}
