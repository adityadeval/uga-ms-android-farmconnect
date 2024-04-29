package ms.cs.farmconnect.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ms.cs.farmconnect.models.CartItem
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.webkit.MimeTypeMap

object Constants {
    const val USERS: String = "users"
    const val FARMCONNECT_PREFERENCES: String = "FarmConnectPrefs"
    const val LOGGED_IN_USERNAME: String = "logged_in_username"
    const val EXTRA_USER_DETAILS: String = "extra_user_details"

    const val READ_STORAGE_PERMISSION_CODE = 2

    const val PICK_IMAGE_REQUEST_CODE = 1

    const val FIRST_NAME: String = "firstName"
    const val LAST_NAME: String = "lastName"

    const val MALE: String = "male"
    const val FEMALE: String = "female"

    const val MOBILE: String = "mobile"
    const val GENDER: String = "gender"

    const val IMAGE: String = "image"

    const val USER_PROFILE_IMAGE:String = "User_Profile_Image"

    const val COMPLETE_PROFILE: String = "profileCompleted"

    const val PRODUCT_IMAGE: String = "Product_Image"

    const val PRODUCTS: String = "products"

    const val USER_ID: String = "user_id"

    const val EXTRA_PRODUCT_ID: String = "extra_product_id"

    // Below function would be used by multiple activities. For eg. The UserProfileActivity where the user needs to select a
    // profile image from the gallery. Also the Add Products activity where the user would need to select a product image from the gallery.
    // Adding this function in Constants allows us to easily reuse it in multiple activities.
    // The first parameter for below function is the instance of Activity that is calling this function.
    // It's being used here as, this function contains startActivityForResult() which requires an Activity instance.
    fun showImageChooser(activity: Activity) {
        // Creating an intent with first parameter setting the action to ACTION_PICK
        // which allows a user to pick an item from the device's data storage.
        // The second parameter has been set to URI points to the external content URI
        // for images, which generally refers to all images stored on the user's device in the external storage.

        val galleryIntent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        // The below method is used to start an activity that you expect a result from.
        // The first parameter has been set to the Intent we just created.
        // The second is a request code to identify our specific request.
        // This request code will be returned in onActivityResult() in our activity,
        // where we can then handle the result. This helps to differentiate between multiple different result intents
        // if we have more than one startActivityForResult() call in our activity.
        activity.startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST_CODE)
    }

    fun getFileExtension(activity: Activity, uri: Uri?): String? {
        /*
         * MimeTypeMap: Two-way map that maps MIME-types to file extensions and vice versa.
         *
         * getSingleton(): Get the singleton instance of MimeTypeMap.
         *
         * getExtensionFromMimeType: Return the registered extension for the given MIME type.
         *
         * contentResolver.getType: Return the MIME type of the given content URL.
         */
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(activity.contentResolver.getType(uri!!))
    }

    // Firestore collections and fields of the cart, the addresses and the orders.
    const val CART_ITEMS: String = "cart_items"
    const val ADDRESSES: String = "addresses"
    const val ORDERS: String = "orders"
    const val SOLD_PRODUCTS: String = "sold_products"
    const val CART_QUANTITY: String = "cart_quantity"
    const val STOCK_QUANTITY: String = "stock_quantity"

    // Intent extras.
    const val EXTRA_SELECT_ADDRESS: String = "extra_select_address"
    const val EXTRA_SELECTED_ADDRESS: String = "extra_selected_address"
    const val EXTRA_ADDRESS_DETAILS: String = "extra_address_details"
    const val EXTRA_ORDER_DETAILS: String = "extra_order_details"
    const val EXTRA_SOLD_PRODUCT_DETAILS: String = "extra_sold_product_details"

    // Address types.
    const val HOME: String = "Home"
    const val OFFICE: String = "Office"
    const val OTHER: String = "Other"

    // One flat delivery charge per order.
    const val DELIVERY_CHARGE: Double = 5.0

    /**
     * Sum of price x quantity over the items. An item that is out of stock has quantity 0.
     */
    fun cartSubTotal(items: List<CartItem>): Double {
        var subTotal = 0.0
        for (item in items) {
            subTotal += (item.price.toDoubleOrNull() ?: 0.0) * (item.cart_quantity.toIntOrNull() ?: 0)
        }
        return subTotal
    }

    fun deliveryChargeFor(subTotal: Double): Double {
        return if (subTotal > 0) DELIVERY_CHARGE else 0.0
    }

    fun formatAmount(amount: Double): String {
        return "$" + String.format(Locale.US, "%.2f", amount)
    }

    fun formatDate(timeInMillis: Long): String {
        return SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(timeInMillis))
    }
}
