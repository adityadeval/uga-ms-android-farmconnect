package ms.cs.farmconnect.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ms.cs.farmconnect.databinding.ItemAddressLayoutBinding
import ms.cs.farmconnect.models.Address

/**
 * Shows the addresses of a user. With [selectAddress] true a tap on a row picks that address;
 * otherwise every row has an edit and a delete icon.
 */
class AddressListAdapter(
    private val context: Context,
    private val list: ArrayList<Address>,
    private val selectAddress: Boolean,
    private val onSelect: (Address) -> Unit,
    private val onEdit: (Address) -> Unit,
    private val onDelete: (Address) -> Unit
) : RecyclerView.Adapter<AddressListAdapter.MyViewHolder>() {

    class MyViewHolder(val binding: ItemAddressLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            ItemAddressLayoutBinding.inflate(LayoutInflater.from(context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        val binding = holder.binding

        binding.tvAddressFullName.text = model.name
        binding.tvAddressType.text = model.type
        binding.tvAddressDetails.text = "${model.address}, ${model.zip_code}"
        binding.tvAddressMobileNumber.text = model.mobile_number

        binding.llAddressActions.visibility = if (selectAddress) View.GONE else View.VISIBLE
        binding.ibEditAddress.setOnClickListener { onEdit(model) }
        binding.ibDeleteAddress.setOnClickListener { onDelete(model) }

        if (selectAddress) {
            holder.itemView.setOnClickListener { onSelect(model) }
        } else {
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
