import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatherapp.WeatherViewModel
import api.Networkresponse
import api.WheatherModel

val LightBackground = Brush.verticalGradient(
    colors = listOf(Color(0xFFBBDEFB), Color(0xFF64B5F6))
)

val GreyBackground = Brush.verticalGradient(
    colors = listOf(Color(0xFF90A4AE), Color(0xFFCFD8DC))
)

val DarkBackground = Brush.verticalGradient(
    colors = listOf(Color(0xFF212121), Color(0xFF424242))
)

@Composable
fun Weatherp(viewModel: WeatherViewModel) {
    var city by remember { mutableStateOf("") }
    val weatherResult = viewModel.weatherResult.observeAsState()

    val condition = (weatherResult.value as? Networkresponse.Success)?.data?.current?.condition?.text ?: ""
    val backgroundGradient = when {
        condition.contains("sunny", true) || condition.contains("clear", true) -> LightBackground
        condition.contains("cloud", true) || condition.contains("mist", true) || condition.contains("overcast", true)
                || condition.contains("drizzle", true) || condition.contains("partly", true) -> GreyBackground
        condition.contains("rain", true) || condition.contains("thunder", true)
                || condition.contains("storm", true) || condition.contains("fog", true)
                || condition.contains("showers", true) -> DarkBackground
        else -> LightBackground
    }

    val isDarkCondition = backgroundGradient == DarkBackground
    val textColor = if (isDarkCondition) Color.White else Color.Black
    val subTextColor = if (isDarkCondition) Color.LightGray else Color.DarkGray

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Enter a City",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = city,
                onValueChange = { city = it },
                label = { Text("Search for a city", color = textColor) },
                textStyle = LocalTextStyle.current.copy(color = textColor),
                singleLine = true
            )
            IconButton(onClick = {
                viewModel.getdata(city)
            }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = textColor
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val result = weatherResult.value) {
            is Networkresponse.Error -> {
                Text(text = result.message, color = Color.Red, fontWeight = FontWeight.Bold)
            }
            Networkresponse.Loading -> {
                CircularProgressIndicator(color = textColor)
            }
            is Networkresponse.Success -> {
                WeatherDetails(result.data, isDarkCondition)
            }
            null -> {}
        }
    }
}

@Composable
fun WeatherDetails(data: WheatherModel, isDark: Boolean) {
    val textColor = if (isDark) Color.White else Color.Black
    val subTextColor = if (isDark) Color.LightGray else Color.DarkGray
    val cardColor = if (isDark) Color(0xFF37474F) else Color(0xFFBBDEFB)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location Icon",
                modifier = Modifier.size(32.dp),
                tint = textColor
            )
            Text(
                text = data.location.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = data.location.country,
                fontSize = 18.sp,
                color = subTextColor
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "${data.current.temp_c} ° C",
            fontSize = 52.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = textColor
        )

        AsyncImage(
            modifier = Modifier.size(150.dp),
            model = "https:${data.current.condition.icon}".replace("64x64", "128x128"),
            contentDescription = "Condition Icon"
        )

        Text(
            text = data.current.condition.text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = subTextColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    WeatherKeyVal("Humidity", "${data.current.humidity} %", textColor, subTextColor)
                    WeatherKeyVal("Wind", "${data.current.wind_kph} km/h", textColor, subTextColor)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    WeatherKeyVal("Wind Degree", data.current.wind_degree, textColor, subTextColor)
                    WeatherKeyVal("Rain", "${data.current.precip_mm} mm", textColor, subTextColor)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    WeatherKeyVal("Feels Like", "${data.current.feelslike_c} °C", textColor, subTextColor)
                    WeatherKeyVal("Wind Direction", data.current.wind_dir, textColor, subTextColor)
                }
            }
        }
    }
}

@Composable
fun WeatherKeyVal(key: String, value: String, color: Color, subColor: Color) {
    Column(
        modifier = Modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = key,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = subColor
        )
    }
}
