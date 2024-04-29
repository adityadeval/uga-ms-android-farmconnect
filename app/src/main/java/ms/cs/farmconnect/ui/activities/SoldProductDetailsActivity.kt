package ms.cs.farmconnect.ui.activities

import android.os.Bundle
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivitySoldProductDetailsBinding
import ms.cs.farmconnect.models.SoldProduct
import ms.cs.farmconnect.utils.Constants
import ms.cs.farmconnect.utils.GlideLoader
import ms.cs.farmconnect.utils.show

/**
 * One sale of the logged in farmer: the product, the quantity sold, where to deliver it and the amount.
 */
class SoldProductDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivitySoldProductDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySoldProductDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar(
            binding.toolbar.root,
            binding.toolbar.tvToolbarTitle,
            R.string.title_sold_product_details
        )

        val soldProduct: SoldProduct? = intent.getParcelableExtra(Constants.EXTRA_SOLD_PRODUCT_DETAILS)
        if (soldProduct == null) {
            finish()
            return
        }

        binding.tvSoldProductOrderId.text = soldProduct.order_id
        binding.tvSoldProductOrderDate.text = Constants.formatDate(soldProduct.order_datetime)

        GlideLoader(this@SoldProductDetailsActivity)
            .loadProductPicture(soldProduct.image, binding.ivSoldProductImage)
        binding.tvSoldProductTitle.text = soldProduct.title
        binding.tvSoldProductPrice.text = "$${soldProduct.price}"
        binding.tvSoldProductQuantity.text = resources.getString(
            R.string.lbl_quantity_value,
            soldProduct.sold_quantity.toIntOrNull() ?: 0
        )

        binding.addressBlock.show(soldProduct.address)
        binding.tvSoldProductTotalAmount.text = Constants.formatAmount(soldProduct.total_amount)
    }
}
