# shadcn-compose

[shadcn/ui](https://ui.shadcn.com) components for Jetpack Compose on Android, built on `compose-foundation` only. The library has **no `androidx.compose.material*` dependency**, and the build fails if one appears on its release runtime classpath.

- 70+ components with shadcn names and variants
- Light and dark themes with shadcn's neutral tokens; colors, typography and radius can all be overridden
- [Lucide](https://lucide.dev) icons included
- Accessibility: roles, state descriptions, live regions for toasts, and overridable labels for localization
- Public API guarded by binary-compatibility-validator (`shadcn/api/shadcn.api`)

> Status: `0.x`. The API may still change between minor versions.

## Install

The library is published through [JitPack](https://jitpack.io/#can-acar/shadcn-compose).

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.can-acar:shadcn-compose:0.1.0")
}
```

Requirements: minSdk 26, Kotlin 2.2+, Compose BOM 2025.08+. The library exposes `compose-bom` as an `api` platform, so it raises your Compose artifacts to at least those versions.

## Usage

```kotlin
setContent {
    ShadcnTheme {
        val toasts = rememberToastState()
        Card {
            CardHeader {
                CardTitle("Create project")
                CardDescription("Deploy your new project in one click.")
            }
            CardFooter {
                Button("Deploy", { toasts.success("Deployed") })
                Button("Cancel", {}, variant = ButtonVariant.Outline)
            }
        }
        Toaster(toasts)
    }
}
```

### Theming

```kotlin
ShadcnTheme(
    colors = ShadcnColors.light().copy(primary = Color(0xFF2563EB), primaryForeground = Color.White),
    typography = ShadcnTypography.default(myFontFamily),
    shapes = ShadcnShapes(radius = 8.dp),
) { /* ... */ }
```

Read the values with `ShadcnTheme.colors`, `ShadcnTheme.typography` and `ShadcnTheme.shapes`.

### Icons

Lucide icons ship as vector drawables:

```kotlin
Icon(ImageVector.vectorResource(com.composables.icons.lucide.R.drawable.lucide_ic_settings), "Settings")
```

## Components

| Group | Components |
|---|---|
| Basic | Text, Icon, Surface, Separator, Label, Spinner |
| Actions | Button, IconButton, ButtonGroup, Toggle, ToggleGroup |
| Form | Input, Textarea, Field, Checkbox, TriStateCheckbox, CheckboxWithLabel, RadioButton, RadioGroup, Switch, Slider, Select, Combobox, InputOTP |
| Date | Calendar (first day of the week follows the locale), DatePicker, DateTimePicker |
| Display | Card, Badge, CountBadge, BadgedBox, Avatar, Alert, Progress, Skeleton, Empty, Item, Table, AspectRatio, Tooltip |
| Overlays | Dialog, AlertDialog, Sheet, Drawer, Popover, DropdownMenu, ContextMenu, Command, CommandDialog |
| Structure | Accordion, Collapsible, Tabs, Breadcrumb, Pagination, ScrollArea, Carousel, PullToRefresh |
| Notifications | Toaster, ToastState |

Web-only shadcn components (Sidebar, Menubar, Navigation Menu, Resizable, Hover Card, Data Table, Chart) are left out.

## Catalog

The `catalog` module is a sample app that shows every component:

```sh
./gradlew :catalog:installDebug
```

## Development

```sh
./gradlew check        # lint, unit tests (Robolectric), apiCheck, checkNoMaterial
./gradlew apiDump      # after an intentional public API change
```

## Credits

The visual design follows [shadcn/ui](https://github.com/shadcn-ui/ui) (MIT). Icons are from [Lucide](https://github.com/lucide-icons/lucide) (ISC), via [composables.com/icons](https://composables.com/icons).

## License

[MIT](LICENSE)
