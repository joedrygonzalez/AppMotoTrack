package iticbcn.appmototrack.models

/**
 * Data Class per als recordatoris.
 */
data class Reminder(
    val id: String = System.currentTimeMillis().toString(),
    val subject: String,
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val motorcycle: String = "",
    val category: String = "General"
) {
    val title: String get() = subject
}
