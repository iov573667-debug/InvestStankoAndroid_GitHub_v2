package ru.investstanko.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URLEncoder

private const val SITE = "https://investstanok.ru"
private const val MAIL = "investstanok@yandex.ru"
private const val PHONE = "+74951059370"

private val Navy = Color(0xFF082B4C)
private val Navy2 = Color(0xFF104B78)
private val Blue = Color(0xFF087FB5)
private val Cyan = Color(0xFF18B6D8)
private val Ink = Color(0xFF172B3D)
private val Muted = Color(0xFF65798A)
private val Paper = Color(0xFFF2F6F9)
private val Line = Color(0xFFE0E8EE)

private data class Category(val title: String, val subtitle: String, val url: String, val icon: String)
private data class Product(val name: String, val category: String, val model: String, val specs: String, val url: String)

private val categories = listOf(
    Category("Токарные станки", "Винторезные, карусельные, с ЧПУ", "$SITE/tokarnie-stanki/", "◉"),
    Category("Обрабатывающие центры", "Вертикальные, горизонтальные, портальные", "$SITE/obrabativayushchie-centri/", "▦"),
    Category("Фрезерные станки", "Вертикальные, горизонтальные, универсальные", "$SITE/catalogs/", "✣"),
    Category("Сверлильные станки", "Вертикальные, радиальные, настольные", "$SITE/catalogs/", "⊕"),
    Category("Расточные станки", "Горизонтально-расточные и координатные", "$SITE/catalogs/", "⌖"),
    Category("Шлифовальные станки", "Круглошлифовальные и плоскошлифовальные", "$SITE/catalogs/", "◌"),
    Category("Заточные станки", "Заточка инструмента и оснастки", "$SITE/catalogs/", "⌁"),
    Category("Режущий инструмент", "Резцы, фрезы, полотна и пилы", "$SITE/catalogs/", "⌁"),
    Category("Патроны и оснастка", "Патроны, тиски, поворотные столы", "$SITE/catalogs/", "⛭"),
    Category("Кузнечно-прессовое", "Прессы, молоты, листогибы", "$SITE/catalogs/", "▤"),
    Category("Ремонт и модернизация", "Капитальный ремонт, ЧПУ, наладка", "$SITE/", "⚙")
)

// Стартовый индекс составлен по опубликованным карточкам и разделам сайта компании.
// Полная индексация характеристик требует выгрузки каталога или API сайта.
private val products = listOf(
    Product("Патрон токарный 250 мм — 3-х кулачковый", "Патроны и оснастка", "250 мм", "Трёхкулачковый токарный патрон", "$SITE/"),
    Product("Головки автоматические УГ9326, УГ9321", "Патроны и оснастка", "УГ9326 / УГ9321", "Автоматические головки", "$SITE/"),
    Product("Вертикально-фрезерный станок FSS450MR", "Фрезерные станки", "FSS450MR", "Вертикально-фрезерный станок", "$SITE/"),
    Product("Радиально-сверлильный станок VR-50", "Сверлильные станки", "VR-50", "Радиально-сверлильный станок", "$SITE/"),
    Product("Вертикально-сверлильный станок 2С132", "Сверлильные станки", "2С132", "Вертикально-сверлильный станок", "$SITE/"),
    Product("Настольно-сверлильный станок ГС2112", "Сверлильные станки", "ГС2112", "Настольно-сверлильный станок", "$SITE/"),
    Product("Долбёжный станок ГД200", "Станки специализированные", "ГД200", "Долбёжный станок", "$SITE/"),
    Product("Токарно-винторезный станок 1В62Г", "Токарные станки", "1В62Г", "Длина обработки до 1500 мм; шпиндель 10–1400 об/мин; масса 2800 кг", "$SITE/tokarnie-stanki/"),
    Product("Токарно-винторезный станок ГС526У-01", "Токарные станки", "ГС526У-01", "Длина заготовки до 1500 мм; шпиндель 16–2000 об/мин", "$SITE/tokarnie-stanki/"),
    Product("Токарно-винторезный станок 16В20", "Токарные станки", "16В20", "Длина обработки до 1000 мм; шпиндель 10–1400 об/мин", "$SITE/tokarnie-stanki/"),
    Product("Токарно-карусельный станок 1516Ф3", "Токарные станки", "1516Ф3", "Диаметр обработки 1600 мм; масса заготовки до 6300 кг", "$SITE/tokarnie-stanki/"),
    Product("Портальный обрабатывающий центр GMF 2519T", "Обрабатывающие центры", "GMF 2519T", "Портальная конструкция", "$SITE/obrabativayushchie-centri/"),
    Product("Вертикальные обрабатывающие центры серии ХН", "Обрабатывающие центры", "серия ХН", "Стол 1700×800 мм; перемещения X/Y/Z — 1300×800×700 мм; нагрузка 2000 кг", "$SITE/obrabativayushchie-centri/"),
    Product("Вертикально-горизонтальный центр XH2415A", "Обрабатывающие центры", "XH2415A", "Стол 5500×2000 мм; нагрузка до 8000 кг; ISO 50", "$SITE/obrabativayushchie-centri/"),
    Product("Вертикальный обрабатывающий центр BYVER630", "Обрабатывающие центры", "BYVER630", "Стол 720×720 мм; заготовка до 1000 кг; магазин на 30 инструментов", "$SITE/vertikalnie-obrabativayushchie-centri/"),
    Product("Токарно-карусельный станок SKQ-12", "Токарные станки", "SKQ-12", "Диаметр обработки до 1500 мм; высота до 900 мм; масса 18000 кг", "$SITE/tokarnie-stanki/")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InvestStankoApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvestStankoApp() {
    var tab by remember { mutableStateOf("Главная") }
    var query by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var webPage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    val context = LocalContext.current

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Cyan, background = Paper, surface = Color.White)) {
        Scaffold(
            containerColor = Paper,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandMark(38)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("ИНВЕСТ-СТАНКО", color = Navy, fontWeight = FontWeight.Black, fontSize = 17.sp, letterSpacing = .4.sp)
                                Text("СТАНКИ • ОСНАСТКА • ИНСТРУМЕНТ", color = Blue, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { val i = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE")); context.startActivity(i) }) {
                            Icon(Icons.Default.Call, "Позвонить", tint = Blue)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    val nav = listOf(Triple("Главная", Icons.Default.Home, "Главная"), Triple("Каталог", Icons.Default.Category, "Каталог"), Triple("Поиск", Icons.Default.Search, "Поиск"), Triple("Контакты", Icons.Default.Mail, "Контакты"))
                    nav.forEach { (label, icon, key) ->
                        NavigationBarItem(selected = tab == key && webPage == null && selectedProduct == null,
                            onClick = { tab = key; webPage = null; selectedProduct = null },
                            icon = { Icon(icon, null) }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
            }
        ) { padding ->
            when {
                webPage != null -> WebPage(webPage!!.first, webPage!!.second, Modifier.padding(padding)) { webPage = null }
                selectedProduct != null -> ProductDetails(selectedProduct!!, favorites.contains(selectedProduct!!.model),
                    onFavorite = { favorites = if (favorites.contains(selectedProduct!!.model)) favorites - selectedProduct!!.model else favorites + selectedProduct!!.model },
                    onRequest = { sendRequest(context, selectedProduct!!) }, onWebsite = { webPage = selectedProduct!!.name to selectedProduct!!.url }, modifier = Modifier.padding(padding))
                else -> when (tab) {
                    "Главная" -> HomeScreen(query, { query = it; tab = "Поиск" }, onCategory = { webPage = it.title to it.url; }, onProduct = { selectedProduct = it }, modifier = Modifier.padding(padding))
                    "Каталог" -> CatalogScreen(onCategory = { webPage = it.title to it.url }, modifier = Modifier.padding(padding))
                    "Поиск" -> SearchScreen(query, { query = it }, onProduct = { selectedProduct = it }, onRequest = { sendRequest(context, it) }, onWebsite = { webPage = "Каталог сайта" to "$SITE/catalogs/" }, modifier = Modifier.padding(padding))
                    else -> ContactsScreen(modifier = Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun BrandMark(size: Int) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(Navy, Blue, Cyan))), contentAlignment = Alignment.Center) {
        Text("ИС", color = Color.White, fontWeight = FontWeight.Black, fontSize = (size * .34).sp, letterSpacing = (-1).sp)
    }
}

@Composable
private fun HomeScreen(query: String, onSearch: (String) -> Unit, onCategory: (Category) -> Unit, onProduct: (Product) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Navy, Navy2, Blue)))) {
                Column(Modifier.padding(20.dp)) {
                    Text("ИНЖЕНЕРНЫЕ РЕШЕНИЯ ДЛЯ ПРОИЗВОДСТВА", color = Color(0xFF8FE6F4), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Оборудование,\nкоторое работает на результат", color = Color.White, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(9.dp))
                    Text("Поставка станков • собственное производство • ремонт и модернизация", color = Color.White.copy(alpha = .88f), fontSize = 12.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(16.dp))
                    Surface(color = Cyan, shape = RoundedCornerShape(10.dp), modifier = Modifier.clickable { onSearch("") }) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Подобрать оборудование", color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ArrowForward, null, tint = Navy, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        item { SearchBox(query, { onSearch(it) }, compact = true) }
        item { SectionTitle("Каталог оборудования", "Основные направления поставок") }
        items(categories.take(6)) { c -> CategoryTile(c) { onCategory(c) } }
        item { SectionTitle("Популярные позиции", "Модели и оборудование с сайта компании") }
        items(products.take(6)) { p -> ProductTile(p, onClick = { onProduct(p) }) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoPill("30 лет", "на рынке", Modifier.weight(1f))
                InfoPill("90+", "сотрудников", Modifier.weight(1f))
                InfoPill("800+", "клиентов", Modifier.weight(1f))
            }
        }
        item { Text("Показатели и описание компании приведены по официальному сайту.", color = Muted, fontSize = 10.sp) }
    }
}

@Composable
private fun CatalogScreen(onCategory: (Category) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Каталог продукции", color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp); Text("Выберите направление оборудования", color = Muted, fontSize = 13.sp) }
        items(categories) { CategoryTile(it) { onCategory(it) } }
        item { Text("Полный перечень разделов и подкатегорий доступен на сайте компании.", color = Muted, fontSize = 11.sp); OutlinedButton(onClick = { onCategory(Category("Полный каталог", "Официальный сайт", "$SITE/catalogs/", "▦")) }, modifier = Modifier.fillMaxWidth()) { Text("Открыть полный каталог сайта") } }
    }
}

@Composable
private fun SearchScreen(query: String, onQuery: (String) -> Unit, onProduct: (Product) -> Unit, onRequest: (Product) -> Unit, onWebsite: () -> Unit, modifier: Modifier = Modifier) {
    val q = query.trim().lowercase()
    val results = remember(q) { if (q.isBlank()) products else products.filter { listOf(it.name, it.category, it.model, it.specs).any { s -> s.lowercase().contains(q) } } }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Поиск по каталогу", color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp); Text("Название, модель, артикул или характеристика", color = Muted, fontSize = 12.sp) }
        item { SearchBox(query, onQuery) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (q.isBlank()) "Популярные позиции" else "Найдено: ${results.size}", color = Navy, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Локальный индекс", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (results.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, tint = Blue, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp)); Text("В стартовом индексе совпадений нет", color = Navy, fontWeight = FontWeight.Bold)
                        Text("Откройте полный каталог сайта или отправьте запрос менеджеру — поможем подобрать модель.", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp)); Button(onClick = onWebsite) { Text("Открыть каталог сайта") }
                    }
                }
            }
        } else items(results) { p -> ProductTile(p, onClick = { onProduct(p) }, onRequest = { onRequest(p) }) }
        item {
            Surface(color = Color(0xFFE6F4F8), shape = RoundedCornerShape(14.dp)) {
                Text("Важно: поиск сейчас работает по стартовому индексу опубликованных карточек. Для полного поиска по всему каталогу и всем характеристикам потребуется подключить выгрузку каталога или API сайта.", modifier = Modifier.padding(13.dp), color = Navy, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun SearchBox(value: String, onValue: (String) -> Unit, compact: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Например, BYVER630 или патрон 250 мм", fontSize = 12.sp) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Blue) },
        trailingIcon = { if (value.isNotEmpty()) IconButton(onClick = { onValue("") }) { Icon(Icons.Default.Close, null) } },
        singleLine = true, shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Line),
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp))
}

@Composable
private fun CategoryTile(c: Category, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE8F5F9)), contentAlignment = Alignment.Center) {
                Text(c.icon, color = Blue, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(c.title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text(c.subtitle, color = Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            Icon(Icons.Default.ChevronRight, null, tint = Blue)
        }
    }
}

@Composable
private fun ProductTile(p: Product, onClick: () -> Unit, onRequest: (() -> Unit)? = null) {
    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(Navy, Blue))), contentAlignment = Alignment.Center) { Icon(Icons.Default.PrecisionManufacturing, null, tint = Color.White, modifier = Modifier.size(23.dp)) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name, color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp)
                    Text(p.category.uppercase(), color = Blue, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = .5.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
            if (p.specs.isNotBlank()) { Spacer(Modifier.height(9.dp)); Text(p.specs, color = Muted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            if (onRequest != null) { Spacer(Modifier.height(10.dp)); OutlinedButton(onClick = onRequest, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 7.dp)) { Icon(Icons.Default.MarkEmailRead, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Запросить цену", fontSize = 12.sp) } }
        }
    }
}

@Composable
private fun ProductDetails(p: Product, favorite: Boolean, onFavorite: () -> Unit, onRequest: () -> Unit, onWebsite: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text(p.category.uppercase(), color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); IconButton(onClick = onFavorite) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (favorite) Color(0xFFD94B62) else Blue) } }
        Text(p.name, color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 29.sp)
        Spacer(Modifier.height(16.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text("Модель / обозначение", color = Muted, fontSize = 11.sp)
                Text(p.model, color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(14.dp)); HorizontalDivider(color = Line); Spacer(Modifier.height(14.dp))
                Text("Информация", color = Muted, fontSize = 11.sp)
                Text(p.specs, color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Blue), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.Mail, null); Spacer(Modifier.width(8.dp)); Text("Запросить цену и условия") }
        OutlinedButton(onClick = onWebsite, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.Language, null); Spacer(Modifier.width(8.dp)); Text("Открыть раздел на сайте") }
        Text("Технические параметры и комплектность уточняются у менеджера. Информация в приложении — краткая карточка из опубликованных материалов сайта.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun ContactsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Контакты", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("ООО «Инвест-Станко»", color = Blue, fontWeight = FontWeight.Bold)
        ContactRow(Icons.Default.LocationOn, "Адрес", "141400, Московская область, г. Химки, ул. Спартаковская, д. 5/7, офис 4")
        ContactRow(Icons.Default.Call, "Телефоны", "+7 (495) 105-93-70\n+7 (495) 133-87-25")
        ContactRow(Icons.Default.Mail, "Электронная почта", MAIL)
        ContactRow(Icons.Default.Schedule, "Режим работы", "Пн–Пт: 8:00–17:00 (МСК)")
        Button(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE"))) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Call, null); Spacer(Modifier.width(8.dp)); Text("Позвонить в компанию") }
        OutlinedButton(onClick = { composeEmail(context, "", "Здравствуйте! Прошу связаться со мной по вопросу оборудования.") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Email, null); Spacer(Modifier.width(8.dp)); Text("Написать на почту") }
        OutlinedButton(onClick = { val i = Intent(Intent.ACTION_VIEW, Uri.parse(SITE)); context.startActivity(i) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Language, null); Spacer(Modifier.width(8.dp)); Text("Официальный сайт") }
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) { Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) { Icon(icon, null, tint = Blue); Spacer(Modifier.width(12.dp)); Column { Text(title, color = Muted, fontSize = 11.sp); Text(body, color = Navy, fontSize = 13.sp, fontWeight = FontWeight.Medium) } } }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) { Column { Text(title, color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp); Text(subtitle, color = Muted, fontSize = 11.sp) } }

@Composable
private fun InfoPill(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = modifier) { Column(Modifier.padding(11.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = Blue, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold); Text(label, color = Muted, fontSize = 10.sp) } }
}

@Suppress("DEPRECATION")
@Composable
private fun WebPage(title: String, url: String, modifier: Modifier = Modifier, onBack: () -> Unit) {
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Navy) }; Text(title, color = Navy, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        AndroidView(factory = { ctx -> WebView(ctx).apply { settings.javaScriptEnabled = true; settings.domStorageEnabled = true; webViewClient = WebViewClient(); loadUrl(url) } }, update = { if (it.url != url) it.loadUrl(url) }, modifier = Modifier.fillMaxSize())
    }
}

private fun sendRequest(context: android.content.Context, p: Product) {
    val subject = "Запрос цены: ${p.name}"
    val body = "Здравствуйте!\n\nПрошу сообщить стоимость, наличие и сроки поставки:\n\nОборудование: ${p.name}\nМодель: ${p.model}\nКатегория: ${p.category}\n\nПрошу связаться со мной.\n\nКонтактные данные:\n"
    composeEmail(context, subject, body)
}

private fun composeEmail(context: android.content.Context, subject: String, body: String) {
    val uri = Uri.parse("mailto:$MAIL?subject=${enc(subject)}&body=${enc(body)}")
    val intent = Intent(Intent.ACTION_SENDTO, uri)
    try { context.startActivity(Intent.createChooser(intent, "Отправить заявку по электронной почте")) }
    catch (_: Exception) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://mail.yandex.ru/compose?to=$MAIL&subject=${enc(subject)}&body=${enc(body)}"))) }
}

private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")
