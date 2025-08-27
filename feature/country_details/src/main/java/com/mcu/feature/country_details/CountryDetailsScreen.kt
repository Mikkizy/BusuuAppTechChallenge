package com.mcu.feature.country_details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.decode.SvgDecoder
import com.mcu.data.repository.model.Country
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryDetailsScreen(
    countryCode: String,
    onBackClick: () -> Unit,
    viewModel: CountryDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(countryCode) {
        viewModel.loadCountry(countryCode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = uiState.country?.name ?: "Country Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        )

        // Content
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                ErrorContent(
                    error = uiState.error ?: "Unknown Error",
                    onRetry = { viewModel.onRetryClicked(countryCode) }
                )
            }
            uiState.country != null -> {
                CountryDetailsContent(country = uiState.country!!)
            }
        }
    }
}

@Composable
private fun CountryDetailsContent(country: Country) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Flag
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(country.flag)
                    .decoderFactory(SvgDecoder.Factory())
                    .build(),
                contentDescription = "${country.name} flag",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Basic Information
        InfoSection(title = "Basic Information") {
            InfoRow(label = "Name", value = country.name)
            if (country.capital != null) {
                InfoRow(label = "Capital", value = country.capital ?: "Unknown Capital")
            }
            InfoRow(label = "Region", value = country.region)
            if (country.subregion != null) {
                InfoRow(label = "Subregion", value = country.subregion ?: "Unknown Subregion")
            }
            InfoRow(label = "Population", value = NumberFormat.getInstance().format(country.population))
        }

        // Country Codes
        InfoSection(title = "Country Codes") {
            InfoRow(label = "Alpha-2 Code", value = country.alpha2Code)
            InfoRow(label = "Alpha-3 Code", value = country.alpha3Code)
        }

        // Languages
        if (country.languages.isNotEmpty()) {
            InfoSection(title = "Languages") {
                country.languages.forEach { language ->
                    language.name?.let { name ->
                        InfoRow(
                            label = name,
                            value = language.nativeName ?: ""
                        )
                    }
                }
            }
        }

        // Currencies
        if (country.currencies.isNotEmpty()) {
            InfoSection(title = "Currencies") {
                country.currencies.forEach { currency ->
                    val currencyInfo = buildString {
                        currency.name?.let { append(it) }
                        currency.code?.let {
                            if (isNotEmpty()) append(" (")
                            append(it)
                            if (isNotEmpty() && !endsWith("(")) append(")")
                        }
                        currency.symbol?.let {
                            if (isNotEmpty()) append(" - ")
                            append(it)
                        }
                    }
                    if (currencyInfo.isNotEmpty()) {
                        InfoRow(label = "Currency", value = currencyInfo)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    if (value.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error: $error",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}