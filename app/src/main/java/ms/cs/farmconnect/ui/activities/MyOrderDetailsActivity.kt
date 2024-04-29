package ms.cs.farmconnect.ui.activities

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivityMyOrderDetailsBinding
import ms.cs.farmconnect.models.Order
import ms.cs.farmconnect.ui.adapters.CartItemsListAdapter
import ms.cs.farmconnect.utils.Constants
import ms.cs.farmconnect.utils.show

/**
 * One order of the logged in customer: its items, delivery address and amounts.
 */
class MyOrderDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityMyOrderDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyOrderDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar(
            binding.toolbar.root,
            binding.toolbar.tvToolbarTitle,
            R.string.title_my_order_details
        )

        val order: Order? = intent.getParcelableExtra(Constants.EXTRA_ORDER_DETAILS)
        if (order == null) {
            finish()
            return
        }

        binding.tvOrderDetailsId.text = order.id
        binding.tvOrderDetailsDate.text = Constants.formatDate(order.order_datetime)

        binding.rvMyOrderItemsList.layoutManager = LinearLayoutManager(this@MyOrderDetailsActivity)
        binding.rvMyOrderItemsList.setHasFixedSize(true)
        binding.rvMyOrderItemsList.adapter =
            CartItemsListAdapter(this@MyOrderDetailsActivity, order.items, false)

        binding.addressBlock.show(order.address)
        binding.priceSummary.show(order.sub_total_amount, order.delivery_charge)
    }
}
