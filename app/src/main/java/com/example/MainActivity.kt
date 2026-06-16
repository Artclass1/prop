package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.ui.theme.*
import com.example.ui.viewmodel.RealEstateViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: RealEstateViewModel = viewModel()
                val isActivated by viewModel.isActivated.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (!isActivated) {
                            OnboardingAndPaywallScreen(viewModel = viewModel)
                        } else {
                            MainApplicationScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

// Reusable custom Material 3 text field colors helper
@Composable
fun auraTextFieldColors(containerColor: Color = Obsidian): TextFieldColors {
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = BorderGrey,
        focusedContainerColor = containerColor,
        unfocusedContainerColor = containerColor
    )
}

@Composable
fun TabChoice(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) CarbonGrey else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) GoldAccent else TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OnboardingAndPaywallScreen(viewModel: RealEstateViewModel) {
    var keyInput by remember { mutableStateOf("") }
    val activationError by viewModel.activationError.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Payment States
    var activeTab by remember { mutableStateOf("card") } // "card", "gpay", "bank"

    // Card states
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCVV by remember { mutableStateOf("") }

    // Gpay states
    var showGpaySheet by remember { mutableStateOf(false) }

    // Bank Link states
    var selectedBank by remember { mutableStateOf("") }
    var bankUsername by remember { mutableStateOf("") }
    var bankPassword by remember { mutableStateOf("") }
    var showSmsVerification by remember { mutableStateOf(false) }
    var smsInput by remember { mutableStateOf("") }

    // Shared processing simulation state
    var isProcessingPayment by remember { mutableStateOf(false) }
    var processingStateMsg by remember { mutableStateOf("") }
    var progressVal by remember { mutableStateOf(0f) }

    // Expandable Key Option state
    var showAlternativeKeyOption by remember { mutableStateOf(false) }

    fun triggerSimulation(methodName: String) {
        scope.launch {
            isProcessingPayment = true
            progressVal = 0.1f
            processingStateMsg = "Connecting to Secure $methodName Gateway..."
            kotlinx.coroutines.delay(800)

            progressVal = 0.4f
            processingStateMsg = "Authorizing transaction via 256-bit AES..."
            kotlinx.coroutines.delay(1000)

            progressVal = 0.7f
            processingStateMsg = "Securing premium licensing buffers..."
            kotlinx.coroutines.delay(900)

            progressVal = 0.9f
            processingStateMsg = "Generating cryptographic node signatures..."
            kotlinx.coroutines.delay(700)

            progressVal = 1.0f
            processingStateMsg = "License Key approved!"
            kotlinx.coroutines.delay(500)

            viewModel.activateDirectly()
            isProcessingPayment = false
            Toast.makeText(context, "Welcome to AURA Premium. All terminal nodes unlocked.", Toast.LENGTH_LONG).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_mansion_background),
            contentDescription = "Background Asset",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.6f),
                            Color.Black.copy(alpha = 0.9f),
                            Color.Black.copy(alpha = 1.0f)
                        ),
                        startY = 0.0f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Luxury Lock",
                        tint = GoldAccent,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "AURA",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 6.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                Text(
                    text = "DECENTRALIZED ESTATE TERMINAL",
                    color = GoldAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Sovereign Node #24901 • Secure Payment Gateway",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // High Fidelity Paywall Screen Card container
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalDark.copy(alpha = 0.92f)),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(DarkGold, BorderGrey))),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Lock Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(PremiumRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SECURE PROTOCOL LOCKED",
                            color = PremiumRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = "Access to Elite Luxury Estates, Global Sovereign Listings, and your Sovereign AI-Powered Agent requires an active licensing seat.",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // HIGH-VALUE INSTITUTIONAL ACQUISITION CARD
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Obsidian),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(DarkGold, GoldAccent))),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Offer Symbol",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SOVEREIGN MERGER & ACQUISITION",
                                    color = GoldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }

                            Text(
                                text = "Acquire the full premium sovereign build, custom asset licenses, multi-modal local-first system layers, and integrated AI capabilities. Absolute IP transfer protocol.",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "FULL BUYOUT VALUE",
                                        color = TextMuted,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "$1,000,000 USD",
                                        color = GoldAccent,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(GoldAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "ACQUISITION READY",
                                        color = GoldAccent,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Instagram CTA
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/artclassinvest/"))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Opening Instagram Link failed. Check internet.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumRed, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = "INSTAGRAM",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                // Email CTA
                                Button(
                                    onClick = {
                                        try {
                                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("mailto:artclassstudio11@gmail.com")
                                                putExtra(Intent.EXTRA_SUBJECT, "Aura Real Estate Platform Acquisition Proposal")
                                                putExtra(Intent.EXTRA_TEXT, "Hello,\n\nWe are interested in acquiring the Aura Real Estate platform, source code repository, and AI technologies for the requested $1,000,000 USD valuation.\n\nPlease provide more details.")
                                            }
                                            context.startActivity(emailIntent)
                                        } catch (e: Exception) {
                                            try {
                                                // web fallback
                                                val webMailIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mail.google.com/mail/?view=cm&fs=1&to=artclassstudio11@gmail.com&su=Aura%20Acquisition%20Inquiry"))
                                                context.startActivity(webMailIntent)
                                            } catch (ex: Exception) {
                                                Toast.makeText(context, "Direct Email Client not setup. Contact: artclassstudio11@gmail.com", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PureBlack),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = "OFFICIAL EMAIL",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // PREMIUM PRIVATE REPO BADGE
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldAccent.copy(alpha = 0.08f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PAID PRIVATE REPOSITORY CODES",
                                    color = GoldAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "Licensing options grant immediate, exclusive access to our private GitHub repository. Perfect for builders and enterprise clients mapping out bespoke custom code overrides & secure local compilations.",
                                color = SoftGold,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // GENUINE CHANNELS TABS SELECTOR
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black, shape = RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TabChoice(
                            label = "Card Pay",
                            selected = activeTab == "card",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = "card" }
                        TabChoice(
                            label = "Google Pay",
                            selected = activeTab == "gpay",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = "gpay" }
                        TabChoice(
                            label = "Bank ACH",
                            selected = activeTab == "bank",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = "bank" }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // SUB-SCREENS ACCORDING TO TABS
                    when (activeTab) {
                        "card" -> {
                            // VISA DEBIT CARD PREVIEW LAYOUT
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Obsidian),
                                border = BorderStroke(1.dp, DarkGold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                    // Background design lines
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .align(Alignment.BottomEnd)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        DarkGold.copy(alpha = 0.2f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )

                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "AURA PRESTIGE DEBIT",
                                                color = SoftGold,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            )
                                            // Visa symbol lookalike
                                            Text(
                                                text = "VISA",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }

                                        // Gold chip
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp, 18.dp)
                                                .background(GoldAccent, shape = RoundedCornerShape(3.dp))
                                        )

                                        // Card number
                                        val displayNum = if (cardNumber.isEmpty()) {
                                            "•••• •••• •••• ••••"
                                        } else {
                                            cardNumber.chunked(4).joinToString(" ").padEnd(19, '•')
                                        }
                                        Text(
                                            text = displayNum,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 2.sp
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (cardName.isEmpty()) "CARDHOLDER NAME" else cardName.uppercase(),
                                                color = TextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 180.dp)
                                            )
                                            val displayExpiry = if (cardExpiry.length >= 2) {
                                                "${cardExpiry.substring(0, 2)}/${cardExpiry.substring(2)}"
                                            } else {
                                                cardExpiry.padEnd(2, '•') + "/••"
                                            }
                                            Text(
                                                text = displayExpiry,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // INPUT FIELDS
                            OutlinedTextField(
                                value = cardNumber.chunked(4).joinToString(" "),
                                onValueChange = { input ->
                                    val clean = input.filter { it.isDigit() }
                                    if (clean.length <= 16) {
                                        cardNumber = clean
                                    }
                                },
                                label = { Text("Card Number", color = TextMuted) },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = auraTextFieldColors(Obsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            )

                            OutlinedTextField(
                                value = cardName,
                                onValueChange = { if (it.length <= 32) cardName = it },
                                label = { Text("Cardholder Name", color = TextMuted) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = GoldAccent) },
                                singleLine = true,
                                colors = auraTextFieldColors(Obsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = if (cardExpiry.length >= 2) {
                                        "${cardExpiry.substring(0, 2)}" + if (cardExpiry.length > 2) "/${cardExpiry.substring(2)}" else ""
                                    } else {
                                        cardExpiry
                                    },
                                    onValueChange = { input ->
                                        val clean = input.filter { it.isDigit() }
                                        if (clean.length <= 4) {
                                            cardExpiry = clean
                                        }
                                    },
                                    label = { Text("Expiry (MM/YY)", color = TextMuted) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = auraTextFieldColors(Obsidian),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = cardCVV,
                                    onValueChange = { input ->
                                        val clean = input.filter { it.isDigit() }
                                        if (clean.length <= 3) {
                                            cardCVV = clean
                                        }
                                    },
                                    label = { Text("CVV", color = TextMuted) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = auraTextFieldColors(Obsidian),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (cardNumber.length < 16 || cardExpiry.length < 4 || cardCVV.length < 3) {
                                        Toast.makeText(context, "Please write complete credit card details.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        triggerSimulation("Vault Card Debit")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PureBlack),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "SECURE PAY $49.00 USD",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        "gpay" -> {
                            // GOOGLE PAY OPTIONS
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Debited instantly from linked cards inside your Google Wallet. Fast verification 🔒",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                // Custom styled premium Google pay button
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp)
                                        .clickable { showGpaySheet = true }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "G Pay",
                                            color = Color.Black,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.SansSerif
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Buy with",
                                            color = Color.Black.copy(alpha = 0.7f),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Supports American Express, Visa, Mastercard, Discover",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        "bank" -> {
                            // DIRECT BANK LINK PLAID STYLE
                            if (selectedBank.isEmpty()) {
                                Text(
                                    text = "Select your banking institution to link a secure direct electronic fund transfer (EFT):",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                val premiumBanks = listOf(
                                    "Chase Bank",
                                    "Bank of America",
                                    "Wells Fargo",
                                    "Citibank",
                                    "Deutsche Bank Private Account"
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    premiumBanks.forEach { bank ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black, shape = RoundedCornerShape(8.dp))
                                                .border(1.dp, BorderGrey, shape = RoundedCornerShape(8.dp))
                                                .clickable { selectedBank = bank }
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(GoldAccent, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = bank, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(text = "LINK", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                // Sub-page for selected bank credentials entry
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = selectedBank.uppercase(), color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Change",
                                            color = TextMuted,
                                            fontSize = 11.sp,
                                            modifier = Modifier.clickable { selectedBank = "" }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (!showSmsVerification) {
                                        Text(
                                            text = "Enter online account credentials to retrieve routing codes and register authorization context.",
                                            color = TextMuted,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        OutlinedTextField(
                                            value = bankUsername,
                                            onValueChange = { bankUsername = it },
                                            label = { Text("Online ID / Username", color = TextMuted) },
                                            singleLine = true,
                                            colors = auraTextFieldColors(Obsidian),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        )

                                        OutlinedTextField(
                                            value = bankPassword,
                                            onValueChange = { bankPassword = it },
                                            label = { Text("Security Shield Password", color = TextMuted) },
                                            singleLine = true,
                                            colors = auraTextFieldColors(Obsidian),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        )

                                        Button(
                                            onClick = {
                                                if (bankUsername.isEmpty() || bankPassword.isEmpty()) {
                                                    Toast.makeText(context, "Fill online bank credentials to authenticate.", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    showSmsVerification = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PureBlack),
                                            modifier = Modifier.fillMaxWidth().height(45.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("AUTHENTICATE SECURELY", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    } else {
                                        // 2-Factor SMS Verification step
                                        Text(
                                            text = "We sent a 6-digit confirmation key to +1 (•••) •••-4902 to guarantee electronic contract setup:",
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        // Quick code pasting button
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 8.dp)
                                                .clickable { smsInput = "418029" },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Info, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Simulated Code received: 418029 (Click to Paste)", color = GoldAccent, fontSize = 11.sp)
                                        }

                                        OutlinedTextField(
                                            value = smsInput,
                                            onValueChange = { smsInput = it },
                                            label = { Text("6-Digit Verification Code", color = TextMuted) },
                                            singleLine = true,
                                            colors = auraTextFieldColors(Obsidian),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        )

                                        Button(
                                            onClick = {
                                                if (smsInput.trim() == "418029" || smsInput.length >= 4) {
                                                    triggerSimulation("Bank Transfer via Plaid Secure")
                                                } else {
                                                    Toast.makeText(context, "Enter the correct security code.", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PureBlack),
                                            modifier = Modifier.fillMaxWidth().height(45.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("VERIFY & LINK ACCOUNT", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔒 Secure 256-Bit SSL Gateway Node Encryption",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Diagnostic Footnotes / Backwards Compatibility Panel
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Did you receive a custom server signature token?",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable { showAlternativeKeyOption = !showAlternativeKeyOption }
                        .padding(4.dp)
                )

                AnimatedVisibility(visible = showAlternativeKeyOption) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = keyInput,
                            onValueChange = { keyInput = it },
                            label = { Text("Alternative Key Signature Code", color = TextMuted) },
                            singleLine = true,
                            colors = auraTextFieldColors(Obsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("activation_input"),
                            shape = RoundedCornerShape(10.dp),
                            isError = activationError != null,
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = "Key Icon", tint = GoldAccent)
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done,
                                keyboardType = KeyboardType.Ascii
                            )
                        )

                        if (activationError != null) {
                            Text(
                                text = activationError ?: "",
                                color = PremiumRed,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(top = 4.dp, start = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bypass Reference Key:",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "AURA-SECURE-2026",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { keyInput = "AURA-SECURE-2026" }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (viewModel.verifyActivationCode(keyInput)) {
                                    Toast.makeText(context, "Local key buffer approved.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PureBlack),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("VALIDATE LOCAL DECRYPT KEY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // BIOMETRIC GPAY DIALOG SHEET (Bottom Sheet simulation popup Overlay)
        if (showGpaySheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .clickable { showGpaySheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                // Bottom Sheet Container
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {} // block clicks falling through
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp, 4.dp)
                                .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "G Pay",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier
                                    .clickable { showGpaySheet = false }
                                    .size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Aura Real Estate Nodes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Premium Sovereign Access Mode", color = TextMuted, fontSize = 12.sp)
                            }
                            Text(text = "$49.00 / mo", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black, shape = RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = "Amex Platinum Premium (•••• 9811)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "artclassstudio11@gmail.com", color = TextMuted, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Large Fingerprint Interactive icon trigger
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(GoldAccent.copy(alpha = 0.15f), CircleShape)
                                .border(2.dp, GoldAccent, CircleShape)
                                .clickable {
                                    showGpaySheet = false
                                    triggerSimulation("Google Pay Biometrics")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock, // Standard lock to symbolize biometric verification
                                contentDescription = "Touch Sensor",
                                tint = GoldAccent,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "TAP LOCK TO SIMULATE BIOMETRIC AUTHORIZATION",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }
        }

        // FULL TERMINAL SECURITY AUTH PROCESSING OVERLAY
        if (isProcessingPayment) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = GoldAccent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(54.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "AURA CRYPTOGRAPHIC VAULT",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = processingStateMsg,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    LinearProgressIndicator(
                        progress = progressVal,
                        color = GoldAccent,
                        trackColor = BorderGrey,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun MainApplicationScreen(viewModel: RealEstateViewModel) {
    var currentTab by remember { mutableStateOf("chat") }
    
    Column(modifier = Modifier.fillMaxSize().background(PureBlack)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian)
                .border(width = 0.5.dp, color = BorderGrey, shape = RoundedCornerShape(0.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Shield",
                    tint = GoldAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AURA PRESTIGE",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        text = "AES-256 Offline Ledger",
                        color = AccentGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SECURE NODE",
                        color = AccentGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { viewModel.logoutLock() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Relock App",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1.0f)) {
            when (currentTab) {
                "chat" -> AuraChatScreen(viewModel = viewModel)
                "listings" -> LocalListingsScreen(viewModel = viewModel)
                "manual_add" -> ManualAddListingScreen(viewModel = viewModel, onComplete = { currentTab = "listings" })
                "privacy_guard" -> PrivacyGuardSettingsScreen(viewModel = viewModel)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian)
                .border(width = 0.5.dp, color = BorderGrey, shape = RoundedCornerShape(0.dp))
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Default.Person,
                label = "Agent Chat",
                selected = currentTab == "chat",
                onClick = { currentTab = "chat" }
            )
            NavItem(
                icon = Icons.Default.Home,
                label = "Local Vault",
                selected = currentTab == "listings",
                onClick = { currentTab = "listings" }
            )
            NavItem(
                icon = Icons.Default.Add,
                label = "Manual List",
                selected = currentTab == "manual_add",
                onClick = { currentTab = "manual_add" }
            )
            NavItem(
                icon = Icons.Default.Lock,
                label = "Crypt Lock",
                selected = currentTab == "privacy_guard",
                onClick = { currentTab = "privacy_guard" }
            )
        }
    }
}

@Composable
fun RowScope.NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1.0f)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) GoldAccent else TextMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (selected) Color.White else TextMuted,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun AuraChatScreen(viewModel: RealEstateViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isAuraLoading by viewModel.isAuraLoading.collectAsState()
    var rawInputText by remember { mutableStateOf("") }
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }

    LaunchedEffect(messages.size, isAuraLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(message = msg)
            }

            if (isAuraLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(bottomEnd = 12.dp, topStart = 12.dp, topEnd = 12.dp))
                                .background(CharcoalDark)
                                .border(0.5.dp, GoldAccent.copy(alpha = 0.2f), RoundedCornerShape(bottomEnd = 12.dp, topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = GoldAccent,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Aura decrypting listings...",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian)
                .border(width = 0.5.dp, color = BorderGrey, shape = RoundedCornerShape(0.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Multi Language Support",
                    tint = GoldAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Aura automatically translates & extracts details in any language.",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val context = LocalContext.current
            IconButton(
                onClick = {
                    val talkSamples = listOf(
                        "I want to sell my luxury Penthouse in Berlin, contact me at +49-170-0199 for 1.8 Million Euros, has 3 bedrooms and huge terrace.",
                        "List a cozy 1 BHK apartment in Mumbai Bandra for 1.5 Crores Rupees, with 1 bathroom, contact listing agent Raj at 9820012345.",
                        "Se alquila apartamento de lujo en Madrid, 2 baños, 3 habitaciones, precio $3000 al mes, contacto ana@exclusives.es"
                    )
                    rawInputText = talkSamples.random()
                    Toast.makeText(context, "Voice simulation captured & transcribed.", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CarbonGrey)
            ) {
                Text(
                    text = "TALK",
                    color = GoldAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = rawInputText,
                onValueChange = { rawInputText = it },
                placeholder = { Text("List property or search local DB...", color = TextMuted, fontSize = 14.sp) },
                singleLine = false,
                maxLines = 4,
                colors = auraTextFieldColors(CharcoalDark),
                modifier = Modifier
                    .weight(1.0f)
                    .testTag("chat_text_input"),
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (rawInputText.trim().isNotEmpty()) {
                        viewModel.sendMessage(rawInputText)
                        rawInputText = ""
                    }
                },
                enabled = rawInputText.trim().isNotEmpty() && !isAuraLoading,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (rawInputText.trim().isNotEmpty()) GoldAccent else CarbonGrey)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Secure Message",
                    tint = if (rawInputText.trim().isNotEmpty()) PureBlack else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == "USER"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(
                    if (isUser) RoundedCornerShape(
                        topStart = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    ) else RoundedCornerShape(
                        topEnd = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                )
                .background(if (isUser) CarbonGrey else Obsidian)
                .border(
                    width = 0.5.dp,
                    color = if (isUser) GoldAccent.copy(alpha = 0.3f) else BorderGrey,
                    shape = if (isUser) RoundedCornerShape(
                        topStart = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    ) else RoundedCornerShape(
                        topEnd = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isUser) "NODE CLOUD" else "AURA CORE",
                        color = if (isUser) GoldAccent else TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    
                    Text(
                        text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(message.timestamp)),
                        color = TextMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.message,
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun LocalListingsScreen(viewModel: RealEstateViewModel) {
    val listings by viewModel.listings.collectAsState()
    var selectedListingForDetail by remember { mutableStateOf<Listing?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DECENTRALIZED VAULT",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Real-time locally secured real estate listings",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CarbonGrey)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${listings.size} ASSETS",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (listings.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Empty",
                        tint = TextMuted,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "DATABASE SECURED & EMPTY",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tell Aura in the chat to list some properties instantly\nor use the Manual List screen to inject files.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1.0f)
                        .padding(horizontal = 12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listings) { item ->
                        ListingGridCard(listing = item, onClick = { selectedListingForDetail = item })
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = selectedListingForDetail != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
            exit = fadeOut()
        ) {
            selectedListingForDetail?.let { currentItem ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f))
                        .clickable { selectedListingForDetail = null }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(CharcoalDark)
                            .clickable(enabled = false) {}
                            .border(width = 0.5.dp, color = BorderGrey, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GoldAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = currentItem.propertyType.uppercase(),
                                        color = GoldAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                }

                                IconButton(onClick = { selectedListingForDetail = null }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Detail", tint = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = currentItem.title,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = currentItem.location,
                                color = TextMuted,
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = currentItem.price,
                                color = GoldAccent,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = BorderGrey, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "PROPERTY SPECIFICATIONS",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                SpecItem(icon = Icons.Default.Info, label = "${currentItem.bedrooms} Bedrooms")
                                Spacer(modifier = Modifier.width(24.dp))
                                SpecItem(icon = Icons.Default.Info, label = "${currentItem.bathrooms} Bathrooms")
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "DESCRIPTION",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = currentItem.description,
                                color = TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = BorderGrey, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "SECURE AGENT & OWNER INFO",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Obsidian)
                                    .border(1.dp, BorderGrey, RoundedCornerShape(12.dp))
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Owner Profile",
                                    tint = TextMuted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentItem.sellerName,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = currentItem.sellerContact,
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedButton(
                                onClick = {
                                    viewModel.deleteListing(currentItem.id)
                                    selectedListingForDetail = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumRed),
                                border = BorderStroke(1.dp, PremiumRed.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Trash", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("WIPE ASSET FROM SECURE LEDGER")
                            }

                            Spacer(modifier = Modifier.height(30.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListingGridCard(listing: Listing, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Obsidian),
        border = BorderStroke(0.5.dp, BorderGrey),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(CharcoalDark)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Property Logo",
                        tint = GoldAccent.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = listing.propertyType.uppercase(),
                        color = GoldAccent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = listing.location,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 110.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = listing.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Bed", tint = TextMuted, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "${listing.bedrooms} BR", color = TextMuted, fontSize = 10.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Bath", tint = TextMuted, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "${listing.bathrooms} BA", color = TextMuted, fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderGrey, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = listing.price,
                    color = GoldAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun SpecItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = label, tint = GoldAccent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ManualAddListingScreen(viewModel: RealEstateViewModel, onComplete: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Apartment") }
    var bedrooms by remember { mutableStateOf("2") }
    var bathrooms by remember { mutableStateOf("2") }
    var sellerName by remember { mutableStateOf("") }
    var sellerContact by remember { mutableStateOf("") }

    val typesList = listOf("Apartment", "Villa", "Commercial", "Penthouse", "Plot")
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "ADD PROJECT TO APPLICATION",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "Direct secure upload of portfolio items",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Property Title", color = TextMuted) },
            singleLine = true,
            colors = auraTextFieldColors(Obsidian),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (e.g. $450K)", color = TextMuted) },
                singleLine = true,
                colors = auraTextFieldColors(Obsidian),
                modifier = Modifier.weight(1.0f),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location Address", color = TextMuted) },
                singleLine = true,
                colors = auraTextFieldColors(Obsidian),
                modifier = Modifier.weight(1.0f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "PROPERTY TYPE", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            typesList.forEach { category ->
                val selected = type == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) GoldAccent else CarbonGrey)
                        .clickable { type = category }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        color = if (selected) PureBlack else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = bedrooms,
                onValueChange = { bedrooms = it },
                label = { Text("Bedrooms", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = auraTextFieldColors(Obsidian),
                modifier = Modifier.weight(1.0f),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedTextField(
                value = bathrooms,
                onValueChange = { bathrooms = it },
                label = { Text("Bathrooms", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = auraTextFieldColors(Obsidian),
                modifier = Modifier.weight(1.0f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Exquisite Description", color = TextMuted) },
            singleLine = false,
            minLines = 3,
            colors = auraTextFieldColors(Obsidian),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "SECURE SELLER DECRYPTION LABELS", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = sellerName,
            onValueChange = { sellerName = it },
            label = { Text("Seller Full Name", color = TextMuted) },
            singleLine = true,
            colors = auraTextFieldColors(Obsidian),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = sellerContact,
            onValueChange = { sellerContact = it },
            label = { Text("Secure Contact (Signal Node or e-mail)", color = TextMuted) },
            singleLine = true,
            colors = auraTextFieldColors(Obsidian),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isNotEmpty() && price.isNotEmpty() && location.isNotEmpty()) {
                    viewModel.addNewListingManual(
                        title = title,
                        description = description,
                        price = price,
                        location = location,
                        type = type,
                        bedrooms = bedrooms.toIntOrNull() ?: 0,
                        bathrooms = bathrooms.toIntOrNull() ?: 0,
                        seller = if (sellerName.isEmpty()) "Anonymous Agent" else sellerName,
                        contact = if (sellerContact.isEmpty()) "Secure Aura Relay" else sellerContact
                    )
                    Toast.makeText(context, "Asset successfully registered to db.", Toast.LENGTH_SHORT).show()
                    onComplete()
                } else {
                    Toast.makeText(context, "Please configure mandatory title, price & location fields.", Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldAccent,
                contentColor = PureBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("add_property_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "COMMIT RESOURCE TO LEDGER",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun PrivacyGuardSettingsScreen(viewModel: RealEstateViewModel) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "DECENTRALIZED ENCRYPTION GUARD",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "Anonymized sandbox environment tools",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Obsidian),
            border = BorderStroke(1.dp, BorderGrey),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "CURRENT SECURE PARAMETERS", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(14.dp))

                ParamRow(label = "Network Status", value = "Online Secure Node")
                ParamRow(label = "Data Isolation", value = "100% Client-Side SQLite")
                ParamRow(label = "AI Tunneling", value = "Secure TLS/SSL Enclave")
                ParamRow(label = "Signature Token", value = "0x89A...F001D")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "RESOURCES WIPE MANAGEMENT", color = PremiumRed, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "In case of terminal confiscation or custom sweeps, trigger a complete database wipe. This physically zero-fills the local room database instances.",
            color = TextMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.clearAllData()
                Toast.makeText(context, "Full dynamic database zero-filled successfully.", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkColorWipeContainer,
                contentColor = PremiumRed
            ),
            border = BorderStroke(1.dp, PremiumRed.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Wipe DB", tint = PremiumRed)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "ZERO-FILL DATABASE LOGS", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = BorderGrey)
        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "RE-LOCK LICENSE GATE", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Locks the app down immediately. Subscription key will need to be re-entered to gain access to files.",
            color = TextMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.logoutLock()
                Toast.makeText(context, "Crypto lockdown complete.", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = CarbonGrey,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Lock, contentDescription = "Reset Key", tint = GoldAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "PERFORM IMMEDIATE LOCKDOWN", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

val DarkColorWipeContainer = Color(0xFF1E0C0E)

@Composable
fun ParamRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(text = value, color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
