# ProjectFlow - Quick Reference Guide

A quick reference guide for developers working on the ProjectFlow project management app.

## 🚀 Quick Start

### Running the App
```bash
# In Android Studio:
1. Click "Run" button or press Shift+F10
2. Select device/emulator
3. App builds and launches automatically
```

### Building the Project
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

## 📁 Key Files Reference

### Entry Points
- **MainActivity.kt**: App entry point, sets up Compose and navigation
- **ProjectFlowApplication.kt**: Application class, initializes database and repositories

### Navigation
- **NavGraph.kt**: Navigation routes and screen definitions
  - `Screen.ProjectList`: Project list screen
  - `Screen.CreateProject`: Create project screen
  - `Screen.ProjectDetail`: Project detail screen (requires projectId)

### Core Screens
- **ProjectListScreen.kt**: Main screen showing all projects
- **CreateProjectScreen.kt**: Form to create new projects
- **ProjectDetailScreen.kt**: Detailed project view with all sections

## 🗄️ Database Quick Reference

### Entities
| Entity | Table Name | Key Fields |
|--------|-----------|------------|
| Project | `projects` | id, title, description, budget, status |
| Task | `tasks` | id, projectId, title, assignee, status, cost |
| Risk | `risks` | id, projectId, title, probability, impact, status |
| Procurement | `procurements` | id, projectId, name, quantity, cost, vendor |
| TeamMember | `team_members` | id, projectId, name, role |
| CommunicationLog | `communication_logs` | id, projectId, message, timestamp |
| QualityChecklist | `quality_checklists` | id, projectId, item, isChecked |

### Common DAO Operations
```kotlin
// Get all items
@Query("SELECT * FROM table_name")
fun getAll(): Flow<List<Entity>>

// Get by project ID
@Query("SELECT * FROM table_name WHERE projectId = :projectId")
fun getByProjectId(projectId: Long): Flow<List<Entity>>

// Insert
@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insert(entity: Entity)

// Delete
@Delete
suspend fun delete(entity: Entity)
```

## 🎨 UI Components Quick Reference

### Common Compose Components
```kotlin
// Scaffold with TopAppBar
Scaffold(
    topBar = { TopAppBar(title = { Text("Title") }) },
    floatingActionButton = { FloatingActionButton(...) }
) { paddingValues ->
    // Content
}

// Card
Card(
    onClick = { },
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp)
) {
    // Card content
}

// OutlinedTextField
OutlinedTextField(
    value = text,
    onValueChange = { text = it },
    label = { Text("Label") },
    modifier = Modifier.fillMaxWidth()
)

// Button
Button(
    onClick = { },
    modifier = Modifier.fillMaxWidth()
) {
    Text("Button Text")
}
```

### Theme Colors
```kotlin
// Primary colors
MaterialTheme.colorScheme.primary
MaterialTheme.colorScheme.onPrimary
MaterialTheme.colorScheme.primaryContainer

// Surface colors
MaterialTheme.colorScheme.surface
MaterialTheme.colorScheme.onSurface
MaterialTheme.colorScheme.surfaceVariant

// Status colors (from Color.kt)
StatusPlanning      // Indigo
StatusInProgress    // Purple
StatusCompleted     // Green
StatusOnHold        // Red
```

## 🔄 ViewModel Pattern

### Creating a ViewModel
```kotlin
class EntityViewModel(private val repository: EntityRepository) : ViewModel() {
    // StateFlow for UI observation
    val allItems: StateFlow<List<Entity>> = repository.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // Insert function
    fun insertItem(item: Entity) {
        viewModelScope.launch {
            repository.insertItem(item)
        }
    }
    
    // Delete function
    fun deleteItem(item: Entity) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }
}
```

### Using ViewModel in Compose
```kotlin
@Composable
fun MyScreen(viewModel: EntityViewModel = entityViewModel()) {
    val items by viewModel.allItems.collectAsState()
    
    LazyColumn {
        items(items) { item ->
            ItemCard(item = item)
        }
    }
}
```

## 🧭 Navigation Quick Reference

### Navigate to Screen
```kotlin
// Navigate to create project
navController.navigate(Screen.CreateProject.route)

// Navigate to project detail
navController.navigate(Screen.ProjectDetail().createRoute(projectId))

// Navigate back
navController.popBackStack()
```

### Navigation Setup
```kotlin
NavHost(
    navController = navController,
    startDestination = Screen.ProjectList.route
) {
    composable(Screen.ProjectList.route) {
        ProjectListScreen(...)
    }
}
```

## 🎯 Common Tasks

### Adding a New Entity

1. **Create Entity** (`data/entity/EntityName.kt`)
   ```kotlin
   @Entity(tableName = "entity_name")
   data class EntityName(...)
   ```

2. **Create DAO** (`data/dao/EntityNameDao.kt`)
   ```kotlin
   @Dao
   interface EntityNameDao {
       @Query("SELECT * FROM entity_name")
       fun getAll(): Flow<List<EntityName>>
       // ... other operations
   }
   ```

3. **Add to Database** (`data/database/ProjectFlowDatabase.kt`)
   ```kotlin
   @Database(
       entities = [..., EntityName::class],
       version = 1
   )
   abstract fun entityNameDao(): EntityNameDao
   ```

4. **Create Repository** (`data/repository/EntityNameRepository.kt`)
   ```kotlin
   class EntityNameRepository(private val dao: EntityNameDao) {
       fun getAllItems() = dao.getAll()
       // ... other operations
   }
   ```

5. **Create ViewModel** (`ui/viewmodel/EntityNameViewModel.kt`)
   ```kotlin
   class EntityNameViewModel(private val repository: EntityNameRepository) : ViewModel() {
       val allItems: StateFlow<List<EntityName>> = ...
   }
   ```

6. **Add to Application** (`ProjectFlowApplication.kt`)
   ```kotlin
   val entityNameRepository: EntityNameRepository by lazy {
       EntityNameRepository(database.entityNameDao())
   }
   ```

7. **Create UI Screen/Section** (`ui/screen/...`)

### Adding a New Screen

1. **Create Screen Composable** (`ui/screen/NewScreen.kt`)
   ```kotlin
   @Composable
   fun NewScreen(...) {
       Scaffold(...) { paddingValues ->
           // Screen content
       }
   }
   ```

2. **Add to Navigation** (`navigation/NavGraph.kt`)
   ```kotlin
   sealed class Screen {
       object NewScreen : Screen("new_screen")
   }
   
   composable(Screen.NewScreen.route) {
       NewScreen(...)
   }
   ```

3. **Add Navigation Call**
   ```kotlin
   navController.navigate(Screen.NewScreen.route)
   ```

## 🐛 Debugging Tips

### Database Inspection
```kotlin
// Add logging in Repository
fun getAllItems() = dao.getAll()
    .map { items ->
        Log.d("Repository", "Items: $items")
        items
    }
```

### ViewModel State Debugging
```kotlin
// Log StateFlow updates
val allItems: StateFlow<List<Entity>> = repository.getAllItems()
    .onEach { items ->
        Log.d("ViewModel", "Items updated: ${items.size}")
    }
    .stateIn(...)
```

### Compose Recomposition
- Use `Log.d()` in composables to track recomposition
- Check Android Studio's Layout Inspector for UI debugging

## 📦 Dependencies Quick Reference

### Key Dependencies
```kotlin
// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")

// Navigation
implementation("androidx.navigation:navigation-compose:2.7.6")

// ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
```

## 🎨 Theme Customization

### Changing Colors
Edit `ui/theme/Color.kt`:
```kotlin
val LightPrimary = Color(0xFF6366F1)  // Change this
val DarkPrimary = Color(0xFF818CF8)   // Change this
```

### Changing Typography
Edit `ui/theme/Type.kt`:
```kotlin
val Typography = Typography(
    bodyLarge = TextStyle(...)  // Customize
)
```

## ✅ Code Quality Checklist

- [ ] All suspend functions are in coroutines
- [ ] StateFlow is used for reactive UI updates
- [ ] Repository pattern is followed
- [ ] ViewModels don't hold UI references
- [ ] Navigation uses sealed class routes
- [ ] Theme colors are used consistently
- [ ] Error handling is implemented
- [ ] Code is properly formatted

## 🔗 Useful Links

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)

## 📝 Common Patterns

### Dialog Pattern
```kotlin
var showDialog by remember { mutableStateOf(false) }

if (showDialog) {
    AlertDialog(
        onDismissRequest = { showDialog = false },
        title = { Text("Title") },
        text = { /* Content */ },
        confirmButton = { /* Confirm */ },
        dismissButton = { /* Dismiss */ }
    )
}
```

### Form Pattern
```kotlin
var text by remember { mutableStateOf("") }

OutlinedTextField(
    value = text,
    onValueChange = { text = it },
    label = { Text("Label") }
)
```

### List Pattern
```kotlin
val items by viewModel.allItems.collectAsState()

LazyColumn {
    items(items) { item ->
        ItemCard(item = item)
    }
}
```

---

**Quick Tips:**
- Use `collectAsState()` to observe StateFlow in Compose
- Always use `viewModelScope.launch` for coroutines in ViewModels
- Use `suspend` keyword for database operations
- Prefer Flow over LiveData for reactive updates
- Use `remember` for local state in Compose

**Last Updated**: 2024

