package ms.cs.farmconnect.ui.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivityAddressListBinding
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.Address
import ms.cs.farmconnect.ui.adapters.AddressListAdapter
import ms.cs.farmconnect.utils.Constants

/**
 * The delivery addresses of the logged in user. Opened from the settings screen it lets the user
 * add, edit and delete addresses. Opened from the cart (with [Constants.EXTRA_SELECT_ADDRESS]) a
 * tap on an address selects it and opens the checkout.
 */
class AddressListActivity : BaseActivity() {

    private lateinit var binding: ActivityAddressListBinding
    private var mSelectAddress: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddressListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mSelectAddress = intent.getBooleanExtra(Constants.EXTRA_SELECT_ADDRESS, false)

        setupToolbar(
            binding.toolbar.root,
            binding.toolbar.tvToolbarTitle,
            if (mSelectAddress) R.string.title_select_address else R.string.title_address_list
        )

        binding.btnAddAddress.setOnClickListener {
            startActivity(Intent(this@AddressListActivity, AddEditAddressActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        getAddressList()
    }

    private fun getAddressList() {
        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().getAddressesList(this@AddressListActivity)
    }

    fun addressListSuccess(addressList: ArrayList<Address>) {
        hideProgressDialog()

        if (addressList.isEmpty()) {
            binding.rvAddressList.visibility = View.GONE
            binding.tvNoAddressFound.visibility = View.VISIBLE
            return
        }

        binding.rvAddressList.visibility = View.VISIBLE
        binding.tvNoAddressFound.visibility = View.GONE

        binding.rvAddressList.layoutManager = LinearLayoutManager(this@AddressListActivity)
        binding.rvAddressList.setHasFixedSize(true)
        binding.rvAddressList.adapter = AddressListAdapter(
            this@AddressListActivity,
            addressList,
            mSelectAddress,
            onSelect = { address -> openCheckout(address) },
            onEdit = { address -> editAddress(address) },
            onDelete = { address -> confirmDelete(address) }
        )
    }

    private fun openCheckout(address: Address) {
        val intent = Intent(this@AddressListActivity, CheckoutActivity::class.java)
        intent.putExtra(Constants.EXTRA_SELECTED_ADDRESS, address)
        startActivity(intent)
    }

    private fun editAddress(address: Address) {
        val intent = Intent(this@AddressListActivity, AddEditAddressActivity::class.java)
        intent.putExtra(Constants.EXTRA_ADDRESS_DETAILS, address)
        startActivity(intent)
    }

    private fun confirmDelete(address: Address) {
        AlertDialog.Builder(this@AddressListActivity)
            .setTitle(resources.getString(R.string.delete_dialog_title))
            .setMessage(resources.getString(R.string.delete_address_dialog_message))
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton(resources.getString(R.string.yes)) { dialogInterface, _ ->
                showProgressDialog(resources.getString(R.string.please_wait))
                FirestoreClass().deleteAddress(this@AddressListActivity, address.id)
                dialogInterface.dismiss()
            }
            .setNegativeButton(resources.getString(R.string.no)) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    fun addressDeleteSuccess() {
        hideProgressDialog()
        Toast.makeText(
            this@AddressListActivity,
            resources.getString(R.string.msg_address_deleted_successfully),
            Toast.LENGTH_SHORT
        ).show()
        getAddressList()
    }
}
