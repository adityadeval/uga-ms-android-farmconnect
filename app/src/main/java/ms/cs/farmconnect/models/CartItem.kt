package ms.cs.farmconnect.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * One product in a customer's cart. The title, price and image are copied from the product so that
 * the cart and the order built from it can be shown without loading every product again.
 */
@Parcelize
data class CartItem(
    val user_id: String = "",
    val product_owner_id: String = "",
    val product_id: String = "",
    val title: String = "",
    val price: String = "",
    val image: String = "",
    var cart_quantity: String = "",
    var stock_quantity: String = "",
    var id: String = "",
) : Parcelable
