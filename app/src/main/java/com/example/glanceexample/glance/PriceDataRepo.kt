package com.example.glanceexample.glance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class StockQuote(
    val price: Float,
    val change: Int
)

object PriceDataRepo {

    val ticker = "GOOGL"

    private val _currentPrice = MutableStateFlow(
        StockQuote(price = 25f, change = 0)
    )

    val currentPrice = _currentPrice.asStateFlow()

    @Synchronized
    fun update() {
        val previousPrice = _currentPrice.value.price

        val newPrice =
            Random.nextInt(20, 35) + Random.nextFloat()

        val change =
            ((newPrice - previousPrice) / previousPrice * 100).toInt()

        _currentPrice.value = StockQuote(
            price = newPrice,
            change = change
        )
    }
}