# ProjectFlow - Project Structure

This document provides a detailed overview of the ProjectFlow application structure, architecture, and organization.

## 📂 Directory Structure

```
app/src/main/java/com/example/spmmanager/
│
├── MainActivity.kt                    # Main entry point
├── ProjectFlowApplication.kt          # Application class (Database & Repository initialization)
│
├── data/                              # Data Layer
│   ├── entity/                        # Room Database Entities
│   │   ├── Project.kt
│   │   ├── Task.kt
│   │   ├── Risk.kt
│   │   ├── Procurement.kt
│   │   ├── TeamMember.kt
│   │   ├── CommunicationLog.kt
│   │   └── QualityChecklist.kt
│   │
│   ├── dao/                           # Data Access Objects
│   │   ├── ProjectDao.kt
│   │   ├── TaskDao.kt
│   │   ├── RiskDao.kt
│   │   ├── ProcurementDao.kt
│   │   ├── TeamMemberDao.kt
│   │   ├── CommunicationLogDao.kt
│   │   └── QualityChecklistDao.kt
│   │
│   ├── database/                      # Room Database
│   │   └── ProjectFlowDatabase.kt
│   │
│   └── repository/                    # Repository Layer
│       ├── ProjectRepository.kt
│       ├── TaskRepository.kt
│       ├── RiskRepository.kt
│       ├── ProcurementRepository.kt
│       ├── TeamMemberRepository.kt
│       ├── CommunicationLogRepository.kt
│       └── QualityChecklistRepository.kt
│
├── ui/                                # UI Layer
│   ├── screen/                        # Compose Screens
│   │   ├── ProjectListScreen.kt
│   │   ├── CreateProjectScreen.kt
│   │   ├── ProjectDetailScreen.kt
│   │   └── sections/                 # Screen Sections
│   │       ├── TasksSection.kt
│   │       ├── RisksSection.kt
│   │       ├── ProcurementSection.kt
│   │       ├── TeamMembersSection.kt
│   │       ├── CommunicationLogSection.kt
│   │       └── QualityChecklistSection.kt
│   │
│   ├── viewmodel/                     # ViewModels
│   │   ├── ProjectViewModel.kt
│   │   ├── TaskViewModel.kt
│   │   ├── RiskViewModel.kt
│   │   ├── ProcurementViewModel.kt
│   │   ├── TeamMemberViewModel.kt
│   │   ├── CommunicationLogViewModel.kt
│   │   ├── QualityChecklistViewModel.kt
│   │   └── ViewModelProviderFactory.kt
│   │
│   └── theme/                         # UI Theme
│       ├── Color.kt                  # Color definitions
│       ├── Theme.kt                  # Theme configuration
│       └── Type.kt                   # Typography
│
└── navigation/                        # Navigation
    └── NavGraph.kt                    # Navigation graph
```

## 🏛️ Architecture Layers

### 1. Data Layer (`data/`)

#### Entities (`data/entity/`)
Room database entities representing database tables. Each entity:
- Uses `@Entity` annotation
- Has a primary key with `@PrimaryKey(autoGenerate = true)`
- Contains fields with `@ColumnInfo` annotations
- Represents a single database table

**Example: Project.kt**
```kotlin
@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val startDate: Long,
    val endDate: Long,
    val budget: Double,
    val status: String,
    val stakeholders: String
)
```

#### DAOs (`data/dao/`)
Data Access Objects define database operations:
- CRUD operations (Create, Read, Update, Delete)
- Custom queries using `@Query` annotations
- Flow-based reactive queries for real-time updates
- Suspend functions for async operations

**Example: ProjectDao.kt**
```kotlin
@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<Project>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project)
    
    @Delete
    suspend fun deleteProject(project: Project)
}
```

#### Database (`data/database/`)
Room database configuration:
- Defines all entities
- Provides access to all DAOs
- Handles database versioning
- Singleton pattern for database instance

#### Repositories (`data/repository/`)
Repository pattern implementation:
- Abstracts data source from ViewModel
- Provides clean API for data operations
- Can combine multiple data sources
- Handles data transformation

### 2. UI Layer (`ui/`)

#### Screens (`ui/screen/`)
Jetpack Compose screens:
- **ProjectListScreen**: Displays all projects
- **CreateProjectScreen**: Form to create new projects
- **ProjectDetailScreen**: Shows project details and related items

#### Sections (`ui/screen/sections/`)
Reusable UI components for project details:
- **TasksSection**: Task management UI
- **RisksSection**: Risk management UI
- **ProcurementSection**: Procurement tracking UI
- **TeamMembersSection**: Team management UI
- **CommunicationLogSection**: Communication log UI
- **QualityChecklistSection**: Quality checklist UI

#### ViewModels (`ui/viewmodel/`)
Business logic and state management:
- Expose `StateFlow` for UI observation
- Handle user actions
- Call repository methods
- Use coroutines for async operations

**Example: ProjectViewModel.kt**
```kotlin
class ProjectViewModel(private val repository: ProjectRepository) : ViewModel() {
    val allProjects: StateFlow<List<Project>> = repository.getAllProjects()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    fun insertProject(project: Project) {
        viewModelScope.launch {
            repository.insertProject(project)
        }
    }
}
```

#### Theme (`ui/theme/`)
UI theming:
- **Color.kt**: Color definitions for light and dark modes
- **Theme.kt**: Material Theme configuration
- **Type.kt**: Typography definitions

### 3. Navigation (`navigation/`)

#### NavGraph.kt
Navigation configuration:
- Defines all app screens
- Handles navigation between screens
- Uses sealed class for type-safe routes

## 🔄 Data Flow

### Creating a Project

1. **User Action**: User fills form and taps "Create Project"
2. **UI**: `CreateProjectScreen` calls `viewModel.insertProject(project)`
3. **ViewModel**: `ProjectViewModel.insertProject()` launches coroutine
4. **Repository**: `ProjectRepository.insertProject()` called
5. **DAO**: `ProjectDao.insertProject()` executes SQL insert
6. **Database**: Room inserts data into SQLite
7. **Flow**: Database change triggers Flow emission
8. **ViewModel**: StateFlow updates with new project list
9. **UI**: Compose recomposes with updated data

### Reading Projects

1. **UI**: `ProjectListScreen` observes `viewModel.allProjects`
2. **ViewModel**: `allProjects` StateFlow emits from repository
3. **Repository**: `getAllProjects()` returns Flow from DAO
4. **DAO**: `getAllProjects()` Flow observes database changes
5. **UI**: Automatically updates when database changes

## 🔌 Dependency Injection

Currently using manual dependency injection via `ProjectFlowApplication`:

```kotlin
class ProjectFlowApplication : Application() {
    val database: ProjectFlowDatabase by lazy {  }
    val projectRepository: ProjectRepository by lazy {  }
    // ... other repositories
}
```

ViewModels are created using `ViewModelProviderFactory` which provides repositories.

## 📊 Database Schema

### Tables

1. **projects**: Project information
2. **tasks**: Task items linked to projects
3. **risks**: Risk items linked to projects
4. **procurements**: Procurement items linked to projects
5. **team_members**: Team members linked to projects
6. **communication_logs**: Communication entries linked to projects
7. **quality_checklists**: Quality checklist items linked to projects

### Relationships

- All entities (except Project) have `projectId` foreign key
- One-to-many relationship: One Project → Many Tasks/Risks/etc.
- No explicit foreign key constraints (handled in application logic)

## 🎨 UI Components

### Reusable Components

- **ProjectCard**: Displays project information in a card
- **TaskItem**: Displays task information
- **RiskItem**: Displays risk information
- **EmptyProjectsState**: Empty state for project list
- **AddTaskDialog**: Dialog for adding tasks
- **AddRiskDialog**: Dialog for adding risks

### Material Design 3 Components Used

- `Scaffold`: Main screen layout
- `TopAppBar`: App bar with title
- `Card`: Content cards
- `FloatingActionButton`: Add actions
- `OutlinedTextField`: Form inputs
- `Button`: Action buttons
- `Surface`: Container surfaces
- `Divider`: Visual separators

## 🔐 Best Practices

1. **Separation of Concerns**: Clear separation between UI, ViewModel, Repository, and Database
2. **Reactive Programming**: Using Flow for automatic UI updates
3. **Coroutines**: All async operations use coroutines
4. **Type Safety**: Sealed classes for navigation routes
5. **State Management**: StateFlow for UI state
6. **Error Handling**: Repository pattern allows easy error handling
7. **Testing**: Architecture supports unit testing

## 📝 Naming Conventions

- **Entities**: Singular nouns (Project, Task, Risk)
- **DAOs**: Entity name + "Dao" (ProjectDao, TaskDao)
- **Repositories**: Entity name + "Repository" (ProjectRepository)
- **ViewModels**: Entity name + "ViewModel" (ProjectViewModel)
- **Screens**: Descriptive name + "Screen" (ProjectListScreen)
- **Sections**: Feature name + "Section" (TasksSection)

## 🚀 Future Enhancements

Potential improvements:
- Dependency injection with Hilt/Koin
- Offline-first architecture
- Data synchronization
- Export/Import functionality
- Advanced filtering and search
- Charts and analytics
- Notifications
- Multi-language support

---

**Last Updated**: 2024

