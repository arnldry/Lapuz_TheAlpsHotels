package ph.edu.comteq.thealpshotels

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import ph.edu.comteq.thealpshotels.ui.theme.TheAlpsHotelsTheme
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class BookingConfirmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val hotelName = intent.getStringExtra("hotel_name") ?: "Hotel"
        val roomJson = intent.getStringExtra("room")
        val room = Gson().fromJson(roomJson, Room::class.java)

        val roomName = room.roomType
        val roomBed = room.roomBedType
        val roomGuests = room.roomTotalNumberOfGuests
        val roomPrice = room.roomPriceForOneNight.toFloat()

        setContent {
            TheAlpsHotelsTheme {
                BookingConfirmScreen(
                    hotelName = hotelName,
                    roomName = roomName,
                    roomBed = roomBed,
                    roomGuests = roomGuests,
                    roomPrice = roomPrice
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmScreen(
    hotelName: String,
    roomName: String,
    roomBed: String,
    roomGuests: Int,
    roomPrice: Float
) {
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US)
    val initialCheckInDate = dateFormat.format(calendar.time)
    calendar.add(Calendar.DAY_OF_YEAR, 1)
    val initialCheckOutDate = dateFormat.format(calendar.time)

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var adultsString by remember { mutableStateOf("1") }
    var childrenString by remember { mutableStateOf("0") }
    var numberOfRooms by remember { mutableStateOf(1) }
    var checkInDate by remember { mutableStateOf(initialCheckInDate) }
    var checkOutDate by remember { mutableStateOf(initialCheckOutDate) }
    var travelPurpose by remember { mutableStateOf("For sightseeing") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var showDialog by remember { mutableStateOf(false) }
    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError by remember { mutableStateOf(false) }
    var adultsError by remember { mutableStateOf(false) }


    val context = LocalContext.current
    val bookingManager = remember { BookingManager(context) }

    val adults = adultsString.toIntOrNull() ?: 0
    val children = childrenString.toIntOrNull() ?: 0
    val totalOccupants = adults + children
    numberOfRooms = if (totalOccupants > 0) (totalOccupants + roomGuests - 1) / roomGuests else 0


    fun parseDate(dateStr: String): Date? {
        val formats = listOf(
            SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US),
            SimpleDateFormat("MM/dd/yyyy", Locale.US),
            SimpleDateFormat("MM-dd-yyyy", Locale.US),
            SimpleDateFormat("MMM dd yyyy", Locale.US)
        )
        for (format in formats) {
            try {
                return format.parse(dateStr)
            } catch (e: Exception) {
                // continue
            }
        }
        return null
    }

    fun formatDate(date: Date): String {
        val format = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US)
        return format.format(date)
    }

    fun reformatDate(dateStr: String): String {
        val parsedDate = parseDate(dateStr)
        return if (parsedDate != null) {
            formatDate(parsedDate)
        } else {
            dateStr
        }
    }

    val nights = parseDate(checkInDate)?.let { inDate ->
        parseDate(checkOutDate)?.let { outDate ->
            val diff = outDate.time - inDate.time
            if (diff < 0) 0 else TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)
        }
    } ?: 0

    val finalPrice = (roomPrice * numberOfRooms * nights) + if (travelPurpose == "+₱150 For business with a meeting room") 150 else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Confirm", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { (context as? Activity)?.finish() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                )
            )
        }
    ) { paddingValues ->

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Confirm Booking") },
                text = { Text("Are you going to book this room?") },
                confirmButton = {
                    Button(
                        onClick = {
                            val newBooking = BookingItem(
                                fullName = "$firstName $lastName",
                                hotelName = hotelName,
                                checkIn = formatDate(parseDate(checkInDate)!!),
                                checkOut = formatDate(parseDate(checkOutDate)!!),
                                adults = adults,
                                children = children,
                                rooms = numberOfRooms,
                                purpose = travelPurpose,
                                payment = paymentMethod,
                                price = finalPrice.toFloat()
                            )
                            bookingManager.saveBooking(newBooking)
                            showDialog = false
                            val intent = Intent(context, MyBookingsActivity::class.java)
                            context.startActivity(intent)
                        }
                    ) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDialog = false }) {
                        Text("No")
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text("You are going to reserve:", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = hotelName,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                    .padding(12.dp)
            ) {
                Text(roomName, fontWeight = FontWeight.Bold)
                Text("Bed: $roomBed   Total number of guests: $totalOccupants")
                Text("₱ $roomPrice", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Your Details", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = {
                        firstName = it
                        firstNameError = false
                    },
                    label = { Text("First Name") },
                    modifier = Modifier.weight(1f),
                    isError = firstNameError,
                    supportingText = {
                        if (firstNameError) {
                            Text("First Name is required", color = MaterialTheme.colorScheme.error)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = lastName,
                    onValueChange = {
                        lastName = it
                        lastNameError = false
                    },
                    label = { Text("Last Name") },
                    modifier = Modifier.weight(1f),
                    isError = lastNameError,
                    supportingText = {
                        if (lastNameError) {
                            Text("Last Name is required", color = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = checkInDate,
                    onValueChange = { checkInDate = it },
                    label = { Text("Check-in Date") },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged {
                            if (!it.isFocused) {
                                checkInDate = reformatDate(checkInDate)
                            }
                        }
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = checkOutDate,
                    onValueChange = { checkOutDate = it },
                    label = { Text("Check-out Date") },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged {
                            if (!it.isFocused) {
                                checkOutDate = reformatDate(checkOutDate)
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = adultsString,
                    onValueChange = {
                        adultsString = it
                        adultsError = false
                    },
                    label = { Text("Adults") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    isError = adultsError,
                    supportingText = {
                        if (adultsError) {
                            Text("At least one adult is required", color = MaterialTheme.colorScheme.error)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = childrenString,
                    onValueChange = { childrenString = it },
                    label = { Text("Children") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Rooms", fontSize = 14.sp)
                    Text("$numberOfRooms", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Travel for business?")
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = travelPurpose == "For sightseeing",
                    onClick = { travelPurpose = "For sightseeing" }
                )
                Text("For sightseeing")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = travelPurpose == "+₱150 For business with a meeting room",
                    onClick = { travelPurpose = "+₱150 For business with a meeting room" }
                )
                Text("+₱150 For business with a meeting room")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Which way to pay?")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(selected = paymentMethod == "Cash", onClick = { paymentMethod = "Cash" })
                Text("Cash")
                Spacer(modifier = Modifier.width(12.dp))
                RadioButton(
                    selected = paymentMethod == "Credit card",
                    onClick = { paymentMethod = "Credit card" }
                )
                Text("Credit card")
                Spacer(modifier = Modifier.width(12.dp))
                RadioButton(
                    selected = paymentMethod == "E-Pay",
                    onClick = { paymentMethod = "E-Pay" }
                )
                Text("E-Pay")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "₱ ${String.format("%.2f", finalPrice)}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = {
                        firstNameError = firstName.isBlank()
                        lastNameError = lastName.isBlank()
                        adultsError = (adultsString.toIntOrNull() ?: 0) < 1

                        if (firstNameError || lastNameError || adultsError) {
                            return@Button
                        }

                        if (parseDate(checkInDate) == null || parseDate(checkOutDate) == null) {
                            Toast.makeText(context, "Invalid date format", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (nights <= 0) {
                            Toast.makeText(context, "Check-out date must be after check-in date", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        showDialog = true
                    },
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Book now", fontSize = 18.sp)
                }
            }
        }
    }
}
