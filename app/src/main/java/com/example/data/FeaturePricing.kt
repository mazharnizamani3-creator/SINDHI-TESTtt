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
    PAID,
    LOCKED;

    companion object {
        fun fromRaw(raw: String): FeatureAccessLevel = when (raw.trim().lowercase()) {
            "free" -> FREE
            "paid" -> PAID
            else -> LOCKED
        }
    }
}

data class ManualPaymentConfig(
    val jazzCashTitle: String = "Sindh Test Preparation",
    val jazzCashNumber: String = "0300-0000000",
    val easyPaisaTitle: String = "Sindh Test Preparation",
    val easyPaisaNumber: String = "0345-0000000",
    val whatsappNumber: String = "+923000000000",
    val instructionsSd: String = "JazzCash يا EasyPaisa تي رقم موڪلي ٽرانزيڪشن ID داخل ڪريو ۽ اسڪرين شاٽ واٽس ايپ تي موڪليو.",
    val instructionsEn: String = "Send the fee to JazzCash or EasyPaisa below, enter your Transaction ID, and send the screenshot on WhatsApp for verification."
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
    val durationLabel: String,
    val titleSd: String,
    val titleEn: String,
    val descriptionSd: String,
    val descriptionEn: String,
    val highlightsSd: List<String> = emptyList(),
    val highlightsEn: List<String> = emptyList()
) {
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
                jazzCashNumber = payObj.optString("jazzCashNumber", "0300-0000000"),
                easyPaisaTitle = payObj.optString("easyPaisaTitle", "Sindh Test Preparation"),
                easyPaisaNumber = payObj.optString("easyPaisaNumber", "0345-0000000"),
                whatsappNumber = payObj.optString("whatsappNumber", "+923000000000"),
                instructionsSd = payObj.optString("instructionsSd"),
                instructionsEn = payObj.optString("instructionsEn")
            )
        } else ManualPaymentConfig()

        val arr = obj.optJSONArray("features") ?: JSONArray()
        val features = buildList {
            for (i in 0 until arr.length()) {
                val f = arr.optJSONObject(i) ?: continue
                add(
                    PricingFeatureItem(
                        id = f.optString("id", "feature_$i"),
                        badge = f.optString("badge", "NEW"),
                        access = FeatureAccessLevel.fromRaw(f.optString("access", "locked")),
                        pricePkr = f.optInt("pricePkr", 0).coerceAtLeast(0),
                        durationLabel = f.optString("durationLabel", "Lifetime"),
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
