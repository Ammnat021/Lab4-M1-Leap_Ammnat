package com.example.lab4_m1__leap_ammnat

import java.time.LocalDate

data class Expense(
    val id: String,          // UUID.randomUUID().toString()
    val amount: Double,
    val currency: String,    // "KHR" or "USD"
    val category: String,    // food, transport, bills, shopping, health, other
    val date: LocalDate,
    val remark: String? = null
)
