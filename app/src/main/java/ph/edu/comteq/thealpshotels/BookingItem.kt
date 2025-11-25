package ph.edu.comteq.thealpshotels

data class BookingItem(
    val fullName: String,
    val hotelName: String,
    val checkIn: String,
    val checkOut: String,
    val adults: Int,
    val children: Int,
    val rooms: Int,
    val purpose: String,
    val payment: String,
    val price: Float
)
