package com.rizqen.city

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF268DB8)
private val Ink = Color(0xFF172B3A)
private val Muted = Color(0xFF718391)
private val Sky = Color(0xFFE7F5FA)
private val Back = Color(0xFFF5F8FA)
private val Line = Color(0xFFE8EEF1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(245,248,250)
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        setContent { ConnectApp() }
    }
}

private enum class Page(val title: String) { Home("Home"), Discover("Discover"), Market("Market"), Inbox("Inbox"), Profile("Profile") }

@Composable
private fun ConnectApp() {
    var page by remember { mutableStateOf(Page.Home) }
    var query by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snack.showSnackbar(it); message = null } }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Back, surface = Color.White, onSurface = Ink)) {
        Scaffold(
            containerColor = Back,
            snackbarHost = { SnackbarHost(snack) },
            topBar = {
                Column(Modifier.background(Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("RIZQEN", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            Text("CONNECT", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        }
                        Surface(color = Sky, shape = CircleShape, modifier = Modifier.size(42.dp).clickable { page = Page.Profile }) {
                            Box(contentAlignment = Alignment.Center) { Text("R", color = Blue, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                        }
                        IconButton(onClick = { message = "Notifications will be connected in a later phase." }) { Icon(Icons.Default.NotificationsNone, "Notifications", tint = Ink) }
                    }
                    Row(Modifier.padding(start = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Muted, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("EARLY PREVIEW  •  SAMPLE CONTENT", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                    HorizontalDivider(color = Line)
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Page.values().forEach { p ->
                        val icon = when(p) {
                            Page.Home -> Icons.Default.Home
                            Page.Discover -> Icons.Default.Explore
                            Page.Market -> Icons.Default.Storefront
                            Page.Inbox -> Icons.Default.ChatBubbleOutline
                            Page.Profile -> Icons.Default.PersonOutline
                        }
                        NavigationBarItem(selected = page == p, onClick = { page = p }, icon = { Icon(icon, p.title) }, label = { Text(p.title, fontSize = 10.sp) })
                    }
                }
            },
            floatingActionButton = {
                if (page == Page.Home) FloatingActionButton(onClick = { composer = true }, containerColor = Blue, contentColor = Color.White) { Icon(Icons.Default.Add, "Create update") }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when(page) {
                    Page.Home -> HomePage(onDiscover = { page = Page.Discover }, onMessage = { message = it })
                    Page.Discover -> BrowsePage("Discover businesses", "Search businesses, sectors and professionals", query, { query = it }, onMessage = { message = it })
                    Page.Market -> BrowsePage("Marketplace", "Explore product and service categories", query, { query = it }, onMessage = { message = it }, market = true)
                    Page.Inbox -> EmptyPage("Your business inbox", "Private and group messaging will be connected after the secure backend is ready.", Icons.Default.Forum)
                    Page.Profile -> EmptyPage("Your RIZQEN profile", "Account registration, personal profiles and business pages are planned for the authentication phase.", Icons.Default.Person)
                }
            }
        }
        if(composer) {
            var draft by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { composer = false }, title = { Text("Create an update") },
                text = { Column {
                    Text("Compose a business update preview.", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = draft, onValueChange = { draft = it }, placeholder = { Text("What would you like to share?") }, minLines = 3)
                    Text("Publishing is disabled until accounts and the feed service are connected.", color = Muted, fontSize = 10.sp)
                } },
                confirmButton = { TextButton(onClick = { composer = false; message = "Preview only — nothing was published." }) { Text("Done") } },
                dismissButton = { TextButton(onClick = { composer = false }) { Text("Cancel") } })
        }
    }
}

@Composable
private fun HomePage(onDiscover: () -> Unit, onMessage: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Text("Good morning", color = Muted, fontSize = 13.sp)
            Text("Grow your business network.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("Businesses", "Find partners", Icons.Default.Business, Modifier.weight(1f), onDiscover)
                SummaryTile("Opportunities", "Explore ideas", Icons.Default.Handshake, Modifier.weight(1f), onDiscover)
            }
        }
        item { Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Explore sectors", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onDiscover) { Text("See all") }
        } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SectorPill("Agriculture", Icons.Default.Eco, onDiscover)
                SectorPill("Technology", Icons.Default.Devices, onDiscover)
                SectorPill("Fashion", Icons.Default.Checkroom, onDiscover)
            }
        }
        item {
            Text("Network updates", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Illustrative sample posts", color = Muted, fontSize = 11.sp)
        }
        items(listOf(
            Triple("Northfield Agro Hub", "Agriculture • Kano", "Connecting farms and food retailers with dependable local supply networks."),
            Triple("Luma Creative Studio", "Design & technology • Abuja", "Helping growing Nigerian businesses build stronger digital experiences.")
        )) { post ->
            FeedCard(post.first, post.second, post.third, onMessage)
        }
        item { Footnote() }
    }
}

@Composable
private fun SummaryTile(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, click: () -> Unit) {
    Card(modifier.clickable { click() }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(15.dp)) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(12.dp))
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sub, color = Blue, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SectorPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, click: () -> Unit) {
    Surface(onClick = click, color = Color.White, shape = RoundedCornerShape(13.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun FeedCard(name: String, category: String, body: String, onMessage: (String) -> Unit) {
    var liked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Sky), contentAlignment = Alignment.Center) { Text(name.take(1), color = Blue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(category, color = Muted, fontSize = 10.sp)
                }
                Icon(Icons.Default.MoreHoriz, null, tint = Muted)
            }
            Spacer(Modifier.height(12.dp))
            Text(body, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(85.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Sky, Color(0xFFD9EAF1)))), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.BusinessCenter, null, tint = Blue.copy(alpha = .55f), modifier = Modifier.size(34.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { liked = !liked }) { Icon(if(liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if(liked) Color.Red else Muted); Text(if(liked) "Liked" else "Like") }
                TextButton(onClick = { onMessage("Comments require the live feed backend.") }) { Icon(Icons.Default.ModeComment, null); Text("Comment") }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { saved = !saved; onMessage(if(saved) "Saved in this preview session." else "Removed from preview saves.") }) { Icon(if(saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null, tint = Blue) }
            }
        }
    }
}

@Composable
private fun BrowsePage(title: String, subtitle: String, query: String, onQuery: (String) -> Unit, onMessage: (String) -> Unit, market: Boolean = false) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text(title, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(15.dp))
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search here...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(15.dp))
        Spacer(Modifier.height(14.dp))
        val categories = if(market) listOf("Products", "Services", "Supplier directory", "Featured listings", "Wholesale", "Retail") else listOf("Agriculture", "Technology", "Fashion & textiles", "Real estate", "Manufacturing", "Food & hospitality", "Transportation", "Education", "Construction", "Retail & wholesale")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories.filter { it.contains(query, true) }) { item ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White).clickable { onMessage("$item is a preview category. Live results are not connected.") }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Sky, shape = RoundedCornerShape(10.dp)) { Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) { Icon(if(market) Icons.Default.Storefront else Icons.Default.Business, null, tint = Blue) } }
                    Spacer(Modifier.width(12.dp))
                    Text(item, color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Muted)
                }
            }
            item { Footnote() }
        }
    }
}

@Composable
private fun EmptyPage(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(78.dp).clip(CircleShape).background(Sky), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue, modifier = Modifier.size(36.dp)) }
        Spacer(Modifier.height(18.dp))
        Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(16.dp))
        Text("This area is planned; it is not a working live service yet.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Footnote() {
    Text("RIZQEN CONNECT • Interface foundation only. Sample content; live accounts, messaging, marketplace data and backend services are not connected.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(vertical = 12.dp))
}
