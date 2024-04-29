package ms.cs.farmconnect.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ms.cs.farmconnect.databinding.ItemListLayoutBinding
import ms.cs.farmconnect.utils.GlideLoader

/**
 * What one row of the Orders screen shows. Orders and sold products are both turned into rows, so
 * one adapter serves both tabs.
 */
data class OrderRow(
    val image: String,
    val title: String,
    val subtitle: String
)

/**
 * Lists [OrderRow]s with the row layout of the Products screen (without its delete icon).
 * [onClick] receives the position of the row that was tapped.
 */
class OrdersListAdapter(
    private val context: Context,
    private val list: List<OrderRow>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<OrdersListAdapter.MyViewHolder>() {

    class MyViewHolder(val binding: ItemListLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            ItemListLayoutBinding.inflate(LayoutInflater.from(context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        val binding = holder.binding

        GlideLoader(context).loadProductPicture(model.image, binding.ivItemImage)
        binding.tvItemName.text = model.title
        binding.tvItemPrice.text = model.subtitle
        binding.ibDeleteProduct.visibility = View.GONE

        holder.itemView.setOnClickListener { onClick(holder.adapterPosition) }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
