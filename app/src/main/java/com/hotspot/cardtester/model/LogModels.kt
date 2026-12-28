package com.hotspot.cardtester.model

/** Result of one request. Mirrors Dart's `enum ResultKind { success, error, warning }`. */
enum class ResultKind { Success, Error, Warning }

/** Type of the HTTP request recorded in the Event Log. */
enum class OperationType { Login, Logout }

/** One row of the live log shown on the connection-settings screen. */
data class LiveLogEntry(
    val cardCode: String,
    val kind: ResultKind,
    /** "200", "401", "TIMEOUT" or "ERR". */
    val httpLabel: String,
    val ms: Int,
    /** HH:mm:ss */
    val time: String,
    val opType: OperationType = OperationType.Login,
)

/** One row of the full Event Log (one row per Login or Logout request). */
data class OperationEntry(
    val id: Int,
    /** Card-prefix group. */
    val group: String,
    /** HH:mm:ss */
    val time: String,
    val kind: ResultKind,
    /** تم الدخول / تم الخروج / فاشلة / مهلة / خطأ اتصال / فشل الخروج / حظر IP */
    val resultLabel: String,
    /** 200 / 401 / 302 / TIMEOUT / ERR */
    val httpCode: String,
    val ms: Int,
    val length: Int = 0,
    val detail: String,
    /** The exact card number used in this request. */
    val card: String,
    val opType: OperationType,
)
