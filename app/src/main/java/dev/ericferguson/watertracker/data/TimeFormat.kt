package dev.ericferguson.watertracker.data

/** How clock times are shown: following the phone's 12/24-hour setting, or always one or the other. */
enum class TimeFormat(val label: String) {
    SYSTEM("System default"),
    H12("12-hour"),
    H24("24-hour");

    /** Whether to use a 24-hour clock, given the phone's own setting. */
    fun is24Hour(systemIs24Hour: Boolean): Boolean = when (this) {
        SYSTEM -> systemIs24Hour
        H12 -> false
        H24 -> true
    }
}
