package ms.cs.farmconnect.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivityCheckoutBinding
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.Address
import ms.cs.farmconnect.models.CartItem
import ms.cs.farmconnect.models.Order
import ms.cs.farmconnect.ui.adapters.CartItemsListAdapter
import ms.cs.farmconnect.utils.Constants
import ms.cs.farmconnect.utils.show

/**
 * The last step before an order: the items, the chosen delivery address, the payment mode and the
 * amounts. "Place order" writes the order.
 */
class CheckoutActivity : BaseActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private var mAddressDetails: Address? = null
    private var mCartItemsList: ArrayList<CartItem> = ArrayList()
    private var mSubTotal: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar(binding.toolbar.root, binding.toolbar.tvToolbarTitle, R.string.title_checkout)

        if (intent.hasExtra(Constants.EXTRA_SELECTED_ADDRESS)) {
            mAddressDetails = intent.getParcelableExtra(Constants.EXTRA_SELECTED_ADDRESS)
        }
        mAddressDetails?.let { binding.addressBlock.show(it) }

        binding.btnPlaceOrder.setOnClickListener { placeAnOrder() }

        getCartItemsList()
    }

    private fun getCartItemsList() {
        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().getCartList(this@CheckoutActivity)
    }

    fun successCartItemsList(cartList: ArrayList<CartItem>) {
        hideProgressDialog()

        // An item whose product has run out of stock comes back with quantity 0 and is left out.
        mCartItemsList = ArrayList(cartList.filter { (it.cart_quantity.toIntOrNull() ?: 0) > 0 })

        if (mCartItemsList.isEmpty()) {
            Toast.makeText(
                this@CheckoutActivity,
                resources.getString(R.string.no_cart_item_found),
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        binding.rvCartListItems.layoutManager = LinearLayoutManager(this@CheckoutActivity)
        binding.rvCartListItems.setHasFixedSize(true)
        binding.rvCartListItems.adapter =
            CartItemsListAdapter(this@CheckoutActivity, mCartItemsList, false)

        mSubTotal = Constants.cartSubTotal(mCartItemsList)
        binding.priceSummary.show(mSubTotal, Constants.deliveryChargeFor(mSubTotal))
    }

    private fun placeAnOrder() {
        val address = mAddressDetails ?: return
        if (mCartItemsList.isEmpty()) {
            return
        }

        showProgressDialog(resources.getString(R.string.please_wait))

        val firstItem = mCartItemsList[0]
        val title = if (mCartItemsList.size == 1) {
            firstItem.title
        } else {
            resources.getString(
                R.string.order_title_more_items,
                firstItem.title,
                mCartItemsList.size - 1
            )
        }
        val deliveryCharge = Constants.deliveryChargeFor(mSubTotal)

        val order = Order(
            user_id = FirestoreClass().getCurrentUserID(),
            items = mCartItemsList,
            address = address,
            title = title,
            image = firstItem.image,
            sub_total_amount = mSubTotal,
            delivery_charge = deliveryCharge,
            total_amount = mSubTotal + deliveryCharge,
            order_datetime = System.currentTimeMillis()
        )

        FirestoreClass().placeOrder(this@CheckoutActivity, order)
    }

    fun orderPlacedSuccess() {
        hideProgressDialog()

        Toast.makeText(
            this@CheckoutActivity,
            resources.getString(R.string.msg_order_placed_successfully),
            Toast.LENGTH_SHORT
        ).show()

        // Back to the dashboard; the cart, address and checkout screens are removed from the stack.
        val intent = Intent(this@CheckoutActivity, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    /**
     * @param outOfStockProduct title of the product that had too little stock left, or null when
     * the order failed for another reason (for example no connection).
     */
    fun orderPlaceFailure(outOfStockProduct: String?) {
        hideProgressDialog()

        if (outOfStockProduct != null) {
            showCustomSnackBar(
                resources.getString(R.string.err_msg_not_enough_stock, outOfStockProduct),
                true
            )
            // Show the cart again with the stock as it is now.
            getCartItemsList()
        } else {
            showCustomSnackBar(resources.getString(R.string.err_msg_order_failed), true)
        }
    }
}
