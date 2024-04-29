package ms.cs.farmconnect.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivityCartListBinding
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.CartItem
import ms.cs.farmconnect.ui.adapters.CartItemsListAdapter
import ms.cs.farmconnect.utils.Constants
import ms.cs.farmconnect.utils.show

/**
 * The cart of the logged in customer: change a quantity, remove an item, see the amounts, check out.
 */
class CartListActivity : BaseActivity(), CartItemsListAdapter.CartItemListener {

    private lateinit var binding: ActivityCartListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar(binding.toolbar.root, binding.toolbar.tvToolbarTitle, R.string.title_cart)

        binding.btnCheckout.setOnClickListener {
            // The customer first picks a delivery address; the address list then opens the checkout.
            val intent = Intent(this@CartListActivity, AddressListActivity::class.java)
            intent.putExtra(Constants.EXTRA_SELECT_ADDRESS, true)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        getCartItemsList()
    }

    private fun getCartItemsList() {
        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().getCartList(this@CartListActivity)
    }

    fun successCartItemsList(cartList: ArrayList<CartItem>) {
        hideProgressDialog()

        if (cartList.isEmpty()) {
            binding.rvCartItemsList.visibility = View.GONE
            binding.llCheckout.visibility = View.GONE
            binding.tvNoCartItemFound.visibility = View.VISIBLE
            return
        }

        binding.rvCartItemsList.visibility = View.VISIBLE
        binding.llCheckout.visibility = View.VISIBLE
        binding.tvNoCartItemFound.visibility = View.GONE

        binding.rvCartItemsList.layoutManager = LinearLayoutManager(this@CartListActivity)
        binding.rvCartItemsList.setHasFixedSize(true)
        binding.rvCartItemsList.adapter =
            CartItemsListAdapter(this@CartListActivity, cartList, true, this@CartListActivity)

        // Items that are out of stock have quantity 0, so they add nothing to the amounts.
        val subTotal = Constants.cartSubTotal(cartList)
        binding.priceSummary.show(subTotal, Constants.deliveryChargeFor(subTotal))

        binding.btnCheckout.isEnabled = subTotal > 0
        binding.btnCheckout.alpha = if (subTotal > 0) 1f else 0.5f
    }

    override fun onIncreaseQuantity(cartItem: CartItem) {
        val quantity = cartItem.cart_quantity.toIntOrNull() ?: 0
        val stock = cartItem.stock_quantity.toIntOrNull() ?: 0

        if (quantity >= stock) {
            showCustomSnackBar(
                resources.getString(R.string.msg_for_available_stock, cartItem.stock_quantity),
                true
            )
        } else {
            showProgressDialog(resources.getString(R.string.please_wait))
            FirestoreClass().updateCartItemQuantity(this@CartListActivity, cartItem.id, quantity + 1)
        }
    }

    override fun onDecreaseQuantity(cartItem: CartItem) {
        val quantity = cartItem.cart_quantity.toIntOrNull() ?: 0

        if (quantity <= 1) {
            onRemoveItem(cartItem)
        } else {
            showProgressDialog(resources.getString(R.string.please_wait))
            FirestoreClass().updateCartItemQuantity(this@CartListActivity, cartItem.id, quantity - 1)
        }
    }

    override fun onRemoveItem(cartItem: CartItem) {
        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().removeCartItem(this@CartListActivity, cartItem.id)
    }

    fun cartItemUpdateSuccess() {
        hideProgressDialog()
        getCartItemsList()
    }

    fun cartItemRemoveSuccess() {
        hideProgressDialog()
        Toast.makeText(
            this@CartListActivity,
            resources.getString(R.string.msg_item_removed_successfully),
            Toast.LENGTH_SHORT
        ).show()
        getCartItemsList()
    }
}
