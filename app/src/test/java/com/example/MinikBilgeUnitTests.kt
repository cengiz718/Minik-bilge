package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.MinikBilgeRepository
import com.example.data.content.CultureAndStoriesContent
import com.example.data.content.IslamicEducationContent
import com.example.data.content.IslamicStoriesAndMoralsContent
import com.example.data.content.TurkishAndMathContent
import com.example.data.local.ChildProfileEntity
import com.example.data.local.MinikBilgeDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MinikBilgeUnitTests {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  private lateinit var db: MinikBilgeDatabase
  private lateinit var repo: MinikBilgeRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, MinikBilgeDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repo = MinikBilgeRepository(db.dao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun educationalDatasets_haveExpectedVerifiedCounts() {
    assertEquals(29, TurkishAndMathContent.turkishAlphabet.size)
    assertEquals(28, IslamicEducationContent.elifbaLetters.size)
    assertEquals(12, IslamicEducationContent.shortSurahs.size)
    assertEquals(16, IslamicEducationContent.dailyDuas.size)
    assertEquals(5, IslamicStoriesAndMoralsContent.pillarsOfIslam.size)
    assertEquals(6, IslamicStoriesAndMoralsContent.pillarsOfIman.size)
    assertEquals(2, IslamicStoriesAndMoralsContent.siyerStories.size)
    assertEquals(5, IslamicStoriesAndMoralsContent.otherProphetsStories.size)
    assertEquals(9, IslamicStoriesAndMoralsContent.sahabeStories.size)
    assertTrue(CultureAndStoriesContent.cultureItems.any { it.region == "Adıyaman" })
  }

  @Test
  fun roomRepository_recordsProgressBadgesArtworksAndExportsJson() = runTest {
    val defaultProfile = repo.ensureDefaultProfile()
    assertEquals("Minik Bilge", defaultProfile.name)

    val customId = repo.createOrUpdateProfile(
      ChildProfileEntity(name = "Yusuf", ageYears = 5, avatarEmoji = "🦉"),
    )
    assertTrue(customId > 0)

    repo.recordActivityProgress(customId, "sure_fatiha", "ISLAMIC", "Fâtiha Suresi", 3, parentVerified = true)
    repo.recordActivityProgress(customId, "turkish_A", "TURKISH", "A Harfi", 2)
    repo.recordActivityProgress(customId, "math_1", "MATH", "Sayı 1", 2)
    repo.saveArtwork("Nemrut Yıldızı", "STAR", "[]")

    assertEquals(7, repo.totalStars.first())
    val badges = repo.allBadges.first()
    assertTrue(badges.any { it.id == "badge_first_star" })
    assertTrue(badges.any { it.id == "badge_islamic" })
    assertTrue(badges.any { it.id == "badge_scholar" })
    assertTrue(badges.any { it.id == "badge_artist" })

    val json = repo.exportSummaryJson()
    assertTrue(json.contains("Minik Bilge"))
    assertTrue(json.contains("sure_fatiha"))

    repo.clearAllUserData()
    assertEquals(0, repo.totalStars.first())
    assertTrue(repo.allArtworks.first().isEmpty())
  }

  @Test
  fun mainActivity_launchesHomeAndNavigatesToParentGateWithoutCrash() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("daily_plan_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("parent_panel_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("parent_gate_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("parent_gate_submit_button").assertIsDisplayed()
  }
}
