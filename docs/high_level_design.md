# High Level Design Document

## Project Details

| Field | Value |
|-------|-------|
| Project Name | CopilotDemo TODO App |
| Author | RWS |
| Date Created | September 8, 2025 |
| Last Updated | September 8, 2025 |
| Version | 1.0 |
| Design File URL | https://www.figma.com/design/BzZpUVln5g8LpOVTualDTh/LOW-CODE-TODO-LIST-APP-AESTHETIC--Community- |
| Target Platform | Android |
| Architecture Pattern | MVI (Model-View-Intent) with Clean Architecture |
| UI Framework | Jetpack Compose |
| Minimum SDK | 24 (Android 7.0) |
| Target SDK | 36 (Android 15) |
| Language | Kotlin |
| Build System | Gradle with Kotlin DSL |

## Overview

This document outlines the high-level design for a TODO list application based on the Figma designs. The app follows MVI architecture with Clean Architecture principles and is built using Jetpack Compose for a modern, declarative UI experience.

## Figma Design Analysis

The application design consists of 4 main screens with a cohesive purple/lavender aesthetic:

### 1. Main TODO Screen
- Purple app bar with "TODO APP" title and calendar icon
- Navigation tabs: "All" and "Completed" 
- Scrollable list of TODO items in white cards with shadows
- Each card contains title, subtitle, and action buttons (edit, delete, complete)
- Floating action button (FAB) for adding new todos

### 2. Add TODO Screen
- Purple app bar with "Add Task" title and back navigation
- Form with two input fields: Title and Detail
- Large purple "ADD" button for submission

### 3. Completed Tasks Screen
- Similar layout to main screen but filtered for completed items
- Different background shade to distinguish from active todos

### 4. Edit TODO Screen
- Form layout similar to Add screen
- Two action buttons: "Update" and "Cancel"
- Pre-populated fields with existing todo data

## Software Architecture

The application follows **MVI (Model-View-Intent) pattern** with **Clean Architecture** principles:

```mermaid
graph TB
    subgraph "Presentation Layer"
        A[Composable Screens] --> B[ViewModel]
        B --> C[UiState]
        C --> A
        A --> D[User Intents]
        D --> B
    end
    
    subgraph "Domain Layer"
        E[Use Cases] --> F[Repository Interface]
        G[Domain Models]
    end
    
    subgraph "Data Layer"
        H[Repository Implementation] --> I[Local Database]
        H --> J[Data Models]
        F --> H
    end
    
    B --> E
    E --> B
```

### Architecture Layers

#### 1. Presentation Layer (UI)
- **Composable Screens**: Jetpack Compose UI components
- **ViewModels**: Handle UI state and business logic coordination
- **UiState**: Immutable state objects representing screen state
- **Intents**: User actions that trigger state changes

#### 2. Domain Layer (Business Logic)
- **Use Cases**: Single responsibility business operations
- **Repository Interfaces**: Contracts for data access
- **Domain Models**: Core business entities

#### 3. Data Layer
- **Repository Implementation**: Data access coordination
- **Local Database**: Room database for persistence
- **Data Models**: Database entities and DTOs

## Component Architecture

```mermaid
graph LR
    subgraph "UI Components"
        A[MainActivity] --> B[TodoListScreen]
        A --> C[AddTodoScreen]
        A --> D[EditTodoScreen]
        A --> E[CompletedTasksScreen]
        
        B --> F[TodoItem]
        B --> G[NavigationTabs]
        B --> H[FloatingActionButton]
    end
    
    subgraph "ViewModels"
        I[TodoListViewModel]
        J[AddTodoViewModel]
        K[EditTodoViewModel]
    end
    
    subgraph "Use Cases"
        L[GetTodosUseCase]
        M[AddTodoUseCase]
        N[UpdateTodoUseCase]
        O[DeleteTodoUseCase]
        P[ToggleCompleteUseCase]
    end
    
    B --> I
    C --> J
    D --> K
    
    I --> L
    I --> O
    I --> P
    J --> M
    K --> N
```

## Data Model

### Entity Relationship Diagram

```mermaid
erDiagram
    TODO {
        int id PK
        string title
        string description
        boolean isCompleted
        datetime createdAt
        datetime updatedAt
    }
    
    TODO_CATEGORY {
        int id PK
        string name
        string color
    }
    
    TODO ||--o{ TODO_CATEGORY : belongs_to
```

### Domain Models

```kotlin
data class Todo(
    val id: Long = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class TodoCategory(
    val id: Long = 0,
    val name: String,
    val color: String
)
```

## Data Flow

```mermaid
sequenceDiagram
    participant U as User
    participant V as ViewModel
    participant UC as UseCase
    participant R as Repository
    participant DB as Database
    
    U->>V: User Intent (Add Todo)
    V->>UC: Execute AddTodoUseCase
    UC->>R: Insert Todo
    R->>DB: Save to Database
    DB-->>R: Success/Failure
    R-->>UC: Result
    UC-->>V: Update State
    V-->>U: Emit New UiState
```

## Screen Flow

```mermaid
graph TD
    A[Main TODO Screen] --> B[Add TODO Screen]
    A --> C[Edit TODO Screen]
    A --> D[Completed Tasks Screen]
    
    B --> A
    C --> A
    D --> A
    
    A --> |FAB Click| B
    A --> |Edit Icon| C
    A --> |Completed Tab| D
    A --> |Back Navigation| A
```

## Test Case Flow

### Testing Strategy Flow

```mermaid
graph TD
    A[Code Changes] --> B[Unit Tests]
    B --> C[Integration Tests]
    C --> D[UI Tests]
    D --> E[Manual Testing]
    E --> F[Code Review]
    F --> G[Deployment]
    
    B --> H{Tests Pass?}
    C --> I{Integration OK?}
    D --> J{UI Flows OK?}
    
    H --> |No| K[Fix Issues]
    I --> |No| K
    J --> |No| K
    K --> A
    
    H --> |Yes| C
    I --> |Yes| D
    J --> |Yes| E
```

### Test Case Categories

#### 1. Unit Test Cases (35 tests total)

**ViewModel Tests (15 tests)**
- TodoListViewModel: 6 tests
  - Load todos successfully
  - Handle loading state
  - Handle error state
  - Delete todo functionality
  - Toggle complete functionality
  - Filter todos (all/completed)

- AddTodoViewModel: 5 tests
  - Validate title input
  - Validate description input
  - Add todo successfully
  - Handle add todo error
  - Reset form state

- EditTodoViewModel: 4 tests
  - Load existing todo
  - Update todo successfully
  - Handle update error
  - Validate input fields

**Use Case Tests (12 tests)**
- GetTodosUseCase: 3 tests
  - Get all todos
  - Get completed todos
  - Handle empty list

- AddTodoUseCase: 2 tests
  - Add valid todo
  - Handle invalid input

- UpdateTodoUseCase: 2 tests
  - Update existing todo
  - Handle non-existent todo

- DeleteTodoUseCase: 2 tests
  - Delete existing todo
  - Handle non-existent todo

- ToggleCompleteUseCase: 3 tests
  - Mark todo as complete
  - Mark todo as incomplete
  - Handle invalid todo ID

**Repository Tests (8 tests)**
- TodoRepository: 8 tests
  - Insert todo
  - Update todo
  - Delete todo
  - Get all todos
  - Get completed todos
  - Get todo by ID
  - Handle database errors
  - Cache management

#### 2. Integration Test Cases (15 tests total)

**Database Integration (8 tests)**
- Room database operations
- Data consistency checks
- Transaction handling
- Migration testing
- CRUD operations flow
- Relationship integrity
- Concurrent access
- Performance under load

**End-to-End Flow Tests (7 tests)**
- Complete add todo flow
- Complete edit todo flow
- Complete delete todo flow
- Complete toggle flow
- Navigation between screens
- State persistence
- Error handling flow

#### 3. UI Test Cases (20 tests total)

**Screen Tests (12 tests)**
- TodoListScreen: 4 tests
  - Display todos correctly
  - Navigation tabs work
  - FAB functionality
  - Item actions (edit, delete, complete)

- AddTodoScreen: 3 tests
  - Form input validation
  - Add button functionality
  - Navigation back

- EditTodoScreen: 3 tests
  - Pre-populate fields
  - Update functionality
  - Cancel functionality

- CompletedTasksScreen: 2 tests
  - Display completed todos
  - Navigation back

**Navigation Tests (4 tests)**
- Screen transitions
- Back navigation
- Deep linking
- State preservation

**Accessibility Tests (4 tests)**
- Screen reader support
- Content descriptions
- Focus management
- Keyboard navigation

## Testing Requirements Summary

| Test Type | Number of Tests | Coverage Target |
|-----------|----------------|-----------------|
| Unit Tests | 35 | 90%+ |
| Integration Tests | 15 | 80%+ |
| UI Tests | 20 | 70%+ |
| **Total** | **70** | **85%+** |

## Feature Release Prioritization

### Release Strategy

```mermaid
gantt
    title Feature Release Timeline
    dateFormat  YYYY-MM-DD
    section Phase 1 - MVP
    Core Setup          :2025-09-08, 5d
    Basic CRUD          :2025-09-13, 10d
    UI Implementation   :2025-09-23, 8d
    Testing & Bug Fixes :2025-10-01, 5d
    section Phase 2 - Enhanced UX
    Animations          :2025-10-06, 3d
    Error Handling      :2025-10-09, 4d
    Performance Opt     :2025-10-13, 3d
    section Phase 3 - Advanced Features
    Categories          :2025-10-16, 7d
    Search              :2025-10-23, 5d
    Due Dates           :2025-10-28, 6d
    section Phase 4 - Scale & Polish
    Data Sync           :2025-11-03, 10d
    Backup/Restore      :2025-11-13, 5d
    Advanced Analytics  :2025-11-18, 7d
```

### Phase 1: MVP (Minimum Viable Product) - 4 weeks
**Priority: CRITICAL**
- Basic CRUD operations (Create, Read, Update, Delete)
- Core UI screens based on Figma designs
- Local data persistence with Room
- Basic navigation between screens
- Essential testing coverage

**User Value**: Functional todo app with core features
**Risk**: High - Foundation for entire app

### Phase 2: Enhanced User Experience - 2 weeks
**Priority: HIGH**
- Smooth animations and transitions
- Comprehensive error handling and validation
- Performance optimizations
- Accessibility improvements
- Polish UI based on user feedback

**User Value**: Smooth, professional user experience
**Risk**: Medium - Enhances user satisfaction

### Phase 3: Advanced Features - 3 weeks
**Priority: MEDIUM**
- Todo categories and tagging
- Search and filter functionality
- Due dates and reminders
- Batch operations
- Advanced sorting options

**User Value**: Power user features for better organization
**Risk**: Low - Additional value without core dependency

### Phase 4: Scale and Polish - 4 weeks
**Priority: LOW**
- Cloud sync capabilities
- Data backup and restore
- Usage analytics
- Advanced themes
- Widget support

**User Value**: Enterprise-grade features
**Risk**: Very Low - Nice-to-have features

### Feature Prioritization Matrix

| Feature | User Impact | Development Effort | Business Value | Priority |
|---------|-------------|-------------------|----------------|----------|
| CRUD Operations | High | Medium | High | P0 - MVP |
| UI Implementation | High | High | High | P0 - MVP |
| Data Persistence | High | Low | High | P0 - MVP |
| Animations | Medium | Low | Medium | P1 - Enhanced |
| Error Handling | High | Medium | Medium | P1 - Enhanced |
| Categories | Medium | Medium | Medium | P2 - Advanced |
| Search | Medium | Low | Low | P2 - Advanced |
| Cloud Sync | Low | High | Low | P3 - Scale |
| Analytics | Low | Medium | Low | P3 - Scale |

### Release Criteria

**Phase 1 Release Criteria:**
- All critical user journeys working
- 90%+ unit test coverage
- 80%+ integration test coverage
- Performance: App launch < 2 seconds
- Crash rate < 0.1%

**Phase 2 Release Criteria:**
- All animations smooth (60 FPS)
- Comprehensive error messaging
- Accessibility score > 90%
- User satisfaction > 4.0/5.0

**Phase 3 Release Criteria:**
- Advanced features fully functional
- Search response time < 100ms
- Category management intuitive
- Power user adoption > 30%

**Phase 4 Release Criteria:**
- Cloud sync 99.9% reliable
- Data backup/restore 100% accurate
- Analytics providing actionable insights
- Enterprise feature adoption > 10%

## Technology Stack

### Core Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVI + Clean Architecture
- **Database**: Room (SQLite)
- **Dependency Injection**: Hilt/Dagger
- **Navigation**: Compose Navigation

### Additional Libraries
- **Coroutines**: For asynchronous operations
- **StateFlow/LiveData**: For reactive state management
- **Material Design 3**: For UI components and theming
- **Accompanist**: For additional Compose utilities

## UI Theme System

Based on the Figma designs, the app uses a consistent purple theme:

### Color Palette
- **Primary**: Purple (#9395D4)
- **Background**: Light Purple/Lavender (#D6D7EF)
- **Surface**: White (#FFFFFF)
- **On Surface**: Dark Gray for text
- **Shadow**: Black with 25% opacity

### Typography
- **Font Family**: Jost
- **Title**: 24sp, SemiBold
- **Body**: 13sp, SemiBold for todo titles
- **Caption**: 10sp, Regular for descriptions

## Performance Considerations

1. **Database Optimization**: Proper indexing for queries
2. **UI Performance**: Lazy loading for large lists
3. **Memory Management**: Proper lifecycle handling
4. **State Management**: Efficient state updates and recomposition

This design provides a scalable, maintainable foundation for the TODO application while staying true to the aesthetic and functional requirements outlined in the Figma designs.
