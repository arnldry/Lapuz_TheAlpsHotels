package ph.edu.comteq.thealpshotels

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import ph.edu.comteq.thealpshotels.ui.theme.TheAlpsHotelsTheme

// ---------------------- DATA CLASSES ----------------------

data class HotelDetails(
    @SerializedName("hotel_id") val hotelId: Int,
    @SerializedName("hotel_name") val hotelName: String,
    @SerializedName("guest_reviews") val guestReviews: GuestReviews,
    val rooms: List<Room>
)

data class GuestReviews(
    @SerializedName("ratings_categories") val ratingsCategories: List<Map<String, Double>>,
    @SerializedName("reviews_objects") val reviewsObjects: List<ReviewObject>
)

data class ReviewObject(
    val username: String,
    val country: String,
    @SerializedName("review_text") val reviewText: String
)

data class Room(
    @SerializedName("room_id") val roomId: Int,
    @SerializedName("room_type") val roomType: String,
    @SerializedName("room_bed_type") val roomBedType: String,
    @SerializedName("room_total_number_of_guests") val roomTotalNumberOfGuests: Int,
    @SerializedName("room_features") val roomFeatures: List<String>,
    @SerializedName("room_price_for_one_night") val roomPriceForOneNight: Double
)

class HotelDetailActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val hotelJson = intent.getStringExtra("hotel")
        val hotel = Gson().fromJson(hotelJson, Hotel::class.java)

        val fileName = "hotels_details.${hotel.hotel_id}.json"

        val detailsJson = try {
            assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

        val hotelDetails: HotelDetails? = detailsJson?.let {
            Gson().fromJson(it, HotelDetails::class.java)
        }

        setContent {
            TheAlpsHotelsTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "The Alps' Hotels",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.france_national_flag),
                                        contentDescription = "Flag",
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .width(30.dp)
                                    )
                                }
                            },
                            navigationIcon = {
                                val context = LocalContext.current
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .clickable {
                                            val intent =
                                                Intent(context, MainActivity::class.java)
                                            context.startActivity(intent)
                                        }
                                )
                            },
                            actions = {
                                val context = LocalContext.current
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "User",
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable {
                                            val intent =
                                                Intent(context, AccountActivity::class.java)
                                            context.startActivity(intent)
                                        }
                                )
                            }
                        )
                    }
                ) { innerPadding ->

                    if (hotelDetails != null) {
                        HotelDetailTabs(
                            modifier = Modifier.padding(innerPadding),
                            details = hotelDetails
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Error loading hotel details")
                        }
                    }
                }
            }
        }
    }

    // ---------------------- TABS ----------------------

    @Composable
    fun HotelDetailTabs(modifier: Modifier = Modifier, details: HotelDetails) {
        var selectedTabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf("Guest Reviews", "Room Selection")

        Column(modifier = modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTabIndex
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> GuestReviewsTab(details)
                1 -> RoomSelectionTab(details.rooms, details.hotelName)
            }
        }
    }

    // ---------------------- GUEST REVIEWS UI ----------------------

    @Composable
    fun GuestReviewsTab(details: HotelDetails) {
        LazyColumn(Modifier.padding(16.dp)) {

            item {
                Text(
                    text = details.hotelName,
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 40.dp),
                    textAlign = TextAlign.Center
                )
                Text("Ratings", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(Modifier.padding(16.dp)) {
                        details.guestReviews.ratingsCategories.forEach { category ->
                            val entry = category.entries.first()

                            Text(entry.key, fontSize = 16.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { (entry.value / 10).toFloat() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                )
                                Text(
                                    text = "%.1f".format(entry.value),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                Text("Reviews", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
            }

            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(details.guestReviews.reviewsObjects) { review ->
                        Card(
                            modifier = Modifier
                                .width(300.dp)
                                .padding(vertical = 6.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(Modifier.padding(16.dp)) {

                                Row(verticalAlignment = Alignment.CenterVertically) {

                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = review.username.take(1),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Column(Modifier.padding(start = 12.dp)) {
                                        Text(review.username, fontWeight = FontWeight.Bold)
                                        Text(review.country, fontSize = 12.sp)
                                    }
                                 }

                                Spacer(Modifier.height(10.dp))
                                Text(review.reviewText, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------------------- ROOM SELECTION UI ----------------------

    @Composable
    fun RoomSelectionTab(rooms: List<Room>, hotelName: String) {
        val context = LocalContext.current
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(rooms) { room ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        val intent = Intent(context, BookingConfirmActivity::class.java)
                        intent.putExtra("hotel_name", hotelName)
                        val roomJson = Gson().toJson(room)
                        intent.putExtra("room", roomJson)
                        context.startActivity(intent)
                    },
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = room.roomType,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = room.roomBedType,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Guests",
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${room.roomTotalNumberOfGuests} guests",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "₱${room.roomPriceForOneNight.toInt()} / night",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (room.roomFeatures.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Features:",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = room.roomFeatures.joinToString(" • "),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
