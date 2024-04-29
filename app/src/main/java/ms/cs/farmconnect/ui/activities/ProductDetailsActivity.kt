package ms.cs.farmconnect.ui.activities

import android.content.Intent
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import ms.cs.farmconnect.models.CartItem
import ms.cs.farmconnect.utils.FCButton
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.widget.Toolbar
import ms.cs.farmconnect.R
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.Product
import ms.cs.farmconnect.utils.Constants
import ms.cs.farmconnect.utils.FCTextView
import ms.cs.farmconnect.utils.FCTextViewBold
import ms.cs.farmconnect.utils.GlideLoader

class ProductDetailsActivity : BaseActivity() {

    private lateinit var toolbar_product_details_activity : Toolbar
    private var mProductId: String = ""
    private lateinit var tv_product_details_title : FCTextViewBold
    private lateinit var iv_product_detail_image : ImageView
    private lateinit var tv_product_details_price : FCTextView
    private lateinit var tv_product_details_description : FCTextView
    private lateinit var tv_product_details_available_quantity : FCTextView

    // The product on this screen, and the quantity the customer has chosen for the cart.
    private lateinit var mProductDetails: Product
    private var mSelectedQuantity: Int = 1

    private lateinit var ll_product_details_actions : LinearLayout
    private lateinit var ll_product_details_select_quantity : LinearLayout
    private lateinit var tv_selected_quantity : FCTextViewBold
    private lateinit var btn_add_to_cart : FCButton
    private lateinit var btn_go_to_cart : FCButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        toolbar_product_details_activity = findViewById(R.id.toolbar_product_details_activity)
        tv_product_details_title = findViewById(R.id.tv_product_details_title )
        iv_product_detail_image = findViewById(R.id.iv_product_detail_image)
        tv_product_details_price = findViewById(R.id.tv_product_details_price)
        tv_product_details_description = findViewById(R.id.tv_product_details_description)
        tv_product_details_available_quantity = findViewById(R.id.tv_product_details_available_quantity)

        ll_product_details_actions = findViewById(R.id.ll_product_details_actions)
        ll_product_details_select_quantity = findViewById(R.id.ll_product_details_select_quantity)
        tv_selected_quantity = findViewById(R.id.tv_selected_quantity)
        btn_add_to_cart = findViewById(R.id.btn_add_to_cart)
        btn_go_to_cart = findViewById(R.id.btn_go_to_cart)

        findViewById<View>(R.id.tv_quantity_minus).setOnClickListener { changeSelectedQuantity(-1) }
        findViewById<View>(R.id.tv_quantity_plus).setOnClickListener { changeSelectedQuantity(1) }
        btn_add_to_cart.setOnClickListener { addToCart() }
        btn_go_to_cart.setOnClickListener {
            startActivity(Intent(this@ProductDetailsActivity, CartListActivity::class.java))
        }

        setupActionBar()

        if (intent.hasExtra(Constants.EXTRA_PRODUCT_ID)) {
            mProductId =
                intent.getStringExtra(Constants.EXTRA_PRODUCT_ID)!!
            Log.i("Product Id", mProductId)
        }

        getProductDetails()
    }

    private fun setupActionBar() {

        setSupportActionBar(toolbar_product_details_activity)

        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_white_color_back_24dp)
        }

        toolbar_product_details_activity.setNavigationOnClickListener { onBackPressed() }
    }

    private fun getProductDetails() {

        // Show the product dialog
        showProgressDialog(resources.getString(R.string.please_wait))

        // Call the function of FirestoreClass to get the product details.
        FirestoreClass().getProductDetails(this@ProductDetailsActivity, mProductId)
    }

    // This function is responsible for actually displaying a product's details on the screen.
    // It would be called from inside the Firestore class's getProductDetails() method, when data of
    // a product would have been successfully retrieved from Firestore DB.
    fun productDetailsSuccess(product: Product) {

        // Hide Progress dialog.
        hideProgressDialog()

        // Populate the product details in the UI.
        GlideLoader(this@ProductDetailsActivity).loadProductPicture(
            product.image,
            iv_product_detail_image
        )

        tv_product_details_title.text = product.title
        tv_product_details_price.text = "$${product.price}"
        tv_product_details_description.text = product.description
        tv_product_details_available_quantity.text = product.stock_quantity

        mProductDetails = product
        mProductDetails.product_id = mProductId

        val stock = product.stock_quantity.toIntOrNull() ?: 0
        mSelectedQuantity = mSelectedQuantity.coerceIn(1, maxOf(stock, 1))
        tv_selected_quantity.text = mSelectedQuantity.toString()

        when {
            // A farmer looking at their own product cannot buy it.
            product.user_id == FirestoreClass().getCurrentUserID() -> {
                ll_product_details_actions.visibility = View.GONE
            }

            stock <= 0 -> {
                ll_product_details_actions.visibility = View.GONE
                tv_product_details_available_quantity.text =
                    resources.getString(R.string.lbl_out_of_stock)
                tv_product_details_available_quantity.setTextColor(
                    ContextCompat.getColor(this@ProductDetailsActivity, R.color.colorSnackBarError)
                )
            }

            else -> {
                // The buttons appear once it is known whether the product is already in the cart.
                FirestoreClass().checkIfItemExistsInCart(this@ProductDetailsActivity, mProductId)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Coming back from the cart: the stock or the cart may have changed in the meantime.
        if (::mProductDetails.isInitialized) {
            getProductDetails()
        }
    }

    fun cartCheckSuccess(inCart: Boolean) {
        ll_product_details_actions.visibility = View.VISIBLE

        if (inCart) {
            ll_product_details_select_quantity.visibility = View.GONE
            btn_add_to_cart.visibility = View.GONE
            btn_go_to_cart.visibility = View.VISIBLE
        } else {
            ll_product_details_select_quantity.visibility = View.VISIBLE
            btn_add_to_cart.visibility = View.VISIBLE
            btn_go_to_cart.visibility = View.GONE
        }
    }

    private fun changeSelectedQuantity(change: Int) {
        val stock = mProductDetails.stock_quantity.toIntOrNull() ?: 0

        if (mSelectedQuantity + change > stock) {
            showCustomSnackBar(
                resources.getString(R.string.msg_for_available_stock, mProductDetails.stock_quantity),
                true
            )
            return
        }

        mSelectedQuantity = maxOf(1, mSelectedQuantity + change)
        tv_selected_quantity.text = mSelectedQuantity.toString()
    }

    private fun addToCart() {
        val cartItem = CartItem(
            user_id = FirestoreClass().getCurrentUserID(),
            product_owner_id = mProductDetails.user_id,
            product_id = mProductId,
            title = mProductDetails.title,
            price = mProductDetails.price,
            image = mProductDetails.image,
            cart_quantity = mSelectedQuantity.toString(),
            stock_quantity = mProductDetails.stock_quantity
        )

        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().addCartItem(this@ProductDetailsActivity, cartItem)
    }

    fun addToCartSuccess() {
        hideProgressDialog()

        Toast.makeText(
            this@ProductDetailsActivity,
            resources.getString(R.string.msg_item_added_to_cart),
            Toast.LENGTH_SHORT
        ).show()

        cartCheckSuccess(true)
    }
}