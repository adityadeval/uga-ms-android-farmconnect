# FarmConnect: a farmers' marketplace for Android

***FarmConnect*** is an Android app in Kotlin where farmers list their produce and customers buy it directly from them. It runs on Firebase: Authentication for accounts, Cloud Firestore for data and Cloud Storage for images.

- **Course:** CSCI 7200, coursework for my M.S. in Computer Science at the University of Georgia (UGA), Spring 2024
- **Stack:** Kotlin, Android SDK 34 (min SDK 21), Firebase Authentication, Cloud Firestore, Cloud Storage, Glide, Material Components, Navigation component, View Binding
- **Team:** solo

## Features

**Accounts**
- Sign-up, login and password reset by email (Firebase Authentication).
- Profile with name, phone number, gender and a photo stored in Cloud Storage.
- A user who is still logged in skips the login screen.

**Selling (farmer)**
- List a product with photo, title, price, description and stock quantity.
- See and delete your own products.
- "Sold products" tab: every sale with quantity, amount and the customer's delivery address.

**Buying (customer)**
- Dashboard with the products of all farmers, and a details page per product.
- Cart: choose a quantity, change it, remove items. A quantity can never exceed the stock.
- Several delivery addresses per user (add, edit, delete), one chosen at checkout.
- Checkout with the items, the address, the payment mode (cash on delivery) and the amounts.
- "My orders" tab with the details of every order.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-login.png" width="220" alt="Login"><br><sub>Login</sub></td>
    <td align="center"><img src="docs/screenshots/02-dashboard.png" width="220" alt="Dashboard with all products"><br><sub>Dashboard with all products</sub></td>
    <td align="center"><img src="docs/screenshots/03-product-details.png" width="220" alt="Product details and quantity"><br><sub>Product details and quantity</sub></td>
    <td align="center"><img src="docs/screenshots/04-cart.png" width="220" alt="Cart"><br><sub>Cart</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05-checkout.png" width="220" alt="Checkout"><br><sub>Checkout</sub></td>
    <td align="center"><img src="docs/screenshots/06-order-details.png" width="220" alt="Order details"><br><sub>Order details</sub></td>
    <td align="center"><img src="docs/screenshots/07-sold-products.png" width="220" alt="Sold products (farmer)"><br><sub>Sold products (farmer)</sub></td>
    <td align="center"><img src="docs/screenshots/08-add-product.png" width="220" alt="Listing a product with a photo"><br><sub>Listing a product with a photo</sub></td>
  </tr>
</table>

## Architecture

The app follows Model-View-Controller:

- **Model:** Kotlin data classes (`User`, `Product`, `CartItem`, `Address`, `Order`, `SoldProduct`) stored as Firestore documents.
- **View:** XML layouts. The toolbar, the address block and the price summary are shared layouts included by several screens.
- **Controller:** activities, fragments and RecyclerView adapters. All database and storage calls go through one class, `FirestoreClass`.

```mermaid
flowchart LR
    UI["Activities, fragments, adapters"] --> FC["FirestoreClass"]
    UI --> AUTH["Firebase Authentication"]
    FC --> FS[("Cloud Firestore")]
    FC --> ST[("Cloud Storage: profile and product images")]
```

### Firestore collections

| Collection | One document is | Notes |
|---|---|---|
| `users` | a user profile | id = Firebase Authentication uid |
| `products` | a product of a farmer | `user_id` = farmer, `stock_quantity` |
| `cart_items` | a product in a customer's cart | id = `<user id>_<product id>`, so the same product cannot be added twice |
| `addresses` | a delivery address | `user_id` = owner |
| `orders` | a placed order | holds its own copy of the items and of the address |
| `sold_products` | one line of an order | `user_id` = farmer, so a farmer lists their sales with one query |

### Placing an order

`FirestoreClass.placeOrder` runs as one Firestore transaction:

1. Read the current stock of every product in the order. If one has less stock than the customer wants, stop: nothing is written and the customer sees which product ran short.
2. Write the order.
3. For every item: lower the stock, record the sale for the farmer, delete the cart item.

All writes happen or none does. If another customer buys the same product in the meantime, Firestore reruns the transaction with the new stock, so the last unit cannot be sold twice.

## Run it

1. Create a Firebase project and add an Android app with the package name `ms.cs.farmconnect`.
2. In the Firebase console, enable **Authentication** (Email/Password), **Cloud Firestore** and **Storage**.
3. Download `google-services.json` and place it in `app/`. The file is not part of this repository.
4. Open the project in Android Studio (Gradle 8.2, Android Gradle Plugin 8.2.1, JDK 17) and run the `app` configuration.

To try both sides, register two accounts: list a product with the first and buy it with the second.

## Key takeaways

- A Firestore transaction must finish all its reads before its first write, which shaped the order of the steps in `placeOrder`.
- Copying the items and the address into the order keeps a placed order unchanged when the product, the cart or the address changes later.
- Deterministic document ids (`<user id>_<product id>`) remove a whole class of duplicates without an extra query.
- Stock is read again whenever the cart opens, because the cart can be older than the last purchase by someone else.

## Limits

- One kind of account: every user can both sell and buy. A user cannot add their own product to the cart.
- Payment is cash on delivery; no payment gateway is integrated.
- Delivery is a flat charge per order, and an order has no delivery status.
- A product cannot be edited after it is listed, only deleted.
- Firestore and Storage security rules are not part of this repository.
