package ms.cs.farmconnect.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.FragmentOrdersBinding
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.Order
import ms.cs.farmconnect.models.SoldProduct
import ms.cs.farmconnect.ui.activities.MyOrderDetailsActivity
import ms.cs.farmconnect.ui.activities.SoldProductDetailsActivity
import ms.cs.farmconnect.ui.adapters.OrderRow
import ms.cs.farmconnect.ui.adapters.OrdersListAdapter
import ms.cs.farmconnect.utils.Constants

/**
 * The Orders screen has two tabs:
 *  - "My orders": what the logged in user has bought (the customer's view),
 *  - "Sold products": what customers have bought from the logged in user (the farmer's view).
 */
class OrdersFragment : BaseFragment() {

    private var _binding: FragmentOrdersBinding? = null

    // This property is only valid between onCreateView and onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)

        binding.tlOrders.addTab(binding.tlOrders.newTab().setText(R.string.tab_my_orders))
        binding.tlOrders.addTab(binding.tlOrders.newTab().setText(R.string.tab_sold_products))

        // Added after the tabs, so that adding them does not already trigger a load.
        binding.tlOrders.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                loadSelectedTab()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}

            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadSelectedTab()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun loadSelectedTab() {
        showProgressDialog(resources.getString(R.string.please_wait))

        if (binding.tlOrders.selectedTabPosition == TAB_MY_ORDERS) {
            FirestoreClass().getMyOrdersList(this@OrdersFragment)
        } else {
            FirestoreClass().getSoldProductsList(this@OrdersFragment)
        }
    }

    fun successMyOrdersList(ordersList: ArrayList<Order>) {
        hideProgressDialog()

        val rows = ordersList.map { order ->
            OrderRow(
                order.image,
                order.title,
                "${Constants.formatAmount(order.total_amount)}  |  ${Constants.formatDate(order.order_datetime)}"
            )
        }

        showRows(rows, R.string.no_orders_found) { position ->
            val intent = Intent(activity, MyOrderDetailsActivity::class.java)
            intent.putExtra(Constants.EXTRA_ORDER_DETAILS, ordersList[position])
            startActivity(intent)
        }
    }

    fun successSoldProductsList(soldProductsList: ArrayList<SoldProduct>) {
        hideProgressDialog()

        val rows = soldProductsList.map { soldProduct ->
            OrderRow(
                soldProduct.image,
                "${soldProduct.title} x ${soldProduct.sold_quantity}",
                "${Constants.formatAmount(soldProduct.total_amount)}  |  ${Constants.formatDate(soldProduct.order_datetime)}"
            )
        }

        showRows(rows, R.string.no_sold_products_found) { position ->
            val intent = Intent(activity, SoldProductDetailsActivity::class.java)
            intent.putExtra(Constants.EXTRA_SOLD_PRODUCT_DETAILS, soldProductsList[position])
            startActivity(intent)
        }
    }

    private fun showRows(rows: List<OrderRow>, emptyMessage: Int, onClick: (Int) -> Unit) {
        // The answer from Firestore can arrive after the user has left this screen.
        if (_binding == null) {
            return
        }

        if (rows.isEmpty()) {
            binding.rvOrders.visibility = View.GONE
            binding.tvNoOrdersFound.visibility = View.VISIBLE
            binding.tvNoOrdersFound.setText(emptyMessage)
            return
        }

        binding.rvOrders.visibility = View.VISIBLE
        binding.tvNoOrdersFound.visibility = View.GONE

        binding.rvOrders.layoutManager = LinearLayoutManager(activity)
        binding.rvOrders.setHasFixedSize(true)
        binding.rvOrders.adapter = OrdersListAdapter(requireActivity(), rows, onClick)
    }

    companion object {
        private const val TAB_MY_ORDERS = 0
    }
}
