package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Clean donor profile model structured for seamless future Firebase Firestore / backend sync.
 */
data class BloodDonor(
    val id: String = UUID.randomUUID().toString(),
    val fullName: String,
    val bloodGroup: String,
    val phone: String,
    val email: String,
    val area: String,
    val nearestHospital: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun matchesQuery(rawQuery: String, bloodGroupFilter: String?): Boolean {
        if (!bloodGroupFilter.isNullOrBlank() && bloodGroupFilter != "ALL") {
            if (!bloodGroup.equals(bloodGroupFilter, ignoreCase = true)) {
                return false
            }
        }
        val query = rawQuery.trim().lowercase()
        if (query.isEmpty()) return true
        return nearestHospital.lowercase().contains(query) ||
            area.lowercase().contains(query) ||
            bloodGroup.lowercase().contains(query) ||
            fullName.lowercase().contains(query)
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fullName", fullName)
        put("bloodGroup", bloodGroup)
        put("phone", phone)
        put("email", email)
        put("area", area)
        put("nearestHospital", nearestHospital)
        put("createdAt", createdAt)
    }

    companion object {
        fun fromJson(obj: JSONObject): BloodDonor? {
            val fullName = obj.optString("fullName").trim()
            val bloodGroup = obj.optString("bloodGroup").trim()
            val phone = obj.optString("phone").trim()
            if (fullName.isEmpty() || bloodGroup.isEmpty() || phone.isEmpty()) return null
            return BloodDonor(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                fullName = fullName,
                bloodGroup = bloodGroup,
                phone = phone,
                email = obj.optString("email").trim(),
                area = obj.optString("area").trim(),
                nearestHospital = obj.optString("nearestHospital").trim(),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
    }
}

val SINDH_BLOOD_GROUPS: List<String> = listOf(
    "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
)

val SINDH_CIVIL_HOSPITALS: List<String> = listOf(
    "Civil Hospital Hyderabad",
    "Civil Hospital Badin",
    "Civil Hospital Jamshoro",
    "Civil Hospital Karachi",
    "Civil Hospital Sukkur",
    "Civil Hospital Larkana",
    "Civil Hospital Mirpurkhas",
    "Civil Hospital Nawabshah",
    "Civil Hospital Thatta",
    "Civil Hospital Sanghar",
    "Civil Hospital Khairpur",
    "Civil Hospital Dadu",
    "Civil Hospital Tando Allahyar",
    "Civil Hospital Matiari",
    "Civil Hospital Jacobabad",
    "Civil Hospital Shikarpur"
)

/**
 * Local JSON-backed Blood Donor repository exposing a reactive StateFlow.
 * Kept isolated from UI so a remote Firebase / REST data source can be plugged in later
 * without changing ViewModel or Compose screen contracts.
 */
class BloodDonorRepository(context: Context) {

    private val storageFile = File(context.applicationContext.filesDir, FILE_NAME)
    private val lock = Any()

    private val _donors = MutableStateFlow<List<BloodDonor>>(emptyList())
    val donors: StateFlow<List<BloodDonor>> = _donors.asStateFlow()

    init {
        loadDonors()
    }

    fun loadDonors() {
        synchronized(lock) {
            if (!storageFile.exists()) {
                _donors.value = emptyList()
                return
            }
            val parsed = runCatching {
                val raw = storageFile.readText(Charsets.UTF_8)
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        BloodDonor.fromJson(obj)?.let(::add)
                    }
                }.sortedByDescending { it.createdAt }
            }.getOrDefault(emptyList())
            _donors.value = parsed
        }
    }

    fun addDonor(donor: BloodDonor): BloodDonor {
        synchronized(lock) {
            val normalized = donor.copy(
                id = donor.id.ifBlank { UUID.randomUUID().toString() },
                fullName = donor.fullName.trim(),
                bloodGroup = donor.bloodGroup.trim().uppercase(),
                phone = donor.phone.trim(),
                email = donor.email.trim(),
                area = donor.area.trim(),
                nearestHospital = donor.nearestHospital.trim(),
                createdAt = System.currentTimeMillis()
            )
            val updated = listOf(normalized) + _donors.value.filterNot { it.id == normalized.id }
            persist(updated)
            _donors.value = updated
            return normalized
        }
    }

    fun deleteDonor(id: String) {
        synchronized(lock) {
            val updated = _donors.value.filterNot { it.id == id }
            persist(updated)
            _donors.value = updated
        }
    }

    private fun persist(list: List<BloodDonor>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        runCatching {
            val tempFile = File(storageFile.parentFile, "$FILE_NAME.tmp")
            tempFile.writeText(array.toString(), Charsets.UTF_8)
            if (!tempFile.renameTo(storageFile)) {
                storageFile.writeText(array.toString(), Charsets.UTF_8)
                tempFile.delete()
            }
        }
    }

    companion object {
        private const val FILE_NAME = "blood_donors.json"
    }
}
