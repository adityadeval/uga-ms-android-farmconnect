package ms.cs.farmconnect.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * An order placed by a customer. It keeps its own copy of the items and of the delivery address,
 * so a later change to a product, the cart or the address does not change a placed order.
 */
@Parcelize
data class Order(
    val user_id: String = "",
    val items: ArrayList<CartItem> = ArrayList(),
    val address: Address = Address(),
    val title: String = "",
    val image: String = "",
    val sub_total_amount: Double = 0.0,
    val delivery_charge: Double = 0.0,
    val total_amount: Double = 0.0,
    val order_datetime: Long = 0L,
    var id: String = "",
) : Parcelable
