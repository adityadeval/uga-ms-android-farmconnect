package ms.cs.farmconnect.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A delivery address of a user. A user can store several addresses and picks one at checkout.
 */
@Parcelize
data class Address(
    val user_id: String = "",
    val name: String = "",
    val mobile_number: String = "",
    val address: String = "",
    val zip_code: String = "",
    val additional_note: String = "",
    val type: String = "",
    var id: String = "",
) : Parcelable
