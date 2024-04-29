package ms.cs.farmconnect.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * One line of an order, stored for the farmer who sold it. [user_id] is the farmer, so a farmer
 * can list their sales with a single query, even when an order holds products of several farmers.
 */
@Parcelize
data class SoldProduct(
    val user_id: String = "",
    val buyer_id: String = "",
    val product_id: String = "",
    val title: String = "",
    val price: String = "",
    val sold_quantity: String = "",
    val image: String = "",
    val order_id: String = "",
    val order_datetime: Long = 0L,
    val total_amount: Double = 0.0,
    val address: Address = Address(),
    var id: String = "",
) : Parcelable
