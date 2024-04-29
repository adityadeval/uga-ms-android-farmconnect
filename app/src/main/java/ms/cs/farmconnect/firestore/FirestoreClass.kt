package ms.cs.farmconnect.firestore

import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentSnapshot
import ms.cs.farmconnect.models.Address
import ms.cs.farmconnect.models.CartItem
import ms.cs.farmconnect.models.Order
import ms.cs.farmconnect.models.SoldProduct
import ms.cs.farmconnect.ui.activities.AddEditAddressActivity
import ms.cs.farmconnect.ui.activities.AddressListActivity
import ms.cs.farmconnect.ui.activities.CartListActivity
import ms.cs.farmconnect.ui.activities.CheckoutActivity
import ms.cs.farmconnect.ui.fragments.OrdersFragment
import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import ms.cs.farmconnect.models.Product
import ms.cs.farmconnect.ui.activities.LoginActivity
import ms.cs.farmconnect.ui.activities.RegisterActivity
import ms.cs.farmconnect.ui.activities.UserProfileActivity
import ms.cs.farmconnect.models.User
import ms.cs.farmconnect.ui.activities.AddProductActivity
import ms.cs.farmconnect.ui.activities.ProductDetailsActivity
import ms.cs.farmconnect.ui.activities.SettingsActivity
import ms.cs.farmconnect.ui.fragments.DashboardFragment
import ms.cs.farmconnect.ui.fragments.ProductsFragment
import ms.cs.farmconnect.utils.Constants

// This class will contain all operations performed in the Cloud Firestore.
class FirestoreClass {

    // Creating an instance of Firebase FireStore and storing it in mFireStore.
    private val mFireStore = FirebaseFirestore.getInstance()

    fun registerUser(activity: RegisterActivity, userInfo: User) {

        // Checks if a collection called "users" exists in the FireStore instance mFireStore. Creates one if it doesn't exist.
        mFireStore.collection(Constants.USERS)
            // Pass the doc id, which in this case is the id field present in User class
            .document(userInfo.id)
            // Here userInfo contains multiple fields containing user's data.
            // The SetOptions.merge() is going to be helpful for the updateUserProfileData(), where
            // we would be passing key value pairs for the mobile number and gender in the form of a hashmap.
            // So we won't be completely erasing everything in the doc, and replacing it with the new key value pairs.
            // Instead, we'll just update the values of keys mobile and gender, and keep rest of the values intact.
            .set(userInfo, SetOptions.merge())
            .addOnSuccessListener {

                // Here call a function of base activity for transferring the result to it.
                // RegisterActivity extends Base Activity
                activity.userRegistrationSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while registering the user.",
                    e
                )
            }
    }

    fun uploadProductDetails(activity: AddProductActivity, productInfo: Product) {

        mFireStore.collection(Constants.PRODUCTS)
            .document()
            .set(productInfo, SetOptions.merge())
            .addOnSuccessListener {

                activity.productUploadSuccess()
            }
            .addOnFailureListener { e ->

                activity.hideProgressDialog()

                Log.e(
                    activity.javaClass.simpleName,
                    "Error while uploading the product details.",
                    e
                )
            }
    }

    fun getCurrentUserID(): String {
        // Create an instance of FirebaseAuth's current user.
        val currentUser = FirebaseAuth.getInstance().currentUser

        // currentUserID will store the user id of an actual user who's currently logged in.
        // Note : The id is coming from the 'Authentication' module of Firebase and not the 'Firestore'
        var currentUserID = ""
        if (currentUser != null) {
            currentUserID = currentUser.uid
        }

        return currentUserID
    }

    fun getUserDetails(activity: Activity) {

        // We pass reference to the collection from which we need to fetch the data.
        mFireStore.collection(Constants.USERS)
            .document(getCurrentUserID())
            .get()
            .addOnSuccessListener { document ->
            // In the above line, 'document' is a DocumentSnapshot' returned by Firestore if the
                // read operation is successfull.
                Log.i(activity.javaClass.simpleName, document.toString())

                // Below line attempts to convert the 'DocumentSnapshot' into the structure of the User class created by us.
                // Object of User class is created with it's variables storing values of corresponding variables in the Firestore doc.
                // This newly generated object is referenced by 'user'
                val user = document.toObject(User::class.java)!!

                // getSharedPreferences(String name, int mode)
                // First parameter is the name of the preferences file that'll be created if it doesn't exist.
                // Second is the operating mode of the preferences file.
                // Current mode value ensures that the file can only be accessed by the calling application.
                val sharedPreferences =
                    activity.getSharedPreferences(
                        Constants.FARMCONNECT_PREFERENCES,
                        Context.MODE_PRIVATE
                    )

                val editor: SharedPreferences.Editor = sharedPreferences.edit()
                // The first parameter to putString is the key. Here it is "logged_in_username"
                // The second parameter to putString is the value. Here, it's the first name and last name, fetched from the firestore's document, which
                // is then converted into an object of type User class defined by us.
                editor.putString(
                    Constants.LOGGED_IN_USERNAME,
                    "${user.firstName} ${user.lastName}"
                )
                editor.apply()
                // So at the end the Shared Preferences file named "FarmConnectPrefs" would contain :
                // Key:Value -----> logged_in_username : Ganesh G. (If a user named Ganesh G. has logged in)

                when (activity) {
                    is LoginActivity -> {
                        activity.userLoggedInSuccess(user)
                    }

                    is SettingsActivity ->{
                        activity.userDetailsSuccess(user)
                    }
                }

            }
            .addOnFailureListener { e ->
                // Hide the progress dialog if there is any error. And print the error in log.
                when (activity) {
                    is LoginActivity -> {
                        activity.hideProgressDialog()
                    }

                    is SettingsActivity -> {
                        activity.hideProgressDialog()
                    }
                }

                Log.e(
                    activity.javaClass.simpleName,
                    "Error while getting user details.",
                    e
                )
            }
    }

    // This function is designed to fetch only the products listed for selling by the user who is logged in.
    // These products would then be displayed inside the 'Products' fragment.
    fun getProductsList(fragment: Fragment) {
        mFireStore.collection(Constants.PRODUCTS)
            .whereEqualTo(Constants.USER_ID, getCurrentUserID())
            .get() // Will get the documents snapshots.
            // In below line document is actually a list of documents
            .addOnSuccessListener { document ->

                Log.e("Products List", document.documents.toString())

                // Here we have created a new instance for Products ArrayList.
                val productsList: ArrayList<Product> = ArrayList()

                // A for loop as per the list of documents to convert them into Products ArrayList.
                for (i in document.documents) {

                    val product = i.toObject(Product::class.java)
                    product!!.product_id = i.id

                    productsList.add(product)
                }

                when (fragment) {
                    is ProductsFragment -> {
                        fragment.successProductsListFromFireStore(productsList)
                    }
                }
            }
            .addOnFailureListener { e ->
                // Hide the progress dialog if there is any error based on the base class instance.
                when (fragment) {
                    is ProductsFragment -> {
                        fragment.hideProgressDialog()
                    }
                }
                Log.e("Get Product List", "Error while getting product list.", e)
            }
    }

    fun updateUserProfileData(activity: Activity, userHashMap: HashMap<String, Any>) {
        // Access the collection named 'Users' from our Firestore.
        mFireStore.collection(Constants.USERS)
            // The currentUser's ID would also be the ID of the document present inside the Users collection in Firestore.
            .document(getCurrentUserID())
            // A HashMap of fields which are to be updated.
            // Example of what userHashMap would contain :
            // mobile : 7627481234, gender : male
            .update(userHashMap)
            .addOnSuccessListener {
                when (activity) {
                    is UserProfileActivity -> {
                        // Call a function of base activity for transferring the result to it.
                        activity.userProfileUpdateSuccess()
                    }
                }
            }
            .addOnFailureListener { e ->

                when (activity) {
                    is UserProfileActivity -> {
                        // Hide the progress dialog if there is any error. And print the error in log.
                        activity.hideProgressDialog()
                    }
                }

                Log.e(
                    activity.javaClass.simpleName,
                    "Error while updating the user details.",
                    e
                )
            }
    }

    fun uploadImageToCloudStorage(activity: Activity, imageFileURI: Uri?, imageType: String) {


        // The FirebaseStorage.getInstance().reference gets you a Storage reference to the root path of your Firebase Storage bucket.
        // For eg. The root path would be something like gs://your-app-id.appspot.com/
        // When you call .child(pathString) on a StorageReference, it appends the pathString to the current reference's path,
        // effectively giving you a reference to that location.
        val sRef: StorageReference = FirebaseStorage.getInstance().reference.child(
            // We create a name of the image file, that we upload into the Firebase storage.
            // For eg. User_Profile_Image1713243701.jpg
            imageType + System.currentTimeMillis() + "."
                    + Constants.getFileExtension(
                activity,
                imageFileURI
            )
        )

        //Add the file present locally at imageFileURI to location sRef on the Firebase Cloud storage of our Firebase project.
        sRef.putFile(imageFileURI!!)
            // In case file was uploaded successfully to the sRef location, a taskSnapshot is returned by the SuccessListener.
            .addOnSuccessListener { taskSnapshot ->
                // Image has been uploaded successfully
                Log.e(
                    "Firebase Image URL",
                    taskSnapshot.metadata!!.reference!!.downloadUrl.toString()
                )

                // taskSnapshot.metadata!!.reference!!.downloadUrl helps to retrieve the URL of the successfully uploaded file.
                // metadata can include things like size, content type, and more importantly for this case, a reference to the file in storage.
                // reference is a property of metadata. It points directly to where the file is stored in Firebase Storage.
                taskSnapshot.metadata!!.reference!!.downloadUrl
                    // uri would be a link to the image stored on the Firebase Cloud storage. Image can be downloaded using this link.
                    .addOnSuccessListener { uri ->
                        Log.e("Downloadable Image URL", uri.toString())

                        // Check which activity is using current function.
                        when (activity) {
                            is UserProfileActivity -> {
                                // In case current function is being used by UserProfileActivity, call its function imageUploadSuccess and
                                // pass the url returned by Firebase in the form of String as a parameter to it.
                                // This function will then store the url locally in a variable called mUserProfileImageURL inside its class.
                                activity.imageUploadSuccess(uri.toString())
                            }

                            is AddProductActivity -> {
                                activity.imageUploadSuccess(uri.toString())
                            }
                        }
                    }
            }

            // Image file couldn't be uploaded to the sRef location.
            .addOnFailureListener { exception ->

                // Hide the progress dialog if there is any error. And print the error in log.
                when (activity) {
                    is UserProfileActivity -> {
                        activity.hideProgressDialog()
                    }

                    is AddProductActivity -> {
                        activity.hideProgressDialog()
                    }
                }

                Log.e(
                    activity.javaClass.simpleName,
                    exception.message,
                    exception
                )
            }
    }

    // This function is designed to fetch all products available inside the Firestore (listed for sale by all users).
    // These products would then be displayed inside the Dashboard fragment.
    fun getDashboardItemsList(fragment: DashboardFragment) {
        // The collection name for PRODUCTS
        mFireStore.collection(Constants.PRODUCTS)
            .get() // Will get the documents snapshots.
            .addOnSuccessListener { document ->

                Log.e(fragment.javaClass.simpleName, document.documents.toString())

                // Here we have created a new instance for Products ArrayList.
                val productsList: ArrayList<Product> = ArrayList()

                // A for loop as per the list of documents to convert them into Products ArrayList.
                for (i in document.documents) {

                    // Map all contents of the fetched document (for one product) to corresponding fields inside
                    // an object of data class Product.
                    val product = i.toObject(Product::class.java)!!
                    // The documents for products stored on Firestore, won't be storing any values for key product_id.
                    // So, in the locally stored object of Product data class, we map the key 'product_id' to a value
                    // equal to the document id of that product's Firestore document.
                    product.product_id = i.id
                    productsList.add(product)
                }

                // Here fragment would be passed as an argument to this function, but it's always going to be an instance of
                // the DashboardFragment. So the successDashboardItemsList() would have to be implemented inside the DashboardFragment.
                fragment.successDashboardItemsList(productsList)
            }
            .addOnFailureListener { e ->
                // Hide the progress dialog if there is any error which getting the dashboard items list.
                fragment.hideProgressDialog()
                Log.e(fragment.javaClass.simpleName, "Error while getting dashboard items list.", e)
            }
    }

    fun getProductDetails(activity: ProductDetailsActivity, productId: String) {

        // The collection name for PRODUCTS
        mFireStore.collection(Constants.PRODUCTS)
            .document(productId)
            .get() // Will get the document snapshots.
            .addOnSuccessListener { document ->

                // Here we get the product details in the form of document.
                Log.e(activity.javaClass.simpleName, document.toString())

                // Convert the snapshot to the object of Product data model class.
                val product = document.toObject(Product::class.java)!!
                if(product != null) {
                    activity.productDetailsSuccess(product)
                }

            }
            .addOnFailureListener { e ->

                // Hide the progress dialog if there is an error.
                activity.hideProgressDialog()

                Log.e(activity.javaClass.simpleName, "Error while getting the product details.", e)
            }
    }


    // This function is designed to delete a product with a certain productID from the Firestore DB.
    // It would be called from the deleteProduct() method of the ProductsFragment, which in turn would be called,
    // by the MyProductsListAdapter when a user clicks on the delete icon for any of the displayed products.
    fun deleteProduct(fragment: ProductsFragment, productId: String) {

        mFireStore.collection(Constants.PRODUCTS)
            .document(productId)
            .delete()
            .addOnSuccessListener {

                fragment.productDeleteSuccess()
            }
            .addOnFailureListener { e ->

                // Hide the progress dialog if there is an error.
                fragment.hideProgressDialog()

                Log.e(
                    fragment.requireActivity().javaClass.simpleName,
                    "Error while deleting the product.",
                    e
                )
            }
    }

    // ------------------------------------------------------------------------------------- Cart

    /**
     * A cart document is named after the user and the product. Adding the same product a second
     * time therefore overwrites the first document instead of creating a duplicate.
     */
    private fun cartItemId(productId: String): String {
        return "${getCurrentUserID()}_$productId"
    }

    fun addCartItem(activity: ProductDetailsActivity, cartItem: CartItem) {
        mFireStore.collection(Constants.CART_ITEMS)
            .document(cartItemId(cartItem.product_id))
            .set(cartItem, SetOptions.merge())
            .addOnSuccessListener {
                activity.addToCartSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while adding the item to the cart.", e)
            }
    }

    fun checkIfItemExistsInCart(activity: ProductDetailsActivity, productId: String) {
        mFireStore.collection(Constants.CART_ITEMS)
            .document(cartItemId(productId))
            .get()
            .addOnSuccessListener { document ->
                activity.cartCheckSuccess(document.exists())
            }
            .addOnFailureListener { e ->
                Log.e(activity.javaClass.simpleName, "Error while checking the cart.", e)
            }
    }

    /**
     * Loads the cart of the logged in user. The stock of every product in it is read again, because
     * another customer may have bought the product since it was added to the cart.
     */
    fun getCartList(activity: Activity) {
        mFireStore.collection(Constants.CART_ITEMS)
            .whereEqualTo(Constants.USER_ID, getCurrentUserID())
            .get()
            .addOnSuccessListener { result ->
                val cartList: ArrayList<CartItem> = ArrayList()
                for (document in result.documents) {
                    val cartItem = document.toObject(CartItem::class.java) ?: continue
                    cartItem.id = document.id
                    cartList.add(cartItem)
                }
                refreshStockOfCartItems(activity, cartList)
            }
            .addOnFailureListener { e ->
                cartListFailure(activity, e)
            }
    }

    private fun refreshStockOfCartItems(activity: Activity, cartList: ArrayList<CartItem>) {
        val productReads = cartList.map { cartItem ->
            mFireStore.collection(Constants.PRODUCTS).document(cartItem.product_id).get()
        }

        Tasks.whenAllSuccess<DocumentSnapshot>(productReads)
            .addOnSuccessListener { products ->
                for ((index, product) in products.withIndex()) {
                    // A product that was deleted by its farmer has no document: its stock counts as 0.
                    val stock = product.getString(Constants.STOCK_QUANTITY)?.toIntOrNull() ?: 0
                    val cartItem = cartList[index]
                    cartItem.stock_quantity = stock.toString()
                    if ((cartItem.cart_quantity.toIntOrNull() ?: 0) > stock) {
                        cartItem.cart_quantity = stock.toString()
                    }
                }

                when (activity) {
                    is CartListActivity -> activity.successCartItemsList(cartList)
                    is CheckoutActivity -> activity.successCartItemsList(cartList)
                }
            }
            .addOnFailureListener { e ->
                cartListFailure(activity, e)
            }
    }

    private fun cartListFailure(activity: Activity, e: Exception) {
        when (activity) {
            is CartListActivity -> activity.hideProgressDialog()
            is CheckoutActivity -> activity.hideProgressDialog()
        }
        Log.e(activity.javaClass.simpleName, "Error while getting the cart list.", e)
    }

    fun updateCartItemQuantity(activity: CartListActivity, cartItemId: String, quantity: Int) {
        mFireStore.collection(Constants.CART_ITEMS)
            .document(cartItemId)
            .update(Constants.CART_QUANTITY, quantity.toString())
            .addOnSuccessListener {
                activity.cartItemUpdateSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while updating the cart item.", e)
            }
    }

    fun removeCartItem(activity: CartListActivity, cartItemId: String) {
        mFireStore.collection(Constants.CART_ITEMS)
            .document(cartItemId)
            .delete()
            .addOnSuccessListener {
                activity.cartItemRemoveSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while removing the cart item.", e)
            }
    }

    // -------------------------------------------------------------------------------- Addresses

    /**
     * Creates the address when [addressId] is empty, otherwise replaces the address with that id.
     */
    fun saveAddress(activity: AddEditAddressActivity, address: Address, addressId: String) {
        val addresses = mFireStore.collection(Constants.ADDRESSES)
        val document = if (addressId.isEmpty()) addresses.document() else addresses.document(addressId)

        document.set(address, SetOptions.merge())
            .addOnSuccessListener {
                activity.addressSaveSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while saving the address.", e)
            }
    }

    fun getAddressesList(activity: AddressListActivity) {
        mFireStore.collection(Constants.ADDRESSES)
            .whereEqualTo(Constants.USER_ID, getCurrentUserID())
            .get()
            .addOnSuccessListener { result ->
                val addressList: ArrayList<Address> = ArrayList()
                for (document in result.documents) {
                    val address = document.toObject(Address::class.java) ?: continue
                    address.id = document.id
                    addressList.add(address)
                }
                activity.addressListSuccess(addressList)
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while getting the address list.", e)
            }
    }

    fun deleteAddress(activity: AddressListActivity, addressId: String) {
        mFireStore.collection(Constants.ADDRESSES)
            .document(addressId)
            .delete()
            .addOnSuccessListener {
                activity.addressDeleteSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(activity.javaClass.simpleName, "Error while deleting the address.", e)
            }
    }

    // ----------------------------------------------------------------------------------- Orders

    /**
     * Places an order as one Firestore transaction:
     *  1. reads the current stock of every product in the order and stops if one has too little left,
     *  2. writes the order,
     *  3. for every item lowers the stock, records the sale for the farmer and empties the cart.
     *
     * Either all of these writes happen or none of them does. If another customer buys one of the
     * products in the meantime, Firestore runs the function again with the new stock, so two
     * customers can never both buy the last unit.
     */
    fun placeOrder(activity: CheckoutActivity, order: Order) {
        val products = mFireStore.collection(Constants.PRODUCTS)
        val orderDocument = mFireStore.collection(Constants.ORDERS).document()

        mFireStore.runTransaction<Unit> { transaction ->
            // Firestore requires every read of a transaction to come before its first write.
            val stockBeforeOrder = order.items.map { item ->
                val product = transaction.get(products.document(item.product_id))
                val stock = product.getString(Constants.STOCK_QUANTITY)?.toIntOrNull() ?: 0
                if (stock < item.cart_quantity.toInt()) {
                    throw OutOfStockException(item.title)
                }
                stock
            }

            transaction.set(orderDocument, order)

            for ((index, item) in order.items.withIndex()) {
                val quantity = item.cart_quantity.toInt()

                transaction.update(
                    products.document(item.product_id),
                    Constants.STOCK_QUANTITY,
                    (stockBeforeOrder[index] - quantity).toString()
                )

                val soldProduct = SoldProduct(
                    user_id = item.product_owner_id,
                    buyer_id = order.user_id,
                    product_id = item.product_id,
                    title = item.title,
                    price = item.price,
                    sold_quantity = item.cart_quantity,
                    image = item.image,
                    order_id = orderDocument.id,
                    order_datetime = order.order_datetime,
                    total_amount = (item.price.toDoubleOrNull() ?: 0.0) * quantity,
                    address = order.address
                )
                transaction.set(mFireStore.collection(Constants.SOLD_PRODUCTS).document(), soldProduct)

                transaction.delete(mFireStore.collection(Constants.CART_ITEMS).document(item.id))
            }
        }
            .addOnSuccessListener {
                activity.orderPlacedSuccess()
            }
            .addOnFailureListener { e ->
                // The exception thrown inside the transaction can arrive wrapped in another one.
                val outOfStock = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<OutOfStockException>()
                    .firstOrNull()
                activity.orderPlaceFailure(outOfStock?.productTitle)
                Log.e(activity.javaClass.simpleName, "Error while placing the order.", e)
            }
    }

    /**
     * Orders placed by the logged in user, newest first.
     */
    fun getMyOrdersList(fragment: OrdersFragment) {
        mFireStore.collection(Constants.ORDERS)
            .whereEqualTo(Constants.USER_ID, getCurrentUserID())
            .get()
            .addOnSuccessListener { result ->
                val ordersList: ArrayList<Order> = ArrayList()
                for (document in result.documents) {
                    val order = document.toObject(Order::class.java) ?: continue
                    order.id = document.id
                    ordersList.add(order)
                }
                ordersList.sortByDescending { it.order_datetime }
                fragment.successMyOrdersList(ordersList)
            }
            .addOnFailureListener { e ->
                fragment.hideProgressDialog()
                Log.e(fragment.javaClass.simpleName, "Error while getting the orders list.", e)
            }
    }

    /**
     * Products of the logged in user (as a farmer) that customers have bought, newest first.
     */
    fun getSoldProductsList(fragment: OrdersFragment) {
        mFireStore.collection(Constants.SOLD_PRODUCTS)
            .whereEqualTo(Constants.USER_ID, getCurrentUserID())
            .get()
            .addOnSuccessListener { result ->
                val soldProductsList: ArrayList<SoldProduct> = ArrayList()
                for (document in result.documents) {
                    val soldProduct = document.toObject(SoldProduct::class.java) ?: continue
                    soldProduct.id = document.id
                    soldProductsList.add(soldProduct)
                }
                soldProductsList.sortByDescending { it.order_datetime }
                fragment.successSoldProductsList(soldProductsList)
            }
            .addOnFailureListener { e ->
                fragment.hideProgressDialog()
                Log.e(fragment.javaClass.simpleName, "Error while getting the sold products list.", e)
            }
    }
}
