package ph.edu.comteq.thealpshotels

data class HotelDetail(
    val hotel_id: Int,
    val hotel_name: String,
    val guest_reviews: List<Float>,
    val rooms: List<String>,
)
