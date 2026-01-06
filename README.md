# ProjectFlow - Project Management App

A comprehensive Android project management application built with Kotlin and Jetpack Compose, following MVVM architecture pattern. ProjectFlow helps teams and students manage software projects end-to-end with features for project tracking, task management, risk assessment, procurement, team collaboration, and quality assurance.

## 📱 Features

### Core Features

1. **Project Management**
   - Create, update, and delete projects
   - Track project details: title, description, start/end dates, budget, status, and stakeholders
   - Visual project cards with status indicators
   - Beautiful light and dark mode support

2. **Task Management**
   - Add tasks to projects with detailed information
   - Track task status: To-do, Doing, Done
   - Assign tasks to team members
   - Monitor task costs and deadlines
   - Color-coded status indicators

3. **Risk Management**
   - Identify and track project risks
   - Calculate risk scores (probability × impact)
   - Define mitigation strategies
   - Monitor risk status: Open, Mitigated, Closed
   - Visual risk score indicators

4. **Procurement Tracking**
   - Track items to purchase for projects
   - Monitor quantity, cost, vendor, and status
   - Keep procurement organized per project

5. **Team Management**
   - Add team members to projects
   - Assign roles and responsibilities
   - Track team member assignments

6. **Communication Log**
   - Record messages and updates per project
   - Maintain project communication history
   - Track important project discussions

7. **Quality Management**
   - Create QA checklists per project
   - Track quality assurance items
   - Ensure project quality standards

## 🏗️ Architecture

ProjectFlow follows the **MVVM (Model-View-ViewModel)** architecture pattern:

- **Model**: Room database entities and data access objects (DAOs)
- **View**: Jetpack Compose UI screens
- **ViewModel**: Business logic and state management using Kotlin Coroutines and Flow
- **Repository**: Data layer abstraction between ViewModel and database

### Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Database**: Room Persistence Library
- **Asynchronous**: Kotlin Coroutines & Flow
- **Architecture**: MVVM with Repository Pattern
- **Navigation**: Navigation Compose
- **Dependency Injection**: Manual (via Application class)

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 24 (Android 7.0) or higher
- Kotlin 1.9.0 or later
- JDK 11 or later

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SPMManager
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the project directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle dependencies
   - Wait for the sync to complete

4. **Run the app**
   - Connect an Android device or start an emulator
   - Click "Run" or press `Shift+F10`
   - The app will build and launch

## 📖 How It Works

### Application Flow

1. **App Launch**
   - `MainActivity` initializes the app
   - `ProjectFlowApplication` creates the Room database and repositories
   - Navigation graph sets `ProjectListScreen` as the starting screen

2. **Project List Screen**
   - Displays all projects in a scrollable list
   - Shows project cards with key information
   - Floating action button to create new projects
   - Tap a project to view details

3. **Create Project Screen**
   - Form to enter project details
   - Validates required fields (title, budget)
   - Saves project to database via ViewModel
   - Returns to project list after creation

4. **Project Detail Screen**
   - Shows comprehensive project information
   - Displays related tasks, risks, procurement items, team members, communication logs, and quality checklists
   - Each section has an "Add" button to create new items
   - All data is automatically synced with the database

### Data Flow

```
UI (Compose Screen)
    ↓
ViewModel (StateFlow)
    ↓
Repository
    ↓
DAO (Room)
    ↓
Database (SQLite)
```

1. **User Action**: User interacts with UI (e.g., creates a project)
2. **ViewModel**: UI calls ViewModel function (e.g., `insertProject()`)
3. **Repository**: ViewModel calls Repository method
4. **DAO**: Repository executes database operation via DAO
5. **Database**: Room performs SQL operation
6. **Flow Update**: Database change triggers Flow emission
7. **UI Update**: ViewModel's StateFlow updates, UI recomposes

### Key Components

#### Database Layer
- **Entities**: Data classes representing database tables (Project, Task, Risk, etc.)
- **DAOs**: Data Access Objects with SQL queries and Flow-based reactive queries
- **Database**: Room database instance with all entities and DAOs

#### Repository Layer
- Abstracts data source from ViewModel
- Provides clean API for data operations
- Handles data transformation if needed

#### ViewModel Layer
- Exposes StateFlow for UI observation
- Contains business logic
- Uses coroutines for async operations
- Provides functions for CRUD operations

#### UI Layer
- Jetpack Compose screens
- Observes ViewModel StateFlow
- Handles user interactions
- Navigates between screens

## 🎨 UI/UX Features

- **Material Design 3**: Modern Material Design components
- **Light & Dark Mode**: Beautiful theme support for both modes
- **Color-Coded Status**: Visual indicators for project/task/risk status
- **Card-Based Layout**: Clean, organized card design
- **Responsive Design**: Adapts to different screen sizes
- **Smooth Animations**: Elevation and press states for better UX

## 📁 Project Structure

See [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) for detailed project structure.

## 🔧 Configuration

### Database
- Database name: `projectflow_database`
- Version: Managed by Room (auto-migration support)
- Location: App's private storage

### Theme
- Custom color scheme for light and dark modes
- Status colors defined in `Color.kt`
- Typography defined in `Type.kt`

## 🧪 Testing

The app is structured to support testing:
- ViewModels can be tested with mock repositories
- Repositories can be tested with in-memory databases
- UI can be tested with Compose testing framework

## 📝 Code Style

- Follows Kotlin coding conventions
- Uses meaningful variable and function names
- Comments for complex logic
- Consistent formatting

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is open source and available for educational purposes.

## 🙏 Acknowledgments

- Built with Jetpack Compose
- Uses Room Persistence Library
- Material Design 3 components
- Kotlin Coroutines for async operations

## 📞 Support

For issues, questions, or contributions, please open an issue in the repository.

---

**Version**: 1.0  
**Last Updated**: 2024  
**Minimum SDK**: 24 (Android 7.0)  
**Target SDK**: 36

