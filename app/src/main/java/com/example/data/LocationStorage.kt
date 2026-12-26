package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.util.Log

/**
 * Searchable Sindh District / City / Taluka directory for mandatory first-time
 * location setup and live 4-in-1 weather & crop alerts.
 */
object SindhDistrictDirectory {
    val places: List<LocationPlace> = listOf(
        LocationPlace("karachi", "Karachi", "ڪراچي", "Karachi Division", 24.8607, 67.0011),
        LocationPlace("hyderabad", "Hyderabad", "حيدرآباد", "Hyderabad District", 25.3960, 68.3578),
        LocationPlace("jamshoro", "Jamshoro", "ڄامشورو", "Jamshoro District", 25.4283, 68.2820),
        LocationPlace("sukkur", "Sukkur", "سکر", "Sukkur District", 27.7052, 68.8574),
        LocationPlace("larkana", "Larkana", "لاڙڪاڻو", "Larkana District", 27.5590, 68.2120),
        LocationPlace("nawabshah", "Nawabshah (SBA)", "نوابشاهه", "Shaheed Benazirabad", 26.2442, 68.4100),
        LocationPlace("mirpurkhas", "Mirpurkhas", "ميرپورخاص", "Mirpurkhas District", 25.5276, 69.0159),
        LocationPlace("tando_allahyar", "Tando Allahyar", "ٽنڊو الهيار", "Tando Allahyar District", 25.4605, 68.7190),
        LocationPlace("tando_muhammad_khan", "Tando Muhammad Khan", "ٽنڊو محمد خان", "TMK District", 25.1230, 68.5370),
        LocationPlace("tando_ghulam_hyder", "Tando Ghulam Hyder", "ٽنڊو غلام حيدر", "TMK Taluka", 25.0080, 68.7040),
        LocationPlace("thatta", "Thatta", "ٺٽو", "Thatta District", 24.7461, 67.9243),
        LocationPlace("badin", "Badin", "بدين", "Badin District", 24.6560, 68.8384),
        LocationPlace("dadu", "Dadu", "دادو", "Dadu District", 26.7319, 67.7750),
        LocationPlace("sanghar", "Sanghar", "سانگهڙ", "Sanghar District", 26.0466, 68.9481),
        LocationPlace("umerkot", "Umerkot", "عمرڪوٽ", "Umerkot District", 25.3616, 69.7362),
        LocationPlace("matiari", "Matiari", "مٽياري", "Matiari District", 25.5971, 68.4467),
        LocationPlace("hala", "Hala", "هالا", "Matiari Taluka", 25.8146, 68.4219),
        LocationPlace("bhit_shah", "Bhit Shah", "ڀٽ شاهه", "Matiari Taluka", 25.8056, 68.4914),
        LocationPlace("khairpur", "Khairpur", "خيرپور", "Khairpur District", 27.5295, 68.7592),
        LocationPlace("jacobabad", "Jacobabad", "جيڪب آباد", "Jacobabad District", 28.2819, 68.4388),
        LocationPlace("shikarpur", "Shikarpur", "شڪارپور", "Shikarpur District", 27.9571, 68.6380),
        LocationPlace("ghotki", "Ghotki", "گهوٽڪي", "Ghotki District", 28.0060, 69.3161),
        LocationPlace("naushahro_feroze", "Naushahro Feroze", "نوشهرو فيروز", "Naushahro Feroze", 26.8401, 68.1227),
        LocationPlace("tharparkar_mithi", "Mithi (Tharparkar)", "مٺي (ٿرپارڪر)", "Tharparkar District", 24.7370, 69.7971),
        LocationPlace("sujawal", "Sujawal", "سجاول", "Sujawal District", 24.6064, 68.0715),
        LocationPlace("qambar_shahdadkot", "Qambar Shahdadkot", "قمبر شهدادڪوٽ", "Qambar District", 27.5875, 68.0007),
        LocationPlace("kashmore", "Kashmore", "ڪشمور", "Kashmore District", 28.4326, 69.5836),
        LocationPlace("tando_jam", "Tando Jam", "ٽنڊو ڄام", "Hyderabad Taluka", 25.4281, 68.5292),
        LocationPlace("kotri", "Kotri", "ڪوٽڙي", "Jamshoro Taluka", 25.3657, 68.3083),
        LocationPlace("sehwan", "Sehwan Sharif", "سيوهڻ شريف", "Jamshoro Taluka", 26.4250, 67.8617)
    )
}

object LocationStorage {
    private const val PREFS_NAME = "smart_sindh_location_prefs"
    private const val KEY_LOCATION_SET = "location_is_set"
    private const val KEY_ID = "loc_id"
    private const val KEY_NAME_EN = "loc_name_en"
    private const val KEY_NAME_SD = "loc_name_sd"
    private const val KEY_SUBTITLE = "loc_subtitle"
    private const val KEY_LAT = "loc_lat"
    private const val KEY_LON = "loc_lon"

    fun isLocationSet(context: Context): Boolean {
        return try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LOCATION_SET, false)
        } catch (_: Exception) {
            false
        }
    }

    fun saveLocation(context: Context, place: LocationPlace) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_LOCATION_SET, true)
                .putString(KEY_ID, place.id)
                .putString(KEY_NAME_EN, place.nameEn)
                .putString(KEY_NAME_SD, place.nameSd)
                .putString(KEY_SUBTITLE, place.region)
                .putString(KEY_LAT, place.lat.toString())
                .putString(KEY_LON, place.lon.toString())
                .apply()
        } catch (e: Exception) {
            Log.w("LocationStorage", "Failed saving location: ${e.message}")
        }
    }

    fun loadSavedLocation(context: Context): LocationPlace? {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(KEY_LOCATION_SET, false)) return null
            val nameEn = prefs.getString(KEY_NAME_EN, null) ?: return null
            val lat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: return null
            val lon = prefs.getString(KEY_LON, null)?.toDoubleOrNull() ?: return null
            LocationPlace(
                id = prefs.getString(KEY_ID, "saved_loc").orEmpty().ifBlank { "saved_loc" },
                nameEn = nameEn,
                nameSd = prefs.getString(KEY_NAME_SD, nameEn).orEmpty().ifBlank { nameEn },
                region = prefs.getString(KEY_SUBTITLE, "Sindh, Pakistan").orEmpty(),
                lat = lat,
                lon = lon
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Crash-safe GPS helper using platform LocationManager (zero GMS dependency).
     * Requires runtime location permission granted before calling.
     */
    @SuppressLint("MissingPermission")
    fun resolveCurrentGpsPlace(context: Context): LocationPlace? {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var best: Location? = null
            for (p in providers) {
                val loc = try {
                    lm.getLastKnownLocation(p)
                } catch (_: Exception) {
                    null
                }
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            }
            best?.let { loc ->
                LocationPlace(
                    id = "gps_current",
                    nameEn = "Current Location",
                    nameSd = "موجوده جڳهه",
                    region = "${"%.3f".format(loc.latitude)}, ${"%.3f".format(loc.longitude)}",
                    lat = loc.latitude,
                    lon = loc.longitude
                )
            }
        } catch (e: Exception) {
            Log.w("LocationStorage", "GPS resolution skipped: ${e.message}")
            null
        }
    }
}
