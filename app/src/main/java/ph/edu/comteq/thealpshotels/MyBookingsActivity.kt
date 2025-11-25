package ph.edu.comteq.thealpshotels

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ph.edu.comteq.thealpshotels.ui.theme.TheAlpsHotelsTheme

class MyBookingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TheAlpsHotelsTheme {
                MyBookingsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen() {
    val context = LocalContext.current
    val bookingManager = remember { BookingManager(context) }
    val bookings = remember { mutableStateListOf<BookingItem>().apply { addAll(bookingManager.getBookings()) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My bookings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { (context as? Activity)?.finish() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                "List of my bookings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (bookings.isEmpty()) {
                    item {
                        Text(
                            "No bookings found.",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    itemsIndexed(bookings) { index, booking ->
                        BookingCard(booking, index + 1)
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: BookingItem, index: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$index",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            // Details Section
            Column {
                Text(booking.fullName, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(booking.hotelName, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("${booking.checkIn} to ${booking.checkOut}", fontSize = 14.sp)
                Text("${booking.adults} Adults, ${booking.children} Children, ${booking.rooms} Room(s)", fontSize = 14.sp)
                val purposeText = if (booking.purpose == "+₱150 For business with a meeting room") {
                    "For business"
                } else {
                    booking.purpose
                }
                Text(purposeText, fontSize = 14.sp, color = Color.DarkGray)
                Text("Pay with ${booking.payment}", fontSize = 14.sp, color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Price section at the bottom right
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "₱ ${String.format("%.2f", booking.price)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}
