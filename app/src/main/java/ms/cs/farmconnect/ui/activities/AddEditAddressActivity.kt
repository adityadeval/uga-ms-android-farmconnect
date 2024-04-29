package ms.cs.farmconnect.ui.activities

import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import ms.cs.farmconnect.R
import ms.cs.farmconnect.databinding.ActivityAddEditAddressBinding
import ms.cs.farmconnect.firestore.FirestoreClass
import ms.cs.farmconnect.models.Address
import ms.cs.farmconnect.utils.Constants

/**
 * Adds a delivery address, or edits the one passed in [Constants.EXTRA_ADDRESS_DETAILS].
 */
class AddEditAddressActivity : BaseActivity() {

    private lateinit var binding: ActivityAddEditAddressBinding
    private var mAddressDetails: Address? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra(Constants.EXTRA_ADDRESS_DETAILS)) {
            mAddressDetails = intent.getParcelableExtra(Constants.EXTRA_ADDRESS_DETAILS)
        }

        setupToolbar(
            binding.toolbar.root,
            binding.toolbar.tvToolbarTitle,
            if (mAddressDetails == null) R.string.title_add_address else R.string.title_edit_address
        )

        mAddressDetails?.let { address ->
            binding.etFullName.setText(address.name)
            binding.etPhoneNumber.setText(address.mobile_number)
            binding.etAddress.setText(address.address)
            binding.etZipCode.setText(address.zip_code)
            binding.etAdditionalNote.setText(address.additional_note)

            when (address.type) {
                Constants.OFFICE -> binding.rbOffice.isChecked = true
                Constants.OTHER -> binding.rbOther.isChecked = true
                else -> binding.rbHome.isChecked = true
            }
        }

        binding.btnSubmitAddress.setOnClickListener { saveAddress() }
    }

    private fun validateData(): Boolean {
        return when {
            TextUtils.isEmpty(binding.etFullName.text.toString().trim { it <= ' ' }) -> {
                showCustomSnackBar(resources.getString(R.string.err_msg_please_enter_full_name), true)
                false
            }

            TextUtils.isEmpty(binding.etPhoneNumber.text.toString().trim { it <= ' ' }) -> {
                showCustomSnackBar(resources.getString(R.string.err_msg_please_enter_phone_number), true)
                false
            }

            TextUtils.isEmpty(binding.etAddress.text.toString().trim { it <= ' ' }) -> {
                showCustomSnackBar(resources.getString(R.string.err_msg_please_enter_address), true)
                false
            }

            TextUtils.isEmpty(binding.etZipCode.text.toString().trim { it <= ' ' }) -> {
                showCustomSnackBar(resources.getString(R.string.err_msg_please_enter_zip_code), true)
                false
            }

            else -> true
        }
    }

    private fun saveAddress() {
        if (!validateData()) {
            return
        }

        val addressType: String = when {
            binding.rbOffice.isChecked -> Constants.OFFICE
            binding.rbOther.isChecked -> Constants.OTHER
            else -> Constants.HOME
        }

        val address = Address(
            user_id = FirestoreClass().getCurrentUserID(),
            name = binding.etFullName.text.toString().trim { it <= ' ' },
            mobile_number = binding.etPhoneNumber.text.toString().trim { it <= ' ' },
            address = binding.etAddress.text.toString().trim { it <= ' ' },
            zip_code = binding.etZipCode.text.toString().trim { it <= ' ' },
            additional_note = binding.etAdditionalNote.text.toString().trim { it <= ' ' },
            type = addressType
        )

        showProgressDialog(resources.getString(R.string.please_wait))
        FirestoreClass().saveAddress(
            this@AddEditAddressActivity,
            address,
            mAddressDetails?.id ?: ""
        )
    }

    fun addressSaveSuccess() {
        hideProgressDialog()
        Toast.makeText(
            this@AddEditAddressActivity,
            resources.getString(R.string.msg_address_saved_successfully),
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }
}
