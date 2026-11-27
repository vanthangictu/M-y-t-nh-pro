package com.example.calculator

import java.util.Currency
import java.util.Locale

// Tên quốc gia tiếng Việt theo mã tiền tệ (dùng để tìm kiếm)
val COUNTRY_NAMES: Map<String, String> = mapOf(
    "USD" to "Hoa Kỳ", "VND" to "Việt Nam", "EUR" to "Liên minh châu Âu",
    "GBP" to "Vương quốc Anh", "JPY" to "Nhật Bản", "CNY" to "Trung Quốc",
    "KRW" to "Hàn Quốc", "THB" to "Thái Lan", "SGD" to "Singapore",
    "AUD" to "Úc", "CAD" to "Canada", "HKD" to "Hồng Kông", "MYR" to "Malaysia",
    "IDR" to "Indonesia", "INR" to "Ấn Độ", "PHP" to "Philippines",
    "TWD" to "Đài Loan", "CHF" to "Thụy Sĩ", "RUB" to "Nga", "BRL" to "Brazil",
    "NZD" to "New Zealand", "SEK" to "Thụy Điển", "NOK" to "Na Uy",
    "DKK" to "Đan Mạch", "MXN" to "Mexico", "ZAR" to "Nam Phi",
    "AED" to "Các Tiểu vương quốc Ả Rập Thống nhất", "SAR" to "Ả Rập Xê Út",
    "TRY" to "Thổ Nhĩ Kỳ", "PLN" to "Ba Lan", "KHR" to "Campuchia",
    "LAK" to "Lào", "MMK" to "Myanmar", "KWD" to "Kuwait", "QAR" to "Qatar",
    "EGP" to "Ai Cập", "ILS" to "Israel", "CZK" to "Cộng hòa Séc",
    "HUF" to "Hungary", "CLP" to "Chile", "ARS" to "Argentina", "COP" to "Colombia",
    "PEN" to "Peru", "NGN" to "Nigeria", "KES" to "Kenya", "PKR" to "Pakistan",
    "BDT" to "Bangladesh", "LKR" to "Sri Lanka", "NPR" to "Nepal", "MNT" to "Mông Cổ",
    "KZT" to "Kazakhstan", "UAH" to "Ukraine", "RON" to "Romania", "ISK" to "Iceland"
)

fun countryName(code: String): String =
    COUNTRY_NAMES[code]
        ?: runCatching { Currency.getInstance(code).getDisplayName(Locale("vi", "VN")) }
            .getOrDefault(code)

// Tìm theo mã tiền tệ, tên tiền tệ hoặc tên quốc gia
fun currencyMatches(code: String, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    return code.lowercase().contains(q) ||
        countryName(code).lowercase().contains(q) ||
        currencyName(code).lowercase().contains(q)
}
