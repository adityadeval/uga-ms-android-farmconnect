package ms.cs.farmconnect.firestore

/**
 * Thrown inside the order transaction when a product has less stock left than the customer wants.
 * Throwing it makes Firestore abandon the whole transaction, so nothing of the order is written.
 */
class OutOfStockException(val productTitle: String) :
    Exception("Not enough stock left for $productTitle")
