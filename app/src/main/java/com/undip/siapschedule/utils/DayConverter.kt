package com.undip.siapschedule.utils

/**
 * Utility functions for converting day names between Indonesian and English
 */
object DayConverter {
    
    private val indonesianToEnglish = mapOf(
        "senin" to "monday",
        "selasa" to "tuesday",
        "rabu" to "wednesday",
        "kamis" to "thursday",
        "jumat" to "friday",
        "sabtu" to "saturday",
        "minggu" to "sunday"
    )
    
    private val englishToIndonesian = mapOf(
        "monday" to "Senin",
        "tuesday" to "Selasa",
        "wednesday" to "Rabu",
        "thursday" to "Kamis",
        "friday" to "Jumat",
        "saturday" to "Sabtu",
        "sunday" to "Minggu"
    )
    
    /**
     * Normalize day name to lowercase for comparison
     * Supports both Indonesian and English
     */
    fun normalizeDayName(day: String): String {
        return day.lowercase().trim()
    }
    
    /**
     * Check if two day names match (case-insensitive, supports ID and EN)
     */
    fun isSameDay(day1: String, day2: String): Boolean {
        val normalized1 = normalizeDayName(day1)
        val normalized2 = normalizeDayName(day2)
        
        // Direct match
        if (normalized1 == normalized2) return true
        
        // Cross-language match
        val day1EN = indonesianToEnglish[normalized1] ?: normalized1
        val day2EN = indonesianToEnglish[normalized2] ?: normalized2
        
        return day1EN == day2EN
    }
    
    /**
     * Convert English day name to Indonesian
     */
    fun toIndonesian(englishDay: String): String {
        return englishToIndonesian[englishDay.lowercase()] ?: englishDay
    }
    
    /**
     * Convert Indonesian day name to English
     */
    fun toEnglish(indonesianDay: String): String {
        return indonesianToEnglish[indonesianDay.lowercase()] ?: indonesianDay
    }
    
    /**
     * Get all Indonesian day names in order
     */
    fun getAllIndonesianDays(): List<String> {
        return listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    }
    
    /**
     * Get all English day names in order
     */
    fun getAllEnglishDays(): List<String> {
        return listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    }
}
