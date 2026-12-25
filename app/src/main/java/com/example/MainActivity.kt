package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.ai.configureAppCheck
import com.example.data.Localization
import com.example.data.local.BookmarkEntity
import com.example.data.local.MathDatabase
import com.example.data.local.SavedSolutionEntity
import com.example.model.AppLanguage
import com.example.ui.components.StarrySkyBackground
import com.example.ui.home.HomeScreen
import com.example.ui.learn.LearnScreen
import com.example.ui.learn.LearnTab
import com.example.ui.legal.TermsOfServiceScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.saved.SavedScreen
import com.example.ui.solver.AiSolverScreen
import com.example.ui.theme.MathMadeEasyTheme
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    LEARN,
    SOLVER,
    SAVED,
    PROFILE
}

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val db = MathDatabase.getDatabase(applicationContext)
        val mathDao = db.mathDao()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkMode by remember { mutableStateOf(systemDark) }
            var currentLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
            var currentTab by remember { mutableStateOf(MainTab.HOME) }
            var showTermsScreen by remember { mutableStateOf(false) }

            // Dynamic arguments passed between screens
            var solverInitialQuestion by remember { mutableStateOf<String?>(null) }
            var learnInitialLevel by remember { mutableStateOf<Int?>(null) }
            var learnInitialTab by remember { mutableStateOf(LearnTab.CURRICULUM) }
            var learnNavTrigger by remember { mutableIntStateOf(0) }

            // Room DB Flows
            val savedSolutions by mathDao.getAllSavedSolutions().collectAsStateWithLifecycle(initialValue = emptyList())
            val bookmarks by mathDao.getAllBookmarks().collectAsStateWithLifecycle(initialValue = emptyList())
            val quizRecords by mathDao.getAllQuizRecords().collectAsStateWithLifecycle(initialValue = emptyList())

            val bookmarkedIds = remember(bookmarks) {
                bookmarks.map { it.itemId }.toSet()
            }

            // System Back Handling
            BackHandler(enabled = showTermsScreen || currentTab != MainTab.HOME) {
                if (showTermsScreen) {
                    showTermsScreen = false
                } else {
                    currentTab = MainTab.HOME
                }
            }

            // RTL support for Urdu and Arabic
            val layoutDirection = if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                MathMadeEasyTheme(darkTheme = isDarkMode) {
                    Scaffold(
                        topBar = {
                            if (!showTermsScreen && currentTab != MainTab.HOME) {
                                val tabTitle = when (currentTab) {
                                    MainTab.HOME -> Localization.getString("app_title", currentLanguage)
                                    MainTab.LEARN -> "${Localization.getString("nav_learn", currentLanguage)} & Curriculum"
                                    MainTab.SOLVER -> "AI Math Solver"
                                    MainTab.SAVED -> Localization.getString("nav_saved", currentLanguage)
                                    MainTab.PROFILE -> Localization.getString("nav_profile", currentLanguage)
                                }
                                TopAppBar(
                                    title = {
                                        Text(
                                            text = tabTitle,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    },
                                    actions = {
                                        // Quick Dark Mode toggle in TopAppBar
                                        IconButton(onClick = { isDarkMode = !isDarkMode }) {
                                            Icon(
                                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = "Toggle Theme"
                                            )
                                        }
                                        // Quick Language Switcher shortcut
                                        TextButton(onClick = { currentTab = MainTab.PROFILE }) {
                                            Text(
                                                text = currentLanguage.code.uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                            }
                        },
                        bottomBar = {
                            if (!showTermsScreen) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.testTag("bottom_nav_bar")
                                ) {
                                NavigationBarItem(
                                    selected = currentTab == MainTab.HOME,
                                    onClick = { currentTab = MainTab.HOME },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text(Localization.getString("nav_home", currentLanguage)) },
                                    modifier = Modifier.testTag("nav_tab_home")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.LEARN,
                                    onClick = { currentTab = MainTab.LEARN },
                                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Learn") },
                                    label = { Text(Localization.getString("nav_learn", currentLanguage)) },
                                    modifier = Modifier.testTag("nav_tab_learn")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.SOLVER,
                                    onClick = { currentTab = MainTab.SOLVER },
                                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Solver") },
                                    label = { Text(Localization.getString("nav_solver", currentLanguage)) },
                                    modifier = Modifier.testTag("nav_tab_solver")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.SAVED,
                                    onClick = { currentTab = MainTab.SAVED },
                                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Saved") },
                                    label = { Text(Localization.getString("nav_saved", currentLanguage)) },
                                    modifier = Modifier.testTag("nav_tab_saved")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.PROFILE,
                                    onClick = { currentTab = MainTab.PROFILE },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                                    label = { Text(Localization.getString("nav_profile", currentLanguage)) },
                                    modifier = Modifier.testTag("nav_tab_profile")
                                )
                            }
                        }
                    }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            // In dark mode, render animated glowing stars in the black cosmic night sky
                            if (isDarkMode) {
                                StarrySkyBackground(modifier = Modifier.fillMaxSize())
                            }

                            if (showTermsScreen) {
                                TermsOfServiceScreen(
                                    onNavigateBack = { showTermsScreen = false },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                val screenModifier = Modifier.padding(innerPadding)

                                when (currentTab) {
                                    MainTab.HOME -> {
                                        HomeScreen(
                                            currentLanguage = currentLanguage,
                                            onNavigateToSolver = { q ->
                                                solverInitialQuestion = q
                                                currentTab = MainTab.SOLVER
                                            },
                                            onNavigateToLearnLevel = { lvl ->
                                                learnInitialLevel = lvl
                                                learnInitialTab = LearnTab.CURRICULUM
                                                learnNavTrigger++
                                                currentTab = MainTab.LEARN
                                            },
                                            onNavigateToFormulas = {
                                                learnInitialTab = LearnTab.FORMULAS
                                                learnNavTrigger++
                                                currentTab = MainTab.LEARN
                                            },
                                            onNavigateToTricks = {
                                                learnInitialTab = LearnTab.TRICKS
                                                learnNavTrigger++
                                                currentTab = MainTab.LEARN
                                            },
                                            onNavigateToCalculators = {
                                                learnInitialTab = LearnTab.CALCULATORS
                                                learnNavTrigger++
                                                currentTab = MainTab.LEARN
                                            },
                                            onNavigateToTerms = {
                                                showTermsScreen = true
                                            },
                                            modifier = screenModifier
                                        )
                                    }

                                    MainTab.LEARN -> {
                                        LearnScreen(
                                            currentLanguage = currentLanguage,
                                            onSolveRequested = { q ->
                                                solverInitialQuestion = q
                                                currentTab = MainTab.SOLVER
                                            },
                                            onBookmarkToggle = { id, type, title, subtitle ->
                                                lifecycleScope.launch {
                                                    if (bookmarkedIds.contains(id)) {
                                                        mathDao.deleteBookmark(id)
                                                    } else {
                                                        mathDao.insertBookmark(BookmarkEntity(id, type, title, subtitle))
                                                    }
                                                }
                                            },
                                            bookmarkedIds = bookmarkedIds,
                                            initialLevel = learnInitialLevel,
                                            initialTab = learnInitialTab,
                                            navRequestId = learnNavTrigger,
                                            modifier = screenModifier
                                        )
                                    }

                                    MainTab.SOLVER -> {
                                        AiSolverScreen(
                                            currentLanguage = currentLanguage,
                                            onSaveSolution = { q, sol, ans, topic, lvl ->
                                                lifecycleScope.launch {
                                                    mathDao.insertSavedSolution(
                                                        SavedSolutionEntity(
                                                            question = q,
                                                            solutionText = sol,
                                                            finalAnswer = ans,
                                                            topic = topic,
                                                            explanationLevel = lvl
                                                        )
                                                    )
                                                }
                                            },
                                            initialQuestion = solverInitialQuestion,
                                            modifier = screenModifier
                                        )
                                    }

                                    MainTab.SAVED -> {
                                        SavedScreen(
                                            savedSolutions = savedSolutions,
                                            bookmarks = bookmarks,
                                            quizRecords = quizRecords,
                                            onDeleteSolution = { id ->
                                                lifecycleScope.launch { mathDao.deleteSavedSolution(id) }
                                            },
                                            onDeleteBookmark = { id ->
                                                lifecycleScope.launch { mathDao.deleteBookmark(id) }
                                            },
                                            onOpenSolution = { q ->
                                                solverInitialQuestion = q
                                                currentTab = MainTab.SOLVER
                                            },
                                            modifier = screenModifier
                                        )
                                    }

                                    MainTab.PROFILE -> {
                                        ProfileScreen(
                                            currentLanguage = currentLanguage,
                                            onLanguageChange = { currentLanguage = it },
                                            isDarkMode = isDarkMode,
                                            onDarkModeToggle = { isDarkMode = it },
                                            onNavigateToTerms = { showTermsScreen = true },
                                            modifier = screenModifier
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
