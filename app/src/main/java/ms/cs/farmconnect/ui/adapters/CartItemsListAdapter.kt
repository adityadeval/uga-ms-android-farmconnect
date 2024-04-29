package ms.cs.farmconnect.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ItemCartLayoutBinding
import ms.cs.farmconnect.models.CartItem
import ms.cs.farmconnect.utils.GlideLoader

/**
 * Shows cart items. With [editable] true (the cart) every row has the quantity buttons and the
 * remove icon; with false (checkout, order details) a row only states its quantity.
 */
class CartItemsListAdapter(
    private val context: Context,
    private val list: ArrayList<CartItem>,
    private val editable: Boolean,
    private val listener: CartItemListener? = null
) : RecyclerView.Adapter<CartItemsListAdapter.MyViewHolder>() {

    interface CartItemListener {
        fun onIncreaseQuantity(cartItem: CartItem)
        fun onDecreaseQuantity(cartItem: CartItem)
        fun onRemoveItem(cartItem: CartItem)
    }

    class MyViewHolder(val binding: ItemCartLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            ItemCartLayoutBinding.inflate(LayoutInflater.from(context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        val binding = holder.binding
        val quantity = model.cart_quantity.toIntOrNull() ?: 0

        GlideLoader(context).loadProductPicture(model.image, binding.ivCartItemImage)
        binding.tvCartItemTitle.text = model.title
        binding.tvCartItemPrice.text = "$${model.price}"
        binding.tvCartQuantity.text = model.cart_quantity

        // A row is reused while scrolling, so every view gets its state on every bind.
        val outOfStock = editable && quantity == 0
        binding.llCartQuantityControls.visibility =
            if (editable && !outOfStock) View.VISIBLE else View.GONE
        binding.ibDeleteCartItem.visibility = if (editable) View.VISIBLE else View.GONE
        binding.tvCartItemStatus.visibility = if (editable && !outOfStock) View.GONE else View.VISIBLE

        if (outOfStock) {
            binding.tvCartItemStatus.text = context.resources.getString(R.string.lbl_out_of_stock)
            binding.tvCartItemStatus.setTextColor(
                ContextCompat.getColor(context, R.color.colorSnackBarError)
            )
        } else {
            binding.tvCartItemStatus.text =
                context.resources.getString(R.string.lbl_quantity_value, quantity)
            binding.tvCartItemStatus.setTextColor(
                ContextCompat.getColor(context, R.color.colorSecondaryText)
            )
        }

        binding.tvCartQuantityPlus.setOnClickListener { listener?.onIncreaseQuantity(model) }
        binding.tvCartQuantityMinus.setOnClickListener { listener?.onDecreaseQuantity(model) }
        binding.ibDeleteCartItem.setOnClickListener { listener?.onRemoveItem(model) }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
