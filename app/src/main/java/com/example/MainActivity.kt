package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.screens.ActivitiesHubScreen
import com.example.ui.screens.ArtStudioScreen
import com.example.ui.screens.CultureAdiyamanScreen
import com.example.ui.screens.ExploreSection
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicHubScreen
import com.example.ui.screens.IslamicTab
import com.example.ui.screens.LogicHubScreen
import com.example.ui.screens.LogicPuzzleScreen
import com.example.ui.screens.MathWorldScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.NumberLearningScreen
import com.example.ui.screens.ParentalControlScreen
import com.example.ui.screens.RewardsDashboardScreen
import com.example.ui.screens.ScienceSocialEnglishScreen
import com.example.ui.screens.SpotDifferenceScreen
import com.example.ui.screens.StoriesLibraryScreen
import com.example.ui.screens.TurkishLearningScreen
import com.example.ui.theme.MinikKasifTheme
import com.example.viewmodel.MainViewModel

object AppRoutes {
  const val HOME = "home"
  const val ACTIVITIES = "activities"
  const val STORIES = "stories"
  const val REWARDS = "rewards"
  const val PARENT_PANEL = "parent_panel"

  const val TURKISH = "turkish"
  const val MATH = "math"
  const val NUMBERS = "numbers"
  const val LOGIC_HUB = "logic_hub"
  const val FLASHCARDS = "flashcards"
  const val SPOT_DIFF = "spot_diff"
  const val PATTERN_LOGIC = "pattern_logic"
  const val SCIENCE = "science"
  const val SOCIAL = "social"
  const val ENGLISH = "english"
  const val CULTURE = "culture"
  const val ISLAMIC_ELIFBA = "islamic_elifba"
  const val ISLAMIC_SURAH_DUA = "islamic_surah_dua"
  const val ISLAMIC_PROPHETS = "islamic_prophets"
  const val ISLAMIC_MORALS = "islamic_morals"
  const val ART = "art"
  const val MUSIC = "music"
}

private data class TopNavTab(
  val route: String,
  val labelTr: String,
  val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()

    setContent {
      MinikKasifTheme {
        val mainViewModel: MainViewModel = viewModel()
        val navController = rememberNavController()
        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            when (event) {
              Lifecycle.Event.ON_RESUME -> mainViewModel.setForegroundActive(true)
              Lifecycle.Event.ON_PAUSE -> mainViewModel.setForegroundActive(false)
              else -> Unit
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
          }
        }

        val topTabs = listOf(
          TopNavTab(AppRoutes.HOME, "Ana Sayfa", Icons.Rounded.Home),
          TopNavTab(AppRoutes.ACTIVITIES, "Etkinlikler", Icons.Rounded.Apps),
          TopNavTab(AppRoutes.STORIES, "Hikâyeler", Icons.AutoMirrored.Rounded.MenuBook),
          TopNavTab(AppRoutes.REWARDS, "Başarılar", Icons.Rounded.EmojiEvents),
          TopNavTab(AppRoutes.PARENT_PANEL, "Ebeveyn", Icons.Rounded.AdminPanelSettings),
        )

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME
        val showTopLevelBar = topTabs.any { it.route == currentRoute }

        fun navigateTopTab(route: String) {
          navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
              saveState = true
            }
            launchSingleTop = true
            restoreState = true
          }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useNavigationRail = maxWidth >= 600.dp

          Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
              if (showTopLevelBar && !useNavigationRail) {
                NavigationBar {
                  topTabs.forEach { tab ->
                    NavigationBarItem(
                      selected = currentRoute == tab.route,
                      onClick = { navigateTopTab(tab.route) },
                      icon = { Icon(tab.icon, contentDescription = tab.labelTr) },
                      label = {
                        Text(
                          text = tab.labelTr,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      modifier = Modifier.testTag("nav_tab_${tab.route}"),
                    )
                  }
                }
              }
            },
          ) { innerPadding ->
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            ) {
              if (showTopLevelBar && useNavigationRail) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                  Spacer(modifier = Modifier.weight(1f))
                  topTabs.forEach { tab ->
                    NavigationRailItem(
                      selected = currentRoute == tab.route,
                      onClick = { navigateTopTab(tab.route) },
                      icon = { Icon(tab.icon, contentDescription = tab.labelTr) },
                      label = { Text(tab.labelTr, maxLines = 1) },
                      modifier = Modifier.testTag("rail_tab_${tab.route}"),
                    )
                  }
                  Spacer(modifier = Modifier.weight(1f))
                }
              }

              NavHost(
                navController = navController,
                startDestination = AppRoutes.HOME,
                modifier = Modifier.weight(1f).fillMaxHeight(),
              ) {
                composable(AppRoutes.HOME) {
                  HomeScreen(
                    viewModel = mainViewModel,
                    onNavigate = { route ->
                      if (topTabs.any { it.route == route }) navigateTopTab(route)
                      else navController.navigate(route)
                    },
                  )
                }
                composable(AppRoutes.ACTIVITIES) {
                  ActivitiesHubScreen(
                    viewModel = mainViewModel,
                    onNavigate = { route -> navController.navigate(route) },
                  )
                }
                composable(AppRoutes.STORIES) {
                  StoriesLibraryScreen(
                    viewModel = mainViewModel,
                    onBack = null,
                  )
                }
                composable(AppRoutes.REWARDS) {
                  RewardsDashboardScreen(viewModel = mainViewModel)
                }
                composable(AppRoutes.PARENT_PANEL) {
                  ParentalControlScreen(
                    viewModel = mainViewModel,
                    onBack = null,
                  )
                }

                // Educational Sub-Routes
                composable(AppRoutes.TURKISH) {
                  TurkishLearningScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.MATH) {
                  MathWorldScreen(
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenCountingAdventure = { navController.navigate(AppRoutes.NUMBERS) },
                  )
                }
                composable(AppRoutes.NUMBERS) {
                  NumberLearningScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.LOGIC_HUB) {
                  LogicHubScreen(
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenFlashcards = { navController.navigate(AppRoutes.FLASHCARDS) },
                    onOpenSpotDiff = { navController.navigate(AppRoutes.SPOT_DIFF) },
                    onOpenPatternLogic = { navController.navigate(AppRoutes.PATTERN_LOGIC) },
                  )
                }
                composable(AppRoutes.FLASHCARDS) {
                  FlashcardsScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.SPOT_DIFF) {
                  SpotDifferenceScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.PATTERN_LOGIC) {
                  LogicPuzzleScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.SCIENCE) {
                  ScienceSocialEnglishScreen(
                    viewModel = mainViewModel,
                    initialSection = ExploreSection.SCIENCE,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.SOCIAL) {
                  ScienceSocialEnglishScreen(
                    viewModel = mainViewModel,
                    initialSection = ExploreSection.SOCIAL,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.ENGLISH) {
                  ScienceSocialEnglishScreen(
                    viewModel = mainViewModel,
                    initialSection = ExploreSection.ENGLISH,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.CULTURE) {
                  CultureAdiyamanScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.ISLAMIC_ELIFBA) {
                  IslamicHubScreen(
                    viewModel = mainViewModel,
                    initialTab = IslamicTab.ELIFBA,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.ISLAMIC_SURAH_DUA) {
                  IslamicHubScreen(
                    viewModel = mainViewModel,
                    initialTab = IslamicTab.SURAHS,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.ISLAMIC_PROPHETS) {
                  IslamicHubScreen(
                    viewModel = mainViewModel,
                    initialTab = IslamicTab.PROPHETS_PILLARS,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.ISLAMIC_MORALS) {
                  IslamicHubScreen(
                    viewModel = mainViewModel,
                    initialTab = IslamicTab.WUDU_NAMAZ_MORALS,
                    onBack = { navController.popBackStack() },
                  )
                }
                composable(AppRoutes.ART) {
                  ArtStudioScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
                composable(AppRoutes.MUSIC) {
                  MusicScreen(viewModel = mainViewModel, onBack = { navController.popBackStack() })
                }
              }
            }
          }
        }
      }
    }
  }
}
