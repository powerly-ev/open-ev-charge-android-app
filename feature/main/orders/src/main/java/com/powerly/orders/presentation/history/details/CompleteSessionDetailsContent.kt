package com.powerly.orders.presentation.history.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.powerly.core.domain.model.location.MyAddress
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.model.powerly.Price
import com.powerly.core.domain.model.powerly.Session
import com.powerly.core.domain.util.DateStyle
import com.powerly.resources.Res
import com.powerly.resources.balance
import com.powerly.resources.close
import com.powerly.resources.ic_payment_balance
import com.powerly.resources.location
import com.powerly.resources.location_delivery_address
import com.powerly.resources.order_Id
import com.powerly.resources.order_selected_product
import com.powerly.resources.order_total
import com.powerly.resources.sessions_active
import com.powerly.resources.sessions_booking_id
import com.powerly.resources.sessions_completed
import com.powerly.resources.sessions_scheduled
import com.powerly.resources.station_unit_price_per_kwh_total
import com.powerly.resources.station_unit_price_per_minute_total
import com.powerly.resources.time_h
import com.powerly.resources.time_m
import com.powerly.resources.time_s
import com.powerly.ui.components.ButtonSmall
import com.powerly.ui.containers.LayoutDirectionAny
import com.powerly.ui.containers.LayoutDirectionLtr
import com.powerly.ui.containers.MyRow
import com.powerly.ui.extensions.isArabic
import com.powerly.ui.screen.MyScreen
import com.powerly.ui.theme.AppTheme
import com.powerly.ui.theme.MyColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val TAG = "CompleteSessionDetailsScreen"

@Preview
@Composable
internal fun CompleteSessionDetailsPreview() {
    val session = Session(
        id = "4685",
        deliveryAt = "2023-10-23 10:59:12",
        chargePoint = PowerSource(
            "123",
            address = MyAddress("Egypt, Cairo"),
            price = 2.5,
            priceUnit = "minutes"
        ),
        prices = listOf(
            Price(price = 10.0),
            Price(price = 20.0),
            Price(price = 30.0)
        ),
        price = 1.5,
        quantityRequested = "FULL",
        quantity = "75.1",
        status = 2,
        currency = "SAR"
    )
    AppTheme {
        CompleteSessionDetailsContent(
            session = session,
            onClose = {}
        )
    }
}


@Composable
internal fun CompleteSessionDetailsContent(
    session: Session,
    onClose: () -> Unit
) {
    MyScreen(
        header = { SectionHeader(session, onClose) },
        background = MyColors.white,
        modifier = Modifier.padding(16.dp)
    ) {
        SectionAddress(session.chargePointAddress)
        HorizontalDivider()
        SectionPayment()
        HorizontalDivider()
        SectionSessionDetails(session)
    }
}

@Composable
private fun SectionHeader(
    session: Session,
    onClose: () -> Unit
) {

    val title = if (session.isScheduled) Res.string.sessions_booking_id else Res.string.order_Id

    val status = when (session.status) {
        1 -> Res.string.sessions_scheduled
        2 -> Res.string.sessions_completed
        else -> Res.string.sessions_active
    }

    val sessionDate = remember {
        if (session.isScheduled) session.reservedAt(DateStyle.DATE)
        else session.deliveredAt(DateStyle.DATE)
    }
    val sessionTime = remember {
        if (session.isScheduled) session.reservedAt(DateStyle.TIME)
        else session.deliveredAt(DateStyle.TIME)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MyColors.viewColor)
            .padding(16.dp)
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.clickable { onClose() },
            painter = painterResource(Res.drawable.close),
            contentDescription = "",
            tint = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = session.id,
                    style = MaterialTheme.typography.titleSmall,
                    color = MyColors.subColor
                )
            }

            MyRow {
                ButtonSmall(
                    text = stringResource(status),
                    background = MaterialTheme.colorScheme.tertiary,
                    height = 24.dp,
                    modifier = Modifier.wrapContentWidth()
                )

                ButtonSmall(
                    text = sessionDate,
                    color = MyColors.subColor,
                    background = Color.White,
                    border = BorderStroke(width = 1.dp, color = MyColors.borderColor),
                    height = 24.dp,
                    modifier = Modifier.wrapContentWidth()
                )

                ButtonSmall(
                    text = sessionTime,
                    background = Color.White,
                    color = MyColors.subColor,
                    border = BorderStroke(width = 1.dp, color = MyColors.borderColor),
                    height = 24.dp,
                    modifier = Modifier.wrapContentWidth()
                )
            }
        }
    }
}


@Composable
private fun SectionSessionDetails(session: Session) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        ItemSessionDetails(
            title = Res.string.order_selected_product,
            value = stringResource(
                if (session.isTimedSession) Res.string.station_unit_price_per_minute_total
                else Res.string.station_unit_price_per_kwh_total,
                unitPrice(session),
                session.currency,
                session.formatedQuantity(
                    h = stringResource(Res.string.time_h),
                    m = stringResource(Res.string.time_m),
                    s = stringResource(Res.string.time_s),
                )
            )
        )
        ItemSessionDetails(
            title = Res.string.order_total,
            value1 = session.price,
            value2 = session.currency,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SectionPayment() {
    MyRow(
        spacing = 8.dp,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ), modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_payment_balance),
                contentDescription = "",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(4.dp)
                    .size(32.dp)
            )
        }

        Text(
            text = stringResource(Res.string.balance),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun ItemSessionDetails(
    title: StringResource,
    value: Any
) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.tertiary
        )
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(title),
                style = style
            )
            Spacer(modifier = Modifier.weight(1f))
            LayoutDirectionAny {
                Text(text = value.toString(), style = style)
            }
        }
        HorizontalDivider(color = MyColors.dividerColor)
    }
}

@Composable
private fun ItemSessionDetails(
    title: StringResource,
    value1: Any,
    value2: Any,
    style: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        color = MaterialTheme.colorScheme.tertiary
    )
) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(title),
                style = style
            )
            Spacer(modifier = Modifier.weight(1f))
            LayoutDirectionLtr {
                MyRow(spacing = 4.dp) {
                    Text(text = value1.toString(), style = style)
                    Text(text = value2.toString(), style = style)
                }
            }
        }
        HorizontalDivider(color = MyColors.dividerColor)
    }
}

@Composable
fun SectionAddress(address: String) {
    Column(Modifier.fillMaxWidth()) {
        MyRow(spacing = 4.dp) {
            Icon(
                painter = painterResource(Res.drawable.location),
                contentDescription = "",
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = stringResource(Res.string.location_delivery_address),
                style = MaterialTheme.typography.titleSmall
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = address,
            modifier = Modifier.padding(start = 28.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
private fun unitPrice(session: Session): String {
    val prices = session.prices.orEmpty()
    val pre = if (isArabic()) "‎" else ""

    val unitPriceRange: String = if (prices.size == 1) {
        prices.first().price.toString()
    } else if (prices.size > 1) {
        val minPrice = prices.minBy { it.price }.price
        val maxPrice = prices.maxBy { it.price }.price
        "$minPrice-$maxPrice"
    } else {
        session.unitPrice.toString()
    }
    return "$pre$unitPriceRange"
}
