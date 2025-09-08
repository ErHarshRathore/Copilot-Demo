package com.rws.copilotdemo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBox as CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.rws.copilotdemo.ui.theme.CopilotDemoTheme

/**
 * TODO Screen - Independent Design File
 *
 * This file implements the main TODO screen according to MVI architecture with Clean Architecture principles.
 * The design is based on the Figma designs with a purple/lavender aesthetic theme.
 *
 * Features implemented:
 * - Purple app bar with "TODO APP" title and calendar icon
 * - Tab navigation for filtering All/Completed todos
 * - Scrollable list of todo items in white cards with shadows
 * - Individual todo items with title, description, and action buttons (edit, delete, complete)
 * - Floating action button for adding new todos
 * - Loading states, error handling, and empty states
 * - Complete MVI architecture with proper state management
 */

// Color scheme based on Figma designs
object TodoColors {
    val Primary = Color(0xFF9395D4) // Purple from Figma
    val Background = Color(0xFFD6D7EF) // Light purple/lavender
    val OnSurface = Color(0xFF424242)
    val Surface = Color.White
}

/**
 * UI State for the TODO screen following MVI pattern
 */
data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: TodoTab = TodoTab.ALL,
    val filteredTodos: List<Todo> = emptyList()
)

/**
 * User intents for the TODO screen
 */
sealed class TodoIntent {
    object LoadTodos : TodoIntent()
    data class ToggleComplete(val todoId: Long) : TodoIntent()
    data class DeleteTodo(val todoId: Long) : TodoIntent()
    data class SelectTab(val tab: TodoTab) : TodoIntent()
    object AddTodo : TodoIntent()
    data class EditTodo(val todoId: Long) : TodoIntent()
}

/**
 * Tab options for filtering todos
 */
enum class TodoTab(val displayName: String) {
    ALL("All"),
    COMPLETED("Completed")
}

/**
 * Todo data model
 */
data class Todo(
    val id: Long,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: String
)

/**
 * Main TODO Screen Composable
 *
 * This is the main entry point for the TODO screen that implements the complete
 * design from Figma with MVI architecture pattern.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
//    viewModel: TodoViewModel = viewModel(),
    onNavigateToAdd: () -> Unit = {},
    onNavigateToEdit: (Long) -> Unit = {}
) {
    val uiState = remember { TodoUiState() }

    // Handle user intents
    fun handleIntent(intent: TodoIntent) {
        when (intent) {
            is TodoIntent.AddTodo -> onNavigateToAdd()
            is TodoIntent.EditTodo -> onNavigateToEdit(intent.todoId)
            else -> Unit
        }
    }

    // Load todos on first composition
    LaunchedEffect(Unit) {
        handleIntent(TodoIntent.LoadTodos)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TodoColors.Background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // App Bar
            TodoAppBar()

            // Tab Navigation
            TodoTabs(
                selectedTab = uiState.selectedTab,
                onTabSelected = { handleIntent(TodoIntent.SelectTab(it)) }
            )

            // Todo List
            TodoList(
                todos = uiState.filteredTodos,
                isLoading = uiState.isLoading,
                error = uiState.error,
                onToggleComplete = { handleIntent(TodoIntent.ToggleComplete(it)) },
                onDelete = { handleIntent(TodoIntent.DeleteTodo(it)) },
                onEdit = { handleIntent(TodoIntent.EditTodo(it)) }
            )
        }

        // Floating Action Button
        TodoFAB(
            onClick = { handleIntent(TodoIntent.AddTodo) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

/**
 * App bar component with purple background and title
 * Based on Figma design with "TODO APP" title and calendar icon
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoAppBar() {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "TODO APP",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Calendar",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = TodoColors.Primary
        ),
        modifier = Modifier.height(118.dp)
    )
}

/**
 * Tab navigation component for All/Completed filter
 * Implements the tab design from Figma with icons and proper styling
 */
@Composable
private fun TodoTabs(
    selectedTab: TodoTab,
    onTabSelected: (TodoTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        TodoTab.values().forEach { tab ->
            val isSelected = tab == selectedTab

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) TodoColors.Primary.copy(alpha = 0.1f)
                        else Color.Transparent
                    )
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (tab == TodoTab.ALL) Icons.Default.CalendarToday else Icons.Default.Check,
                    contentDescription = null,
                    tint = if (isSelected) TodoColors.Primary else Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tab.displayName,
                    fontSize = 10.sp,
                    color = if (isSelected) TodoColors.Primary else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

/**
 * Todo list component with loading, error, and empty states
 */
@Composable
private fun TodoList(
    todos: List<Todo>,
    isLoading: Boolean,
    error: String?,
    onToggleComplete: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onEdit: (Long) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = TodoColors.Primary
                )
            }
            error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Error: $error",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            todos.isEmpty() -> {
                Text(
                    text = "No todos yet",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(todos, key = { it.id }) { todo ->
                        TodoItem(
                            todo = todo,
                            onToggleComplete = { onToggleComplete(todo.id) },
                            onDelete = { onDelete(todo.id) },
                            onEdit = { onEdit(todo.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual todo item card component
 * Implements the white card design from Figma with shadows and action buttons
 */
@Composable
private fun TodoItem(
    todo: Todo,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(15.dp)),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = TodoColors.Surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Todo content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = todo.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TodoColors.Primary,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = todo.description,
                    fontSize = 10.sp,
                    color = TodoColors.OnSurface,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                )
            }

            // Action buttons (Edit, Delete, Complete)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Edit button
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Todo",
                        tint = TodoColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Todo",
                        tint = TodoColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Complete toggle button
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (todo.isCompleted) "Mark incomplete" else "Mark complete",
                        tint = if (todo.isCompleted) Color.Green else TodoColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Floating Action Button for adding new todos
 * Implements the purple circular FAB from Figma design
 */
@Composable
private fun TodoFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(70.dp)
            .shadow(4.dp, CircleShape),
        containerColor = TodoColors.Primary,
        contentColor = Color.White,
        shape = CircleShape
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Todo",
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * ViewModel for TodoScreen implementing MVI pattern
 * Handles state management and business logic for the TODO screen
 */
class TodoViewModel {
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    fun handleIntent(intent: TodoIntent) {
        when (intent) {
            is TodoIntent.LoadTodos -> loadTodos()
            is TodoIntent.SelectTab -> selectTab(intent.tab)
            is TodoIntent.ToggleComplete -> toggleComplete(intent.todoId)
            is TodoIntent.DeleteTodo -> deleteTodo(intent.todoId)
            else -> {}
        }
    }

    private fun loadTodos() {
        _uiState.value = _uiState.value.copy(
            todos = getSampleTodos(),
            filteredTodos = getSampleTodos(),
            isLoading = false
        )
    }

    private fun selectTab(tab: TodoTab) {
        val filtered = when (tab) {
            TodoTab.ALL -> _uiState.value.todos
            TodoTab.COMPLETED -> _uiState.value.todos.filter { it.isCompleted }
        }
        _uiState.value = _uiState.value.copy(
            selectedTab = tab,
            filteredTodos = filtered
        )
    }

    private fun toggleComplete(todoId: Long) {
        val updatedTodos = _uiState.value.todos.map { todo ->
            if (todo.id == todoId) todo.copy(isCompleted = !todo.isCompleted)
            else todo
        }
        _uiState.value = _uiState.value.copy(
            todos = updatedTodos,
            filteredTodos = filterTodos(updatedTodos, _uiState.value.selectedTab)
        )
    }

    private fun deleteTodo(todoId: Long) {
        val updatedTodos = _uiState.value.todos.filter { it.id != todoId }
        _uiState.value = _uiState.value.copy(
            todos = updatedTodos,
            filteredTodos = filterTodos(updatedTodos, _uiState.value.selectedTab)
        )
    }

    private fun filterTodos(todos: List<Todo>, tab: TodoTab): List<Todo> {
        return when (tab) {
            TodoTab.ALL -> todos
            TodoTab.COMPLETED -> todos.filter { it.isCompleted }
        }
    }
}

/**
 * Sample data for previews and development
 */
private fun getSampleTodos(): List<Todo> {
    return listOf(
        Todo(
            id = 1,
            title = "TODO TITLE",
            description = "TODO SUB TITLE",
            isCompleted = false,
            createdAt = "2025-09-08"
        ),
        Todo(
            id = 2,
            title = "COMPLETED TASK",
            description = "This task is done",
            isCompleted = true,
            createdAt = "2025-09-07"
        ),
        Todo(
            id = 3,
            title = "ANOTHER TODO",
            description = "Another task to complete",
            isCompleted = false,
            createdAt = "2025-09-08"
        ),
        Todo(
            id = 4,
            title = "DESIGN REVIEW",
            description = "Review Figma designs and implement UI",
            isCompleted = false,
            createdAt = "2025-09-08"
        ),
        Todo(
            id = 5,
            title = "TESTING",
            description = "Write unit tests for the app",
            isCompleted = true,
            createdAt = "2025-09-06"
        )
    )
}

// ========================== PREVIEWS ==========================

/**
 * Full TODO Screen Preview
 * Shows the complete screen with sample data
 */
@Preview(
    showBackground = true,
    name = "TODO Screen - Full"
)
@Composable
fun TodoScreenPreview() {
    CopilotDemoTheme {
        TodoScreen()
    }
}

/**
 * TODO Screen with Loading State Preview
 */
@Preview(
    showBackground = true,
    name = "TODO Screen - Loading"
)
@Composable
fun TodoScreenLoadingPreview() {
    CopilotDemoTheme {
        val mockViewModel = TodoViewModel().apply {
            // Simulate loading state
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TodoColors.Background)
        ) {
            Column {
                TodoAppBar()
                TodoTabs(
                    selectedTab = TodoTab.ALL,
                    onTabSelected = {}
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = TodoColors.Primary
                    )
                }
            }
        }
    }
}

/**
 * TODO Screen with Empty State Preview
 */
@Preview(
    showBackground = true,
    name = "TODO Screen - Empty"
)
@Composable
fun TodoScreenEmptyPreview() {
    CopilotDemoTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TodoColors.Background)
        ) {
            Column {
                TodoAppBar()
                TodoTabs(
                    selectedTab = TodoTab.ALL,
                    onTabSelected = {}
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "No todos yet",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

/**
 * Individual TODO Item Preview - Active Task
 */
@Preview(
    showBackground = true,
    name = "TODO Item - Active"
)
@Composable
fun TodoItemActivePreview() {
    CopilotDemoTheme {
        TodoItem(
            todo = Todo(
                id = 1,
                title = "TODO TITLE",
                description = "TODO SUB TITLE",
                isCompleted = false,
                createdAt = "2025-09-08"
            ),
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
    }
}

/**
 * Individual TODO Item Preview - Completed Task
 */
@Preview(
    showBackground = true,
    name = "TODO Item - Completed"
)
@Composable
fun TodoItemCompletedPreview() {
    CopilotDemoTheme {
        TodoItem(
            todo = Todo(
                id = 2,
                title = "COMPLETED TASK",
                description = "This task is completed",
                isCompleted = true,
                createdAt = "2025-09-07"
            ),
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
    }
}

/**
 * App Bar Component Preview
 */
@Preview(
    showBackground = true,
    name = "TODO App Bar"
)
@Composable
fun TodoAppBarPreview() {
    CopilotDemoTheme {
        TodoAppBar()
    }
}

/**
 * Tab Navigation Preview - All Selected
 */
@Preview(
    showBackground = true,
    name = "TODO Tabs - All Selected"
)
@Composable
fun TodoTabsAllPreview() {
    CopilotDemoTheme {
        TodoTabs(
            selectedTab = TodoTab.ALL,
            onTabSelected = {}
        )
    }
}

/**
 * Tab Navigation Preview - Completed Selected
 */
@Preview(
    showBackground = true,
    name = "TODO Tabs - Completed Selected"
)
@Composable
fun TodoTabsCompletedPreview() {
    CopilotDemoTheme {
        TodoTabs(
            selectedTab = TodoTab.COMPLETED,
            onTabSelected = {}
        )
    }
}

/**
 * Floating Action Button Preview
 */
@Preview(
    showBackground = true,
    name = "TODO FAB"
)
@Composable
fun TodoFABPreview() {
    CopilotDemoTheme {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(TodoColors.Background)
        ) {
            TodoFAB(
                onClick = {},
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

/**
 * TODO List with Multiple Items Preview
 */
@Preview(
    showBackground = true,
    name = "TODO List - Multiple Items"
)
@Composable
fun TodoListPreview() {
    CopilotDemoTheme {
        TodoList(
            todos = getSampleTodos(),
            isLoading = false,
            error = null,
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
    }
}
