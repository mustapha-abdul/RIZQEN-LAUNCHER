package com.rizqen.city

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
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

private val Blue = Color(0xFF35A9D1)
private val DarkBlue = Color(0xFF197FA8)
private val Ink = Color(0xFF172B3A)
private val Muted = Color(0xFF82919B)
private val Pale = Color(0xFFEAF7FB)
private val Bg = Color(0xFFF5F8FA)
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

private enum class Tab { Home, Discover, Market, Inbox, Profile }

@Composable
private fun ConnectApp() {
    var tab by remember { mutableStateOf(Tab.Home) }
    var query by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    var composePost by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(notice) { notice?.let { snackbar.showSnackbar(it); notice = null } }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Bg, surface = Color.White, onSurface = Ink)) {
        Scaffold(containerColor = Bg, snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Tab.values().forEach { t ->
                        val icon = when(t) {
                            Tab.Home -> Icons.Default.Home
                            Tab.Discover -> Icons.Default.Explore
                            Tab.Market -> Icons.Default.Storefront
                            Tab.Inbox -> Icons.Default.ChatBubbleOutline
                            Tab.Profile -> Icons.Default.PersonOutline
                        }
                        NavigationBarItem(selected = tab == t, onClick = { tab = t }, icon = { Icon(icon, null) }, label = { Text(t.name, fontSize = 10.sp) })
                    }
                }
            },
            floatingActionButton = { if(tab == Tab.Home) FloatingActionButton(onClick = { composePost = true }, containerColor = Blue) { Icon(Icons.Default.Add, "Create update", tint = Color.White) } }
        ) { padding ->
            when(tab) {
                Tab.Home -> Home(Modifier.padding(padding), onDiscover = { tab = Tab.Discover }, onNotice = { notice = it })
                Tab.Discover -> Discover(Modifier.padding(padding), query, { query = it }, { notice = it })
                Tab.Market -> Market(Modifier.padding(padding), query, { query = it }, { notice = it })
                Tab.Inbox -> Empty(Modifier.padding(padding), "Your conversations", "Connect with business owners, suppliers and partners. Secure messaging will be added in a later phase.", Icons.Default.Forum)
                Tab.Profile -> Empty(Modifier.padding(padding), "Your RIZQEN profile", "Create your personal profile or business page and introduce your products and services.", Icons.Default.Person)
            }
        }
        if(composePost) {
            var draft by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { composePost = false }, title = { Text("Share a business update") },
                text = { Column { OutlinedTextField(value = draft, onValueChange = { draft = it }, placeholder = { Text("What is happening in your business?") }, minLines = 3); Text("Preview only — publishing is not connected yet.", color = Muted, fontSize = 11.sp) } },
                confirmButton = { TextButton(onClick = { composePost = false; notice = "Preview only — nothing was published." }) { Text("Done") } },
                dismissButton = { TextButton(onClick = { composePost = false }) { Text("Cancel") } })
        }
    }
}

@Composable
private fun Header(onNotice: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(43.dp).clip(CircleShape).background(Pale), contentAlignment = Alignment.Center) { Text("R", color = DarkBlue, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("RIZQEN CONNECT", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .5.sp)
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Blue, modifier = Modifier.size(13.dp)); Text("Nigeria • Connect nationwide", color = Muted, fontSize = 10.sp) }
        }
        IconButton(onClick = { onNotice("Notifications will be available when accounts are connected.") }) { BadgedBox(badge = { Badge(containerColor = Blue) }) { Icon(Icons.Default.NotificationsNone, "Notifications", tint = Ink) } }
    }
}

@Composable
private fun Home(modifier: Modifier, onDiscover: () -> Unit, onNotice: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header(onNotice) }
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text("Good morning", color = Muted, fontSize = 12.sp)
                Text("Grow your business network.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Discover businesses, people and opportunities across Nigeria.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(13.dp))
                Surface(onClick = onDiscover, color = Color.White, shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Search, null, tint = Muted); Spacer(Modifier.width(9.dp)); Text("Search here...", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f)); Icon(Icons.Default.Tune, null, tint = Blue) }
                }
            }
        }
        item {
            Column {
                Text("Explore categories", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 18.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(start = 18.dp, top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Agriculture", "Technology", "Fashion", "Real estate", "Manufacturing", "Retail").forEachIndexed { i, s ->
                        Surface(onClick = onDiscover, color = if(i == 0) Blue else Color.White, shape = RoundedCornerShape(20.dp), border = if(i == 0) null else androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                            Text(s, color = if(i == 0) Color.White else Ink, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }
        item { Heading("Featured businesses", "See all", onDiscover) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(start = 18.dp), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Featured("Arewa Agro Hub", "Agriculture • Kano", "Farm produce & supply", "AH", Color(0xFFDDF3E8))
                Featured("Luma Creative Studio", "Design • Abuja", "Branding & digital services", "LC", Color(0xFFE6EAFE))
                Featured("Nexa Tech Works", "Technology • Lagos", "Business technology", "NT", Color(0xFFFFEBD9))
            }
        }
        item { Heading("Latest network updates", "View feed", onDiscover) }
        items(listOf(
            Post("Northfield Agro Hub", "Agriculture • Kano", "Connecting farms and food retailers with dependable local supply networks.", "NA"),
            Post("Luma Creative Studio", "Design • Abuja", "Helping growing Nigerian businesses build stronger digital experiences.", "LC"),
            Post("Nexa Tech Works", "Technology • Lagos", "Open to partnerships with SMEs looking to improve their digital operations.", "NT")
        )) { PostCard(it, onNotice) }
        item { Note() }
    }
}

@Composable
private fun Heading(title: String, action: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        TextButton(onClick = click, contentPadding = PaddingValues(0.dp)) { Text(action, color = DarkBlue, fontSize = 11.sp) }
    }
}

@Composable
private fun Featured(name: String, meta: String, detail: String, initials: String, tint: Color) {
    Card(Modifier.width(245.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(tint), contentAlignment = Alignment.Center) { Text(initials, color = DarkBlue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) { Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(meta, color = Muted, fontSize = 10.sp) }
                Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(tint, Pale))), contentAlignment = Alignment.Center) { Icon(Icons.Default.Storefront, null, tint = DarkBlue.copy(alpha = .65f), modifier = Modifier.size(33.dp)) }
            Spacer(Modifier.height(9.dp))
            Text(detail, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("View business profile  ↗", color = DarkBlue, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
        }
    }
}

private data class Post(val name: String, val meta: String, val body: String, val initials: String)

@Composable
private fun PostCard(post: Post, onNotice: (String) -> Unit) {
    var liked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(39.dp).clip(CircleShape).background(Pale), contentAlignment = Alignment.Center) { Text(post.initials, color = DarkBlue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) { Text(post.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(post.meta, color = Muted, fontSize = 10.sp) }
                Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(16.dp))
                IconButton(onClick = { saved = !saved; onNotice(if(saved) "Saved in this preview." else "Removed from preview saves.") }) { Icon(if(saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null, tint = DarkBlue) }
            }
            Spacer(Modifier.height(9.dp))
            Text(post.body, color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(11.dp))
            Box(Modifier.fillMaxWidth().height(82.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Pale, Color(0xFFD8EDF5)))), contentAlignment = Alignment.Center) { Icon(Icons.Default.BusinessCenter, null, tint = DarkBlue.copy(alpha = .5f), modifier = Modifier.size(32.dp)) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { liked = !liked }) { Icon(if(liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if(liked) Color.Red else Muted); Text(if(liked) "Liked" else "Like", color = Muted, fontSize = 11.sp) }
                TextButton(onClick = { onNotice("Comments will be available when the feed service is connected.") }) { Icon(Icons.Default.ModeComment, null, tint = Muted); Text("Comment", color = Muted, fontSize = 11.sp) }
                Spacer(Modifier.weight(1f))
                Text("Connect", color = DarkBlue, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun Discover(modifier: Modifier, query: String, onQuery: (String) -> Unit, onNotice: (String) -> Unit) {
    val data = listOf("Arewa Agro Hub" to "Agriculture • Kano", "Luma Creative Studio" to "Design • Abuja", "Nexa Tech Works" to "Technology • Lagos", "GreenBasket Foods" to "Food supply • Kaduna", "BuildRight Ventures" to "Construction • Port Harcourt")
    Column(modifier.fillMaxSize()) {
        Column(Modifier.background(Color.White).padding(18.dp)) {
            Text("Discover businesses", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Find trusted connections across Nigeria.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(13.dp))
            OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search here...", fontSize = 12.sp) }, leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = { Icon(Icons.Default.MicNone, null, tint = Blue) }, singleLine = true, shape = RoundedCornerShape(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onNotice("Advanced filters will be connected with live search.") }) { Icon(Icons.Default.FilterList, null); Text("Filters") }
                Spacer(Modifier.weight(1f))
                Text("Recently added  ⌄", color = Muted, fontSize = 11.sp)
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Businesses", "Suppliers", "Investors", "Services").forEachIndexed { i, s ->
                    Surface(onClick = { onQuery("") }, color = if(i == 0) Blue else Pale, shape = RoundedCornerShape(20.dp)) { Text(s, color = if(i == 0) Color.White else DarkBlue, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) }
                }
            }
        }
        Text("Business results", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(18.dp))
        LazyColumn(contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(data.filter { it.first.contains(query, true) || it.second.contains(query, true) }) { (name, meta) ->
                Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable { onNotice("$name is sample content; live profiles are not connected yet.") }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(43.dp).clip(CircleShape).background(Pale), contentAlignment = Alignment.Center) { Text(name.take(2).uppercase(), color = DarkBlue, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) { Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp); Row(verticalAlignment = Alignment.CenterVertically) { Text(meta, color = Muted, fontSize = 10.sp); Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(13.dp)) } }
                            Icon(Icons.Default.BookmarkBorder, null, tint = Muted)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Pale).padding(11.dp), verticalAlignment = Alignment.CenterVertically) { Text("View business profile", color = DarkBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Icon(Icons.Default.ArrowForward, null, tint = DarkBlue) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Market(modifier: Modifier, query: String, onQuery: (String) -> Unit, onNotice: (String) -> Unit) {
    val categories = listOf("Products", "Services", "Supplier directory", "Wholesale & bulk", "Retail businesses", "Featured listings", "Business equipment", "Food & agriculture")
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("Marketplace", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Explore products and services from businesses.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search products or services...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(15.dp))
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories.filter { it.contains(query, true) }) { c ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.White).clickable { onNotice("$c will be available when marketplace services are connected.") }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Pale, shape = RoundedCornerShape(11.dp)) { Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Storefront, null, tint = DarkBlue) } }
                    Spacer(Modifier.width(12.dp)); Text(c, color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Icon(Icons.Default.ChevronRight, null, tint = Muted)
                }
            }
        }
    }
}

@Composable
private fun Empty(modifier: Modifier, title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(modifier.fillMaxSize().padding(25.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(78.dp).clip(CircleShape).background(Pale), contentAlignment = Alignment.Center) { Icon(icon, null, tint = DarkBlue, modifier = Modifier.size(36.dp)) }
        Spacer(Modifier.height(18.dp)); Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp)); Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(14.dp)); Text("Interface preview — live services are not connected yet.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Note() {
    Text("RIZQEN CONNECT • Visual interface preview. Business names and posts are illustrative. Accounts, live search, messaging and marketplace services are not connected yet.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
}
