package ms.cs.farmconnect.utils

import android.view.View
import ms.cs.farmconnect.databinding.LayoutAddressBlockBinding
import ms.cs.farmconnect.databinding.LayoutPriceSummaryBinding
import ms.cs.farmconnect.models.Address

/**
 * The address block and the price summary are included in several screens (cart, checkout, order
 * details, sold product details). These two functions fill them, so every screen shows them alike.
 */
fun LayoutAddressBlockBinding.show(address: Address) {
    tvAddressBlockName.text = "${address.name} (${address.type})"
    tvAddressBlockDetails.text = "${address.address}, ${address.zip_code}"
    tvAddressBlockMobile.text = address.mobile_number

    if (address.additional_note.isEmpty()) {
        tvAddressBlockNote.visibility = View.GONE
    } else {
        tvAddressBlockNote.visibility = View.VISIBLE
        tvAddressBlockNote.text = address.additional_note
    }
}

fun LayoutPriceSummaryBinding.show(subTotal: Double, deliveryCharge: Double) {
    tvSubTotal.text = Constants.formatAmount(subTotal)
    tvDeliveryCharge.text = Constants.formatAmount(deliveryCharge)
    tvTotalAmount.text = Constants.formatAmount(subTotal + deliveryCharge)
}
