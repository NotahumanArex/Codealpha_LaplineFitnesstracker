package com.arex.lapline.model

/**
 * A single logged activity.
 * [date] is stored as "yyyy-MM-dd" so Firestore range queries (last 7 days) stay simple.
 * No-arg constructor + var properties are required for Firestore's automatic (de)serialization.
 */
data class Entry(
    var id: String = "",
    var date: String = "",
    var timestamp: Long = 0L,
    var type: String = "",
    var duration: Int = 0,
    var calories: Int = 0,
    var steps: Int = 0
)
