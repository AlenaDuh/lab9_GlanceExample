package com.example.glanceexample.glance

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.glanceexample.R
import java.util.Locale

class StockAppWidget : GlanceAppWidget() {

    companion object {
        private val smallMode = DpSize(100.dp, 80.dp)
        private val mediumMode = DpSize(120.dp, 120.dp)
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(smallMode, mediumMode)
    )

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent {
            GlanceTheme {
                GlanceContent()
            }
        }
    }

    @Composable
    fun GlanceContent() {

        val quote by PriceDataRepo.currentPrice.collectAsState()

        val size = LocalSize.current

        if (
            size.width >= mediumMode.width &&
            size.height >= mediumMode.height
        ) {
            Medium(quote)
        } else {
            Small(quote)
        }
    }

    @Composable
    private fun StockDisplay(quote: StockQuote) {

        val color = if (quote.change >= 0) {
            GlanceTheme.colors.primary
        } else {
            GlanceTheme.colors.error
        }

        val textStyle = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = PriceDataRepo.ticker,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GlanceTheme.colors.onBackground
            )
        )

        Text(
            text = String.format(
                Locale.getDefault(),
                "%.2f",
                quote.price
            ),
            style = textStyle
        )

        Text(
            text = "${quote.change} %",
            style = textStyle
        )
    }

    @Composable
    private fun Small(quote: StockQuote) {

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .clickable(actionRunCallback<RefreshPriceAction>())
                .padding(4.dp)
        ) {
            StockDisplay(quote)
        }
    }

    @Composable
    private fun Medium(quote: StockQuote) {

        Column(
            horizontalAlignment =
                Alignment.Horizontal.CenterHorizontally,

            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .cornerRadius(R.dimen.widget_corner_radius)
                .clickable(actionRunCallback<RefreshPriceAction>())
                .padding(4.dp)
        ) {
            StockDisplay(quote)

            if (quote.change != 0) {
                Image(
                    provider = ImageProvider(
                        if (quote.change > 0) {
                            R.drawable.up_arrow
                        } else {
                            R.drawable.down_arrow
                        }
                    ),
                    contentDescription =
                        if (quote.change > 0) {
                            "Price increased"
                        } else {
                            "Price decreased"
                        },
                    modifier = GlanceModifier
                        .padding(4.dp)
                        .size(42.dp)
                )
            }
        }
    }
}

class RefreshPriceAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        PriceDataRepo.update()

        StockAppWidget().updateAll(context)

        StockAppWidgetReceiver.startUpdates(context)
    }
}