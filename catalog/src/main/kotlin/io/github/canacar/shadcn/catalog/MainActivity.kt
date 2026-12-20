package io.github.canacar.shadcn.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.canacar.shadcn.components.*
import io.github.canacar.shadcn.theme.ShadcnColors
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.semibold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.composables.icons.lucide.R as L
import java.time.LocalDate
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Catalog() }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = ShadcnTheme.typography.lg.semibold)
        content()
        Separator(Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun Catalog() {
    var dark by remember { mutableStateOf(false) }
    ShadcnTheme(colors = if (dark) ShadcnColors.dark() else ShadcnColors.light()) {
        val toasts = rememberToastState()
        var refreshing by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        Box(Modifier.fillMaxSize().background(ShadcnTheme.colors.background)) {
            PullToRefresh(refreshing, { scope.launch { refreshing = true; delay(1500); refreshing = false } }, Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("shadcn-compose", Modifier.weight(1f), style = ShadcnTheme.typography.xl2.semibold)
                        Label("Dark")
                        Switch(dark, { dark = it }, contentDescription = "Dark mode")
                    }
                    Actions(toasts)
                    Forms()
                    Dates()
                    DisplayItems()
                    Overlays(toasts)
                    StructureItems()
                }
            }
            Toaster(toasts)
        }
    }
}

@Composable
private fun Actions(toasts: ToastState) = Section("Button") {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button("Default", { toasts.success("Saved", "Your changes were saved.") })
        Button("Secondary", {}, variant = ButtonVariant.Secondary)
        Button("Outline", {}, variant = ButtonVariant.Outline)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button("Destructive", { toasts.error("Failed", "Something went wrong.") }, variant = ButtonVariant.Destructive)
        Button("Ghost", {}, variant = ButtonVariant.Ghost)
        Button("Link", {}, variant = ButtonVariant.Link)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button("Loading", {}, loading = true)
        Button("Small", {}, size = ButtonSize.Sm, leadingIcon = lucide(L.drawable.lucide_ic_plus))
        IconButton({}, lucide(L.drawable.lucide_ic_settings), "Settings", variant = ButtonVariant.Outline)
    }
    ButtonGroup {
        val labels = listOf("Left", "Middle", "Right")
        labels.forEachIndexed { i, t -> Button({}, variant = ButtonVariant.Outline, shape = itemShape(i, labels.size)) { Text(t) } }
    }
    var bold by remember { mutableStateOf(false) }
    var align by remember { mutableStateOf(setOf("left")) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Toggle(bold, { bold = it }, variant = ToggleVariant.Outline, size = ButtonSize.Icon) { Icon(lucide(L.drawable.lucide_ic_bold), "Bold", Modifier.size(16.dp)) }
        ToggleGroup(listOf("left", "center", "right"), align, { align = it }) { Text(it) }
    }
}

@Composable
private fun Forms() = Section("Form") {
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var terms by remember { mutableStateOf(false) }
    var plan by remember { mutableStateOf<String?>("pro") }
    var volume by remember { mutableFloatStateOf(0.4f) }
    var fruit by remember { mutableStateOf<String?>(null) }
    var city by remember { mutableStateOf<String?>(null) }
    var otp by remember { mutableStateOf("") }
    Field("Name", description = "Your public display name.", error = if (name == "x") "Too short" else null) {
        Input(name, { name = it }, Modifier.fillMaxWidth(), placeholder = "Jane Doe", leadingIcon = { Icon(lucide(L.drawable.lucide_ic_user), null, Modifier.size(16.dp)) })
    }
    Field("Bio") { Textarea(bio, { bio = it }, Modifier.fillMaxWidth(), placeholder = "Tell us about yourself") }
    CheckboxWithLabel(terms, { terms = it }, "Accept terms", description = "You agree to our Terms of Service.")
    RadioGroup(listOf("free", "pro", "team"), plan, { plan = it }, label = { it.replaceFirstChar(Char::titlecase) })
    Slider(volume, { volume = it })
    Select(listOf(SelectOption("apple", "Apple", group = "Fruits"), SelectOption("banana", "Banana", group = "Fruits"), SelectOption("carrot", "Carrot", group = "Vegetables")), fruit, { fruit = it }, Modifier.fillMaxWidth(), placeholder = "Select a fruit")
    Combobox(listOf("Ankara", "İstanbul", "İzmir", "Bursa", "Antalya").map { SelectOption(it, it) }, city, { city = it }, Modifier.fillMaxWidth(), placeholder = "Select city")
    InputOTP(otp, { otp = it }, 6, groupSize = 3)
}

@Composable
private fun Dates() = Section("Date") {
    var day by remember { mutableStateOf<LocalDate?>(null) }
    var at by remember { mutableStateOf<LocalDateTime?>(null) }
    DatePicker(day, { day = it }, Modifier.fillMaxWidth(), clearLabel = "Clear")
    DateTimePicker(at, { at = it }, Modifier.fillMaxWidth())
    Calendar(day, { day = it })
}

@Composable
private fun DisplayItems() = Section("Display") {
    Card(Modifier.fillMaxWidth()) {
        CardHeader(action = { Badge("New") }) {
            CardTitle("Create project")
            CardDescription("Deploy your new project in one click.")
        }
        CardContent { Text("Card content goes here.") }
        CardFooter { Button("Deploy", {}) ; Button("Cancel", {}, variant = ButtonVariant.Outline) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Badge("Default"); Badge("Secondary", variant = BadgeVariant.Secondary); Badge("Destructive", variant = BadgeVariant.Destructive); Badge("Outline", variant = BadgeVariant.Outline)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(fallback = "Can Acar", size = 40.dp)
        BadgedBox(5) { Icon(lucide(L.drawable.lucide_ic_bell), "Notifications", Modifier.size(24.dp)) }
        Spinner()
        Tooltip("Long-press tooltip") { Badge("Hold me", variant = BadgeVariant.Outline) }
    }
    Alert(icon = lucide(L.drawable.lucide_ic_terminal), title = "Heads up!", description = { Text("You can add components to your app.") })
    Alert(variant = AlertVariant.Destructive, icon = lucide(L.drawable.lucide_ic_circle_alert), title = "Error", description = { Text("Your session has expired.") })
    Progress(0.6f)
    Progress(null)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Skeleton(Modifier.size(40.dp), ShadcnTheme.shapes.full)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Skeleton(Modifier.size(200.dp, 14.dp)); Skeleton(Modifier.size(140.dp, 14.dp)) }
    }
    Item("Basic item", description = "A simple item with description.", variant = ItemVariant.Outline, onClick = {}, actions = { Button("Action", {}, size = ButtonSize.Sm, variant = ButtonVariant.Outline) })
    Empty("No projects yet", icon = lucide(L.drawable.lucide_ic_folder_open), description = "Get started by creating your first project.") { Button("Create project", {}) }
    Table(
        listOf(Triple("INV001", "Paid", "$250.00"), Triple("INV002", "Pending", "$150.00")),
        listOf(TableColumn("Invoice") { Text(it.first) }, TableColumn("Status") { Text(it.second) }, TableColumn("Amount", alignEnd = true) { Text(it.third) }),
        caption = "A list of your recent invoices.",
    )
    AspectRatio(16f / 9f) { Box(Modifier.fillMaxSize().background(ShadcnTheme.colors.muted, ShadcnTheme.shapes.md)) }
}

@Composable
private fun Overlays(toasts: ToastState) = Section("Overlays") {
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf(false) }
    var alert by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    var drawer by remember { mutableStateOf(false) }
    var popover by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var command by remember { mutableStateOf(false) }
    var showBar by remember { mutableStateOf(true) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button("Dialog", { dialog = true }, variant = ButtonVariant.Outline)
        Button("Alert", { alert = true }, variant = ButtonVariant.Outline)
        Button("Sheet", { sheet = true }, variant = ButtonVariant.Outline)
        Button("Drawer", { drawer = true }, variant = ButtonVariant.Outline)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Popover(popover, { popover = false }, trigger = { Button("Popover", { popover = true }, variant = ButtonVariant.Outline) }) {
            Text("Dimensions", style = ShadcnTheme.typography.sm.semibold); Input("100%", {}, Modifier.fillMaxWidth().padding(top = 8.dp))
        }
        DropdownMenu(menu, { menu = false }, trigger = { Button("Menu", { menu = true }, variant = ButtonVariant.Outline) }) {
            DropdownMenuLabel("My Account")
            DropdownMenuSeparator()
            DropdownMenuItem("Profile", {}, icon = lucide(L.drawable.lucide_ic_user), shortcut = "⇧⌘P")
            DropdownMenuCheckboxItem("Status bar", showBar, { showBar = it })
            DropdownMenuSub("Invite") { DropdownMenuItem("Email", {}); DropdownMenuItem("Message", {}) }
            DropdownMenuSeparator()
            DropdownMenuItem("Log out", {}, destructive = true)
        }
        Button("Command", { command = true }, variant = ButtonVariant.Outline)
    }
    ContextMenu(menu = { DropdownMenuItem("Back", {}); DropdownMenuItem("Reload", {}) }) {
        Box(Modifier.fillMaxWidth().height(80.dp).background(ShadcnTheme.colors.muted, ShadcnTheme.shapes.md), contentAlignment = Alignment.Center) { Text("Long-press here") }
    }
    Button("Loading toast", {
        val id = toasts.show("Uploading…", type = ToastType.Loading)
        scope.launch { delay(2000); toasts.update(id, "Uploaded", type = ToastType.Success) }
    }, variant = ButtonVariant.Secondary)
    if (dialog) Dialog({ dialog = false }, title = "Edit profile", description = "Make changes to your profile here.", footer = { Button("Save", { dialog = false }) }) {
        Field("Name") { Input("Pedro Duarte", {}, Modifier.fillMaxWidth()) }
    }
    if (alert) AlertDialog({ alert = false }, "Are you absolutely sure?", "Continue", { alert = false }, description = "This action cannot be undone.", destructive = true)
    if (sheet) Sheet({ sheet = false }, title = "Edit profile", description = "Make changes here.") { Input("", {}, Modifier.fillMaxWidth(), placeholder = "Username") }
    if (drawer) Drawer({ drawer = false }, title = "Move goal", description = "Set your daily activity goal.", footer = { Button("Submit", { drawer = false }, Modifier.fillMaxWidth()) }) { Text("Drag down to close.") }
    if (command) CommandDialog({ command = false }, listOf(SelectOption("cal", "Calendar", group = "Suggestions", icon = lucide(L.drawable.lucide_ic_calendar)), SelectOption("set", "Settings", group = "Settings", icon = lucide(L.drawable.lucide_ic_settings))), { toasts.info("Selected $it") })
}

@Composable
private fun StructureItems() = Section("Structure") {
    var open by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("account") }
    var page by remember { mutableStateOf(5) }
    Accordion(
        listOf(
            AccordionItem("1", "Is it accessible?") { Text("Yes. It adheres to semantics and roles.") },
            AccordionItem("2", "Is it styled?") { Text("Yes. It comes with default styles.") },
        ),
    )
    Collapsible(open, { open = it }, trigger = { Text(if (open) "Hide details" else "Show details", style = ShadcnTheme.typography.sm.semibold) }) { Text("Hidden content", Modifier.padding(top = 8.dp)) }
    Tabs(listOf(TabItem("account", "Account"), TabItem("password", "Password")), tab, { tab = it }) { Text("Selected: $it") }
    Breadcrumb(listOf(BreadcrumbItem("Home", {}), BreadcrumbItem("Components", {}), BreadcrumbItem("Docs", {}), BreadcrumbItem("Ui", {}), BreadcrumbItem("Breadcrumb")))
    Pagination(page, 10, { page = it })
    Carousel(4) { Box(Modifier.fillMaxWidth().height(120.dp).background(ShadcnTheme.colors.muted, ShadcnTheme.shapes.lg), contentAlignment = Alignment.Center) { Text("${it + 1}", style = ShadcnTheme.typography.xl3) } }
    ScrollArea(Modifier.fillMaxWidth().height(120.dp)) { repeat(20) { Text("Tag v1.2.0-beta.$it", Modifier.padding(vertical = 4.dp)) } }
}

@Composable
private fun lucide(id: Int): ImageVector = ImageVector.vectorResource(id)
