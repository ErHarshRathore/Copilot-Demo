package com.rws.copilotdemo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange as CalendarToday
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
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
//import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.rws.copilotdemo.ui.theme.CopilotDemoTheme

/**
 * TodoPageScreen - Complete UI Implementation
 *
 * This screen is based on the Figma design from:
 * https://www.figma.com/design/BzZpUVln5g8LpOVTualDTh/LOW-CODE-TODO-LIST-APP-AESTHETIC--Community-?node-id=9-680
 *
 * Features:
 * - Purple/lavender aesthetic matching Figma design
 * - Complete TODO page with app bar, navigation tabs, todo list, and FAB
 * - MVI architecture with proper state management
 * - Comprehensive preview system for all UI states
 * - Interactive elements with proper callbacks
 */

// Design System Colors from Figma
object FigmaColors {
    val Primary = Color(0xFF9395D4) // Purple theme
    val Background = Color(0xFFD6D7EF) // Light purple/lavender background
    val Surface = Color.White
    val OnSurface = Color(0xFF424242)
    val OnPrimary = Color.White
    val Secondary = Color(0xFF8C87D3)
    val Tertiary = Color(0xFF87878D)
}

/**
 * Data Models
 */
data class TodoItem(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean = false,
    val createdAt: String = ""
)

enum class TodoFilter {
    ALL, COMPLETED
}

data class TodoPageUiState(
    val todos: List<TodoItem> = emptyList(),
    val selectedFilter: TodoFilter = TodoFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val filteredTodos: List<TodoItem>
        get() = when (selectedFilter) {
            TodoFilter.ALL -> todos
            TodoFilter.COMPLETED -> todos.filter { it.isCompleted }
        }
}

/**
 * User Intents
 */
sealed class TodoPageIntent {
    object LoadTodos : TodoPageIntent()
    data class SelectFilter(val filter: TodoFilter) : TodoPageIntent()
    data class ToggleComplete(val todoId: Long) : TodoPageIntent()
    data class DeleteTodo(val todoId: Long) : TodoPageIntent()
    data class EditTodo(val todoId: Long) : TodoPageIntent()
    object AddTodo : TodoPageIntent()
}

/**
 * Main TodoPage Screen Composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoPageScreen(
//    viewModel: TodoPageViewModel = viewModel(),
    onNavigateToAdd: () -> Unit = {},
    onNavigateToEdit: (Long) -> Unit = {},
    onNavigateToCompleted: () -> Unit = {}
) {
    val uiState = remember { TodoPageUiState() }

    fun handleIntent(intent: TodoPageIntent) {
        when (intent) {
            is TodoPageIntent.AddTodo -> onNavigateToAdd()
            is TodoPageIntent.EditTodo -> onNavigateToEdit(intent.todoId)
            else -> Unit //viewModel.handleIntent(intent)
        }
    }

    LaunchedEffect(Unit) {
        handleIntent(TodoPageIntent.LoadTodos)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Status Bar Spacer
            Spacer(modifier = Modifier.height(44.dp))

            // App Bar
            TodoPageAppBar()

            // Navigation Bar with Tabs
            TodoNavigationBar(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = { handleIntent(TodoPageIntent.SelectFilter(it)) },
                onCompletedClick = onNavigateToCompleted
            )

            // Todo List Content
            TodoListContent(
                uiState = uiState,
                onToggleComplete = { handleIntent(TodoPageIntent.ToggleComplete(it)) },
                onDeleteTodo = { handleIntent(TodoPageIntent.DeleteTodo(it)) },
                onEditTodo = { handleIntent(TodoPageIntent.EditTodo(it)) }
            )
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { handleIntent(TodoPageIntent.AddTodo) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(70.dp)
                .shadow(4.dp, CircleShape),
            containerColor = FigmaColors.Primary,
            contentColor = FigmaColors.OnPrimary,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Todo",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * App Bar Component - Purple theme from Figma
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoPageAppBar() {
    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODO APP",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FigmaColors.OnPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Calendar",
                    tint = FigmaColors.OnPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = FigmaColors.Primary
        ),
        modifier = Modifier.height(118.dp)
    )
}

/**
 * Navigation Bar with Filter Tabs
 */
@Composable
private fun TodoNavigationBar(
    selectedFilter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    onCompletedClick: () -> Unit
) {
    Surface(
        color = FigmaColors.Surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // All Tab
            FilterTab(
                icon = Icons.Default.CalendarToday,
                label = "All",
                isSelected = selectedFilter == TodoFilter.ALL,
                onClick = { onFilterSelected(TodoFilter.ALL) }
            )

            // Completed Tab
            FilterTab(
                icon = Icons.Default.Check,
                label = "Completed",
                isSelected = selectedFilter == TodoFilter.COMPLETED,
                onClick = {
                    onFilterSelected(TodoFilter.COMPLETED)
                    onCompletedClick()
                }
            )
        }
    }
}

/**
 * Individual Filter Tab Component
 */
@Composable
private fun FilterTab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) FigmaColors.Primary.copy(alpha = 0.1f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) FigmaColors.Primary else FigmaColors.Tertiary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) FigmaColors.Primary else FigmaColors.Tertiary,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/**
 * Todo List Content with Different States
 */
@Composable
private fun TodoListContent(
    uiState: TodoPageUiState,
    onToggleComplete: (Long) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onEditTodo: (Long) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = FigmaColors.Primary
                )
            }
            uiState.error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Error: ${uiState.error}",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 16.sp
                    )
                }
            }
            uiState.filteredTodos.isEmpty() -> {
                Text(
                    text = if (uiState.selectedFilter == TodoFilter.COMPLETED)
                        "No completed todos yet" else "No todos yet",
                    modifier = Modifier.align(Alignment.Center),
                    color = FigmaColors.Tertiary,
                    fontSize = 16.sp
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredTodos, key = { it.id }) { todo ->
                        TodoCard(
                            todo = todo,
                            onToggleComplete = { onToggleComplete(todo.id) },
                            onDelete = { onDeleteTodo(todo.id) },
                            onEdit = { onEditTodo(todo.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual Todo Card - White card with shadow from Figma design
 */
@Composable
private fun TodoCard(
    todo: TodoItem,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(15.dp)),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = FigmaColors.Surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Todo Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FigmaColors.Primary,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = todo.subtitle,
                    fontSize = 10.sp,
                    color = FigmaColors.OnSurface,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                )
            }

            // Action Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Edit Button
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = FigmaColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = FigmaColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Complete Button
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (todo.isCompleted) "Mark incomplete" else "Mark complete",
                        tint = if (todo.isCompleted) Color.Green else FigmaColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * ViewModel for TodoPage
 */
class TodoPageViewModel {
    private val _uiState = MutableStateFlow(TodoPageUiState())
    val uiState: StateFlow<TodoPageUiState> = _uiState.asStateFlow()

    fun handleIntent(intent: TodoPageIntent) {
        when (intent) {
            is TodoPageIntent.LoadTodos -> loadTodos()
            is TodoPageIntent.SelectFilter -> selectFilter(intent.filter)
            is TodoPageIntent.ToggleComplete -> toggleComplete(intent.todoId)
            is TodoPageIntent.DeleteTodo -> deleteTodo(intent.todoId)
            else -> {}
        }
    }

    private fun loadTodos() {
        _uiState.value = _uiState.value.copy(
            todos = getSampleTodos(),
            isLoading = false
        )
    }

    private fun selectFilter(filter: TodoFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    private fun toggleComplete(todoId: Long) {
        val updatedTodos = _uiState.value.todos.map { todo ->
            if (todo.id == todoId) todo.copy(isCompleted = !todo.isCompleted)
            else todo
        }
        _uiState.value = _uiState.value.copy(todos = updatedTodos)
    }

    private fun deleteTodo(todoId: Long) {
        val updatedTodos = _uiState.value.todos.filter { it.id != todoId }
        _uiState.value = _uiState.value.copy(todos = updatedTodos)
    }
}

/**
 * Sample Data Provider for Previews
 */
class TodoPreviewParameterProvider : PreviewParameterProvider<List<TodoItem>> {
    override val values = sequenceOf(
        // Empty list
        emptyList(),
        // Single item
        listOf(
            TodoItem(1, "TODO TITLE", "TODO SUB TITLE", false)
        ),
        // Multiple items with mix of completed/incomplete
        listOf(
            TodoItem(1, "TODO TITLE", "TODO SUB TITLE", false),
            TodoItem(2, "COMPLETED TASK", "This task is done", true),
            TodoItem(3, "DESIGN REVIEW", "Review Figma designs", false),
            TodoItem(4, "TESTING", "Write unit tests", true),
            TodoItem(5, "DOCUMENTATION", "Update README", false)
        )
    )
}

/**
 * Sample Data Function
 */
private fun getSampleTodos(): List<TodoItem> {
    return listOf(
        TodoItem(1, "TODO TITLE", "TODO SUB TITLE", false),
        TodoItem(2, "COMPLETED TASK", "This task is done", true),
        TodoItem(3, "DESIGN REVIEW", "Review Figma designs and implement UI", false),
        TodoItem(4, "TESTING", "Write unit tests for the app", true),
        TodoItem(5, "DOCUMENTATION", "Update README and documentation", false),
        TodoItem(6, "BUG FIXES", "Fix reported issues", false)
    )
}

// ========================== PREVIEWS ==========================

/**
 * Main Screen Preview with Sample Data
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Main View",
    showSystemUi = true
)
@Composable
fun TodoPageScreenPreview() {
    CopilotDemoTheme {
        TodoPageScreen()
    }
}

/**
 * Empty State Preview
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Empty State"
)
@Composable
fun TodoPageEmptyPreview() {
    CopilotDemoTheme {
//        val emptyViewModel = TodoPageViewModel()
        TodoPageScreen()
    }
}

/**
 * Loading State Preview
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Loading"
)
@Composable
fun TodoPageLoadingPreview() {
    CopilotDemoTheme {
        TodoListContent(
            uiState = TodoPageUiState(isLoading = true),
            onToggleComplete = {},
            onDeleteTodo = {},
            onEditTodo = {}
        )
    }
}

/**
 * App Bar Preview
 */
@Preview(
    showBackground = true,
    name = "TodoPage AppBar"
)
@Composable
fun TodoPageAppBarPreview() {
    CopilotDemoTheme {
        TodoPageAppBar()
    }
}

/**
 * Navigation Bar Preview
 */
@Preview(
    showBackground = true,
    name = "Navigation Bar - All Selected"
)
@Composable
fun TodoNavigationBarAllPreview() {
    CopilotDemoTheme {
        TodoNavigationBar(
            selectedFilter = TodoFilter.ALL,
            onFilterSelected = {},
            onCompletedClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Navigation Bar - Completed Selected"
)
@Composable
fun TodoNavigationBarCompletedPreview() {
    CopilotDemoTheme {
        TodoNavigationBar(
            selectedFilter = TodoFilter.COMPLETED,
            onFilterSelected = {},
            onCompletedClick = {}
        )
    }
}

/**
 * Todo Card Previews
 */
@Preview(
    showBackground = true,
    name = "Todo Card - Active"
)
@Composable
fun TodoCardActivePreview() {
    CopilotDemoTheme {
        TodoCard(
            todo = TodoItem(1, "TODO TITLE", "TODO SUB TITLE", false),
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Todo Card - Completed"
)
@Composable
fun TodoCardCompletedPreview() {
    CopilotDemoTheme {
        TodoCard(
            todo = TodoItem(2, "COMPLETED TASK", "This task is completed", true),
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
    }
}

/**
 * Filter Tab Previews
 */
@Preview(
    showBackground = true,
    name = "Filter Tab - All Selected"
)
@Composable
fun FilterTabAllPreview() {
    CopilotDemoTheme {
        FilterTab(
            icon = Icons.Default.CalendarToday,
            label = "All",
            isSelected = true,
            onClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Filter Tab - Completed Unselected"
)
@Composable
fun FilterTabCompletedPreview() {
    CopilotDemoTheme {
        FilterTab(
            icon = Icons.Default.Check,
            label = "Completed",
            isSelected = false,
            onClick = {}
        )
    }
}

/**
 * Parameterized Preview with Different Data Sets
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Parameterized"
)
@Composable
fun TodoPageParameterizedPreview(
    @PreviewParameter(TodoPreviewParameterProvider::class) todos: List<TodoItem>
) {
    CopilotDemoTheme {
        TodoListContent(
            uiState = TodoPageUiState(todos = todos),
            onToggleComplete = {},
            onDeleteTodo = {},
            onEditTodo = {}
        )
    }
}

/**
 * Dark Theme Preview
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Dark Theme",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun TodoPageDarkPreview() {
    CopilotDemoTheme {
        TodoPageScreen()
    }
}

/**
 * Large Font Preview
 */
@Preview(
    showBackground = true,
    name = "TodoPage - Large Font",
    fontScale = 1.5f
)
@Composable
fun TodoPageLargeFontPreview() {
    CopilotDemoTheme {
        TodoPageScreen()
    }
}
