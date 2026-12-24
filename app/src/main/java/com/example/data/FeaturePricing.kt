package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

const val DEFAULT_REMOTE_UPDATES_URL =
    "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTII/main/app/src/main/assets/updates.json"

const val DEFAULT_REMOTE_PRICING_URL =
    "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTII/main/app/src/main/assets/pricing.json"

enum class FeatureAccessLevel {
    FREE,
    UPGRADE,
    LOCKED;

    companion object {
        fun fromRaw(raw: String): FeatureAccessLevel = when (raw.trim().lowercase()) {
            "free" -> FREE
            "upgrade", "paid" -> UPGRADE
            else -> LOCKED
        }
    }
}

data class ManualPaymentConfig(
    val jazzCashTitle: String = "Sindh Test Preparation",
    val jazzCashNumber: String = "03252576654",
    val easyPaisaTitle: String = "Sindh Test Preparation",
    val easyPaisaNumber: String = "03252576654",
    val whatsappNumber: String = "+923182640708",
    val emailAddress: String = "mazharnizamani903@gmail.com",
    val instructionsSd: String = "هيٺ ڏنل JazzCash يا EasyPaisa نمبر تي رقم موڪلي، اسڪرين شاٽ واٽس ايپ تي موڪليو يا اي ميل ذريعي درخواست موڪليو. تصديق بعد رسائي کلي ويندي.",
    val instructionsEn: String = "Send the listed fee to JazzCash or EasyPaisa below, then share your payment screenshot on WhatsApp or request via Email for manual verification."
) {
    fun instructions(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) instructionsSd.ifBlank { instructionsEn }
        else instructionsEn.ifBlank { instructionsSd }
}

data class PricingFeatureItem(
    val id: String,
    val badge: String,
    val access: FeatureAccessLevel,
    val pricePkr: Int,
    val priceText: String = "",
    val durationLabel: String,
    val titleSd: String,
    val titleEn: String,
    val descriptionSd: String,
    val descriptionEn: String,
    val highlightsSd: List<String> = emptyList(),
    val highlightsEn: List<String> = emptyList()
) {
    fun resolvedPriceText(): String = priceText.ifBlank {
        when (access) {
            FeatureAccessLevel.FREE -> "Free"
            FeatureAccessLevel.LOCKED -> "Coming Soon"
            FeatureAccessLevel.UPGRADE -> if (pricePkr > 0) "PKR $pricePkr" else "Upgrade"
        }
    }
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
    fun description(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) descriptionSd.ifBlank { descriptionEn } else descriptionEn.ifBlank { descriptionSd }
    fun highlights(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) highlightsSd.ifEmpty { highlightsEn } else highlightsEn.ifEmpty { highlightsSd }
}

data class PricingCatalogBundle(
    val updatedAt: String = "",
    val paymentConfig: ManualPaymentConfig = ManualPaymentConfig(),
    val features: List<PricingFeatureItem> = emptyList()
)

data class PricingCatalogUiState(
    val bundle: PricingCatalogBundle = PricingCatalogBundle(),
    val isSyncing: Boolean = false,
    val isSyncedRemote: Boolean = false,
    val isOfflineFallback: Boolean = true
)

data class PendingPaymentSubmission(
    val featureId: String,
    val featureTitle: String,
    val amountPkr: Int,
    val method: String,
    val transactionId: String,
    val submittedAt: Long,
    val status: String = "PENDING_VERIFICATION"
)

object FeaturePricingParser {

    fun loadFromAssets(context: Context): PricingCatalogBundle = runCatching {
        val raw = context.assets.open("pricing.json").bufferedReader().use { it.readText() }
        parse(raw)
    }.getOrDefault(PricingCatalogBundle())

    fun parse(raw: String): PricingCatalogBundle {
        val obj = JSONObject(raw)
        val payObj = obj.optJSONObject("paymentConfig")
        val payConfig = if (payObj != null) {
            ManualPaymentConfig(
                jazzCashTitle = payObj.optString("jazzCashTitle", "Sindh Test Preparation"),
                jazzCashNumber = payObj.optString("jazzCashNumber", "03252576654"),
                easyPaisaTitle = payObj.optString("easyPaisaTitle", "Sindh Test Preparation"),
                easyPaisaNumber = payObj.optString("easyPaisaNumber", "03252576654"),
                whatsappNumber = payObj.optString("whatsappNumber", "+923182640708"),
                emailAddress = payObj.optString("emailAddress", "mazharnizamani903@gmail.com"),
                instructionsSd = payObj.optString("instructionsSd"),
                instructionsEn = payObj.optString("instructionsEn")
            )
        } else ManualPaymentConfig()

        val arr = obj.optJSONArray("features") ?: obj.optJSONArray("premiumFeatures") ?: JSONArray()
        val features = buildList {
            for (i in 0 until arr.length()) {
                val f = arr.optJSONObject(i) ?: continue
                val statusRaw = f.optString("status").ifBlank { f.optString("access", "locked") }
                add(
                    PricingFeatureItem(
                        id = f.optString("id", "feature_$i"),
                        badge = f.optString("badge", "NEW"),
                        access = FeatureAccessLevel.fromRaw(statusRaw),
                        pricePkr = f.optInt("pricePkr", 0).coerceAtLeast(0),
                        priceText = f.optString("priceText"),
                        durationLabel = f.optString("durationLabel", "Monthly"),
                        titleSd = f.optString("titleSd"),
                        titleEn = f.optString("titleEn"),
                        descriptionSd = f.optString("descriptionSd"),
                        descriptionEn = f.optString("descriptionEn"),
                        highlightsSd = readStringList(f.optJSONArray("highlightsSd")),
                        highlightsEn = readStringList(f.optJSONArray("highlightsEn"))
                    )
                )
            }
        }
        return PricingCatalogBundle(
            updatedAt = obj.optString("updatedAt"),
            paymentConfig = payConfig,
            features = features
        )
    }

    fun exportPricingJson(bundle: PricingCatalogBundle): String {
        val featuresArr = JSONArray()
        bundle.features.forEach { f ->
            featuresArr.put(
                JSONObject().apply {
                    put("id", f.id)
                    put("badge", f.badge)
                    put("status", f.access.name)
                    put("access", f.access.name.lowercase())
                    put("pricePkr", f.pricePkr)
                    put("priceText", f.resolvedPriceText())
                    put("durationLabel", f.durationLabel)
                    put("titleSd", f.titleSd)
                    put("titleEn", f.titleEn)
                    put("descriptionSd", f.descriptionSd)
                    put("descriptionEn", f.descriptionEn)
                    put("highlightsSd", JSONArray(f.highlightsSd))
                    put("highlightsEn", JSONArray(f.highlightsEn))
                }
            )
        }
        return JSONObject().apply {
            put("updatedAt", bundle.updatedAt.ifBlank { "2026-12-24" })
            put("paymentConfig", JSONObject().apply {
                put("jazzCashTitle", bundle.paymentConfig.jazzCashTitle)
                put("jazzCashNumber", bundle.paymentConfig.jazzCashNumber)
                put("easyPaisaTitle", bundle.paymentConfig.easyPaisaTitle)
                put("easyPaisaNumber", bundle.paymentConfig.easyPaisaNumber)
                put("whatsappNumber", bundle.paymentConfig.whatsappNumber)
                put("emailAddress", bundle.paymentConfig.emailAddress)
                put("instructionsSd", bundle.paymentConfig.instructionsSd)
                put("instructionsEn", bundle.paymentConfig.instructionsEn)
            })
            put("premiumFeatures", featuresArr)
            put("features", featuresArr)
        }.toString(2)
    }

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    fun encodePayments(items: List<PendingPaymentSubmission>): String {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("featureId", p.featureId)
                    put("featureTitle", p.featureTitle)
                    put("amountPkr", p.amountPkr)
                    put("method", p.method)
                    put("transactionId", p.transactionId)
                    put("submittedAt", p.submittedAt)
                    put("status", p.status)
                }
            )
        }
        return arr.toString()
    }

    fun decodePayments(raw: String): List<PendingPaymentSubmission> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    PendingPaymentSubmission(
                        featureId = o.optString("featureId"),
                        featureTitle = o.optString("featureTitle"),
                        amountPkr = o.optInt("amountPkr", 0),
                        method = o.optString("method", "JazzCash"),
                        transactionId = o.optString("transactionId"),
                        submittedAt = o.optLong("submittedAt", 0L),
                        status = o.optString("status", "PENDING_VERIFICATION")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
