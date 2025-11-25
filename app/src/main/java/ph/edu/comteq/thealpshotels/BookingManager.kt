package ph.edu.comteq.thealpshotels

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class BookingManager(private val context: Context) {
    private val PREFS_NAME = "TheAlpsHotelsBookings"
    private val BOOKINGS_KEY = "bookingsList"
    private val gson = Gson()

    fun saveBooking(booking: BookingItem) {
        val bookings = getBookings().toMutableList()
        bookings.add(booking)
        val json = gson.toJson(bookings)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(BOOKINGS_KEY, json)
            .apply()
    }

    fun getBookings(): List<BookingItem> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(BOOKINGS_KEY, null)
        return if (json != null) {
            gson.fromJson(json, object : TypeToken<List<BookingItem>>() {}.type)
        } else {
            emptyList()
        }
    }
}
