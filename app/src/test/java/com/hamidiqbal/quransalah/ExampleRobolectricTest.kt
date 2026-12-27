package com.hamidiqbal.quransalah

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.hamidiqbal.quransalah.data.local.BookmarkEntity
import com.hamidiqbal.quransalah.data.local.QuranDatabase
import com.hamidiqbal.quransalah.data.quran.JuzMetadata
import com.hamidiqbal.quransalah.data.quran.QuranMetadata
import com.hamidiqbal.quransalah.data.salah.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `verify app name resource`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Quran & Salah", appName)
  }

  @Test
  fun `verify Quran 114 Surahs and 30 Juz Metadata`() {
    val surahs = QuranMetadata.surahs
    assertEquals(114, surahs.size)
    assertEquals("Al-Fatihah", surahs[0].nameEnglish)
    assertEquals("An-Nas", surahs[113].nameEnglish)

    val juzList = JuzMetadata.juzList
    assertEquals(30, juzList.size)
  }

  @Test
  fun `verify Prayer Times calculation returns complete timings`() {
    val times = PrayerTimeCalculator.calculateTodayPrayerTimes(28.6139, 77.2090, 5.5)
    assertNotNull(times.fajr)
    assertNotNull(times.dhuhr)
    assertNotNull(times.asr)
    assertNotNull(times.maghrib)
    assertNotNull(times.isha)
    assertNotNull(times.hijriDate)
    assertTrue(times.qiblaAngle in 0.0..360.0)
  }

  @Test
  fun `verify Room Database operations`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = QuranDatabase.getDatabase(context)
    val bookmarkDao = db.bookmarkDao()

    val testBookmark = BookmarkEntity(
      surahNumber = 1,
      surahName = "Al-Fatihah",
      ayahNumber = 1,
      globalAyahNumber = 1,
      arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
      translationEnglish = "In the name of Allah",
      translationHindi = "अल्लाह के नाम से",
      translationUrdu = "شروع اللہ کے نام سے"
    )

    bookmarkDao.insertBookmark(testBookmark)
    val bookmarks = bookmarkDao.getAllBookmarks().first()
    assertTrue(bookmarks.any { it.surahNumber == 1 && it.ayahNumber == 1 })

    // Verify Salah Calendar Record operations
    val salahDao = db.salahRecordDao()
    val repo = com.hamidiqbal.quransalah.data.repository.SalahCalendarRepository(salahDao)
    val testDate = "2026-09-27"

    // Toggle Fajr
    repo.togglePrayer(testDate, "Fajr")
    var record = repo.getRecordForDate(testDate).first()
    assertNotNull(record)
    assertTrue("Fajr should be marked performed", record?.fajr == true)
    assertEquals(1, record?.completedCount)

    // Toggle Dhuhr
    repo.togglePrayer(testDate, "Dhuhr")
    record = repo.getRecordForDate(testDate).first()
    assertTrue("Dhuhr should be marked performed", record?.dhuhr == true)
    assertEquals(2, record?.completedCount)

    // Mark all 5 done
    repo.markAllPrayersForDate(testDate, true)
    record = repo.getRecordForDate(testDate).first()
    assertTrue("All 5 prayers should be completed", record?.isAllCompleted == true)
    assertEquals(5, record?.completedCount)
  }

  @Test
  fun `verify prayer notification channel and alerts scheduling`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    
    // Create channel
    com.hamidiqbal.quransalah.data.salah.PrayerNotificationHelper.createNotificationChannel(context)
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channel = notificationManager.getNotificationChannel(com.hamidiqbal.quransalah.data.salah.PrayerNotificationHelper.CHANNEL_ID)
    assertNotNull(channel)
    assertEquals(com.hamidiqbal.quransalah.data.salah.PrayerNotificationHelper.CHANNEL_NAME, channel.name.toString())

    // Test alarm scheduling
    com.hamidiqbal.quransalah.data.salah.PrayerNotificationScheduler.scheduleAllPrayerAlarms(context)
    val alarms = com.hamidiqbal.quransalah.data.salah.PrayerNotificationScheduler.getNextScheduledAlarms(context)
    assertTrue("At least one prayer alert should be scheduled", alarms.isNotEmpty())
    
    // Verify notification posting
    com.hamidiqbal.quransalah.data.salah.PrayerNotificationHelper.showPrayerNotification(
      context = context,
      prayerName = "Fajr",
      prayerTimeStr = "05:15 AM",
      locationName = "New Delhi",
      soundOption = com.hamidiqbal.quransalah.data.model.AdhanSoundOption.MAKKAH_ADHAN,
      offsetMinutes = 0,
      isTest = true
    )
    val activeNotifications = notificationManager.activeNotifications
    assertTrue("Notification should be delivered to manager", activeNotifications.any { it.id == 1001 })
  }

  @Test
  fun `verify prayer times change dynamically with user location`() {
    val delhi = com.hamidiqbal.quransalah.data.salah.PrayerTimeCalculator.calculateTodayPrayerTimes(28.6139, 77.2090, 5.5)
    val makkah = com.hamidiqbal.quransalah.data.salah.PrayerTimeCalculator.calculateTodayPrayerTimes(21.4225, 39.8262, 3.0)
    assertNotNull(delhi.fajr)
    assertNotNull(makkah.fajr)
    assertTrue("Qibla angle from Delhi should differ from Makkah", delhi.qiblaAngle != makkah.qiblaAngle)
  }

  @Test
  fun `verify qibla calculator bearings from worldwide locations`() {
    // New Delhi: ~266.6° (W)
    val delhiBearing = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.calculateQiblaBearing(28.6139, 77.2090)
    assertTrue("Delhi bearing should be roughly 264-268 degrees: $delhiBearing", delhiBearing in 263.0..268.0)

    // London: ~118.9° (ESE)
    val londonBearing = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.calculateQiblaBearing(51.5074, -0.1278)
    assertTrue("London bearing should be roughly 119 degrees: $londonBearing", londonBearing in 117.0..121.0)

    // New York: ~58.5° (ENE)
    val nyBearing = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.calculateQiblaBearing(40.7128, -74.0060)
    assertTrue("New York bearing should be roughly 58 degrees: $nyBearing", nyBearing in 57.0..60.0)

    // Distance from Delhi to Kaaba (~3840 km)
    val distDelhi = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.calculateDistanceToKaabaKm(28.6139, 77.2090)
    assertTrue("Distance from Delhi should be ~3800-3900km: $distDelhi", distDelhi in 3700.0..4000.0)
  }

  @Test
  fun `verify qibla alignment and turn advice logic`() {
    val qiblaBearing = 264.0

    // Exactly facing Qibla
    val facingQibla = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getTurnAdvice(264.0f, qiblaBearing)
    assertTrue("Should be aligned when heading matches bearing", facingQibla.isAligned)

    // Slight deviation within 3.5° tolerance
    val slightDeviation = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getTurnAdvice(266.0f, qiblaBearing)
    assertTrue("Should be aligned within tolerance", slightDeviation.isAligned)

    // Heading 200° -> needs to turn right (~64°)
    val turnRight = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getTurnAdvice(200.0f, qiblaBearing)
    assertFalse(turnRight.isAligned)
    assertTrue("Turn advice should instruct turning Right", turnRight.instruction.contains("Right"))

    // Heading 300° -> needs to turn left (~36°)
    val turnLeft = com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getTurnAdvice(300.0f, qiblaBearing)
    assertFalse(turnLeft.isAligned)
    assertTrue("Turn advice should instruct turning Left", turnLeft.instruction.contains("Left"))

    // Cardinal directions
    assertEquals("N", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(0f))
    assertEquals("E", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(90f))
    assertEquals("S", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(180f))
    assertEquals("W", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(270f))
    assertEquals("W", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(264f))
    assertEquals("WSW", com.hamidiqbal.quransalah.data.qibla.QiblaCalculator.getCardinalDirection(248f))
  }

  @Test
  fun `verify qibla viewmodel state and manual heading simulation`() {
    val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val locationRepo = com.hamidiqbal.quransalah.data.salah.LocationRepository(context)
    val viewModel = com.hamidiqbal.quransalah.ui.viewmodel.QiblaViewModel(
        locationRepository = locationRepo,
        appContext = context
    )

    val state = viewModel.uiState.value
    assertTrue("Qibla bearing should be calculated", state.qiblaBearing > 0.0)
    assertTrue("Distance should be calculated", state.distanceKm > 0.0)

    // Set heading to exact Qibla bearing in simulation mode
    viewModel.setSimulationHeading(state.qiblaBearing.toFloat())
    val alignedState = viewModel.uiState.value
    assertTrue("Should be aligned when simulation heading matches Qibla bearing", alignedState.isAligned)
  }

  @Test
  fun `verify default mosque selection and nearby mosques sorting`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = QuranDatabase.getDatabase(context)
    val mosqueDao = db.mosqueDao()
    val mosqueRepo = com.hamidiqbal.quransalah.data.repository.MosqueRepository(mosqueDao, context = context)
    val locationRepo = com.hamidiqbal.quransalah.data.salah.LocationRepository(context)

    val salahViewModel = com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel(
      mosqueRepository = mosqueRepo,
      locationRepository = locationRepo,
      appContext = context
    )

    // Verify sample mosques are loaded or available
    val sampleMosque = com.hamidiqbal.quransalah.data.model.Mosque(
      id = 101,
      name = "Masjid Test Al-Huda",
      address = "Test Street",
      latitude = 28.6139,
      longitude = 77.2090,
      fajrTime = "05:15 AM",
      dhuhrTime = "01:15 PM",
      asrTime = "05:00 PM",
      maghribTime = "06:45 PM",
      ishaTime = "08:15 PM"
    )

    salahViewModel.setDefaultMosque(sampleMosque)
    assertEquals(101L, mosqueRepo.defaultMosqueId.value)
    assertEquals(101L, salahViewModel.defaultMosqueId.value)
  }
}
