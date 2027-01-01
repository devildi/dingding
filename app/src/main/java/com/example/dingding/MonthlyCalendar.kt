package com.example.dingding

import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.RemoteViews
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.draw.clip
import com.example.dingding.sync.LanSyncScreen
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.graphics.nativeCanvas

private enum class SecondCardPage {
    PUNCH_RECORDS,
    FEATURE_TWO,
    FEATURE_THREE
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
fun MonthlyCalendar(modifier: Modifier = Modifier) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    var yearMonth by remember { mutableStateOf(YearMonth.from(today)) }
    val configuration = LocalConfiguration.current
    val isSquareishScreen = remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        val height = configuration.screenHeightDp.takeIf { it > 0 } ?: 1
        val ratio = configuration.screenWidthDp.toFloat() / height.toFloat()
        ratio in 0.85f..1.15f
    }
    val isLandscape = remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        configuration.screenWidthDp > configuration.screenHeightDp
    }
    val useWeekView = isSquareishScreen || isLandscape
    val isPastMonth = yearMonth.isBefore(YearMonth.from(today))
    val isFutureMonth = yearMonth.isAfter(YearMonth.from(today))
    val weeks = remember(yearMonth, useWeekView, today, isLandscape) {
        val monthGrid = buildMonthGrid(yearMonth)
        when {
            isLandscape -> buildWeekWindow(monthGrid, today, 4)
            useWeekView -> monthGrid.firstOrNull { week -> week.contains(today) }?.let { listOf(it) } ?: listOf(monthGrid.first())
            else -> monthGrid
        }
    }
    val context = LocalContext.current
    val overrides = remember(context) {
        mutableStateMapOf<LocalDate, Boolean>().apply {
            putAll(loadOverrides(context))
        }
    }
    val punches: SnapshotStateList<Long> = remember(context) {
        mutableStateListOf<Long>().apply {
            addAll(loadPunches(context))
        }
    }
    var dailyHours by remember(context) { mutableStateOf(loadDailyHours(context)) }
    remember(context) {
        val currentMonth = YearMonth.from(LocalDate.now())
        clearExpiredMonthlyPlanIfNeeded(
            context = context,
            currentRealMonth = currentMonth,
            currentDailyHours = loadDailyHours(context)
        )
        clearExpiredRecipesIfNeeded(
            context = context,
            currentRealMonth = currentMonth
        )
    }
    var plannedDailyHours by remember(context) { mutableStateOf(loadPlannedDailyHours(context)) }
    var plannedSetDate by remember(context) { mutableStateOf(loadPlannedSetDate(context)) }
    var plannedBaselineHours by remember(context) { mutableStateOf(loadPlannedBaselineHours(context)) }
    val selectedCalendarDates = remember(context, yearMonth) {
        mutableStateListOf<LocalDate>().apply {
            val saved = loadSelectedCalendarDates(context).filter { YearMonth.from(it) == yearMonth }
            addAll(saved)
        }
    }
    val recipeMap = remember(context) {
        mutableStateMapOf<LocalDate, DailyRecipe>().apply {
            putAll(loadRecipes(context))
        }
    }
    val scope = rememberCoroutineScope()
    var dialogDate by remember { mutableStateOf<LocalDate?>(null) }
    var clearPunchDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var showFullDayMakeupDialog by remember { mutableStateOf(false) }
    var fullDayMakeupTargetDate by remember { mutableStateOf<LocalDate?>(null) }
    val fullDayMakeupTimes = remember { mutableStateListOf<LocalTime>() }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var showMonthPickerDialog by remember { mutableStateOf(false) }
    var adjustInfo by remember(context) { mutableStateOf(loadAdjustInfo(context)) }
    var adjustFormula by remember { mutableStateOf("") }
    var adjustDate by remember { mutableStateOf(LocalDate.now().minusDays(1)) }
    var adjustTime by remember { mutableStateOf(LocalTime.MAX) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val now = LocalDate.now()
                val nowMonth = YearMonth.from(now)
                val monthChanged = YearMonth.from(today) != nowMonth
                if (today != now) {
                    val oldToday = today
                    today = now
                    yearMonth = nowMonth
                    if (selectedDate == oldToday) {
                        selectedDate = now
                    }
                }
                val expiredCleared = clearExpiredMonthlyPlanIfNeeded(
                    context = context,
                    currentRealMonth = nowMonth,
                    currentDailyHours = dailyHours
                )
                if (monthChanged || expiredCleared) {
                    plannedDailyHours = dailyHours
                    savePlannedDailyHours(context, dailyHours)
                    plannedSetDate = null
                    clearPlannedSetDate(context)
                    plannedBaselineHours = null
                    savePlannedBaselineHours(context, null)
                    selectedCalendarDates.clear()
                    saveSelectedCalendarDates(context, emptyList())
                }
                val expiredRecipesCleared = clearExpiredRecipesIfNeeded(
                    context = context,
                    currentRealMonth = nowMonth
                )
                if (monthChanged || expiredRecipesCleared) {
                    recipeMap.clear()
                    recipeMap.putAll(loadRecipes(context))
                }
                punches.clear()
                punches.addAll(loadPunches(context))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == PunchWidgetProvider.ACTION_PUNCH) {
                    punches.clear()
                    punches.addAll(loadPunches(context))
                }
            }
        }
        val filter = IntentFilter(PunchWidgetProvider.ACTION_PUNCH)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    val workdayCount by remember {
        derivedStateOf { countWorkdays(yearMonth, overrides) }
    }
    val workdaysUpToToday by remember {
        derivedStateOf { countWorkdaysUpToDate(yearMonth, today, overrides) }
    }
    val totalWorkHours by remember {
        derivedStateOf { workdayCount * dailyHours }
    }
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val todayHours by remember {
        derivedStateOf { calculateHoursForDay(punches, today) }
    }
    val targetDateHours by remember {
        derivedStateOf {
            val date = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
            if (date != null) calculateHoursForDay(punches, date) else 0.0
        }
    }
    val targetDateLabel by remember {
        derivedStateOf {
            val date = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
            if (date == null) ""
            else if (date == today) "今日已打卡"
            else "${date.monthValue}月${date.dayOfMonth}日已打卡"
        }
    }
    val monthHours by remember {
        derivedStateOf { calculateMonthHoursWithAdjust(punches, yearMonth, adjustInfo) }
    }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("yyyy-MM-dd", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("HH:mm", locale) }
    var lastPunchMillis by remember { mutableStateOf(0L) }
    var cooldownSeconds by remember { mutableStateOf(0) }
    var showResetAdjust by remember { mutableStateOf(false) }
    var showSyncScreen by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showClearRecipeDialog by remember { mutableStateOf(false) }
    var showCountdownDialog by remember { mutableStateOf(false) }
    var countdownInfo by remember(context) { mutableStateOf(loadCountdownInfo(context)) }
    var countdownTitleInput by remember { mutableStateOf("") }
    var countdownDateInput by remember { mutableStateOf(LocalDate.now()) }
    var showStandardDailyHoursDialog by remember { mutableStateOf(false) }
    var standardDailyHoursInput by remember { mutableStateOf("") }
    var showDailyHoursDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var scheduleDialogMonth by remember { mutableStateOf(yearMonth) }
    var showClearScheduleDialog by remember { mutableStateOf(false) }
    var isNightShift by remember { mutableStateOf(false) }
    val scheduleShiftMap = remember(context) {
        mutableStateMapOf<LocalDate, String>().apply {
            putAll(loadScheduleShifts(context))
        }
    }
    var pendingScheduleData by remember { mutableStateOf<ParsedScheduleData?>(null) }
    var selectedPersonForImport by remember { mutableStateOf("") }
    var defaultScheduleUser by remember(context) { mutableStateOf(loadScheduleDefaultUser(context)) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val baseMonth = if (showScheduleDialog) scheduleDialogMonth else yearMonth
            scope.launch(Dispatchers.IO) {
                val parsed = ScheduleExcelParser.parse(context, uri, baseMonth)
                withContext(Dispatchers.Main) {
                    if (parsed == null || parsed.personSchedules.isEmpty()) {
                        Toast.makeText(context, "未能从表格中识别到排班数据", Toast.LENGTH_SHORT).show()
                    } else {
                        pendingScheduleData = parsed
                        val defaultUser = loadScheduleDefaultUser(context)
                        selectedPersonForImport = if (defaultUser in parsed.personSchedules.keys) {
                            defaultUser
                        } else if ("吴迪" in parsed.personSchedules.keys) {
                            "吴迪"
                        } else {
                            parsed.personSchedules.keys.first()
                        }
                    }
                }
            }
        }
    }
    var showResetPlannedDialog by remember { mutableStateOf(false) }
    var showTodayTimerDialog by remember { mutableStateOf(false) }
    var showDeletePunchDialog by remember { mutableStateOf(false) }
    var deleteTargetTimestamp by remember { mutableStateOf(0L) }
    var showCalendarSelectDialog by remember { mutableStateOf(false) }
    var showMonthlyStatsDialog by remember { mutableStateOf(false) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var punchMode by remember(context) { mutableStateOf(getPunchMode(context)) }
    var dailyHoursInput by remember { mutableStateOf("") }
    var plannedDailyHoursInput by remember { mutableStateOf("") }
    val draftCalendarDates = remember { mutableStateListOf<LocalDate>() }
    var isSortDescending by remember { mutableStateOf(true) }
    val hasTargetDatePunches by remember {
        derivedStateOf {
            val targetDate = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
            if (targetDate != null) {
                punches.any { timestampToLocalDate(it) == targetDate }
            } else {
                false
            }
        }
    }
    val hasTargetDateRecipe by remember {
        derivedStateOf {
            val targetDate = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
            if (targetDate != null) {
                recipeMap[targetDate]?.isEmpty() == false
            } else {
                false
            }
        }
    }
    val showMakeupFab by remember {
        derivedStateOf {
            val targetDate = selectedDate
            if (targetDate != null && targetDate.isBefore(today) && YearMonth.from(targetDate) == YearMonth.from(today)) {
                val count = punches.count { timestampToLocalDate(it) == targetDate }
                val isWorkday = overrides[targetDate] ?: isDefaultWorkday(targetDate)
                count % 2 == 1 || (count == 0 && isWorkday)
            } else {
                false
            }
        }
    }
    val density = LocalDensity.current
    var workSummaryHeightDp by remember { mutableStateOf(0.dp) }

    var preferredSecondCardPage by remember { mutableStateOf(SecondCardPage.PUNCH_RECORDS) }
    var verticalSlideDirection by remember { mutableStateOf(1) }
    var isVerticalSwipeTransition by remember { mutableStateOf(false) }
    val availableSecondCardPages by remember {
        derivedStateOf {
            buildList {
                if (hasTargetDatePunches) add(SecondCardPage.PUNCH_RECORDS)
                if (hasTargetDateRecipe) add(SecondCardPage.FEATURE_TWO)
                if (countdownInfo != null) add(SecondCardPage.FEATURE_THREE)
            }
        }
    }

    val recipeFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val parsed = RecipeExcelParser.parse(context, uri, yearMonth.year)
                withContext(Dispatchers.Main) {
                    if (parsed.isNullOrEmpty()) {
                        Toast.makeText(context, "未能从表格中识别到菜谱数据", Toast.LENGTH_SHORT).show()
                    } else {
                        recipeMap.putAll(parsed)
                        saveRecipes(context, recipeMap.toMap())
                        val minDate = parsed.keys.minOrNull()
                        val maxDate = parsed.keys.maxOrNull()
                        val rangeLabel = if (minDate != null && maxDate != null) {
                            "（${minDate.monthValue}月${minDate.dayOfMonth}日 - ${maxDate.monthValue}月${maxDate.dayOfMonth}日）"
                        } else ""
                        Toast.makeText(context, "已导入 ${parsed.size} 天菜谱$rangeLabel", Toast.LENGTH_SHORT).show()
                        val currentTarget = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
                        if (currentTarget != null && currentTarget in parsed.keys) {
                            isVerticalSwipeTransition = false
                            preferredSecondCardPage = SecondCardPage.FEATURE_TWO
                        }
                    }
                }
            }
        }
    }
    val effectiveSecondCardPage by remember {
        derivedStateOf {
            val pages = availableSecondCardPages
            when {
                pages.isEmpty() -> null
                preferredSecondCardPage in pages -> preferredSecondCardPage
                else -> pages.first()
            }
        }
    }
    val switchSecondCardPage: (Int) -> Unit = { step ->
        val pages = availableSecondCardPages
        if (pages.size > 1) {
            val current = effectiveSecondCardPage
            val currentIndex = pages.indexOf(current).coerceAtLeast(0)
            val nextIndex = ((currentIndex + step) % pages.size + pages.size) % pages.size
            verticalSlideDirection = if (step >= 0) 1 else -1
            isVerticalSwipeTransition = true
            preferredSecondCardPage = pages[nextIndex]
        }
    }

    val openPlanDialogWithAdjust: (AdjustInfo?) -> Unit = { targetAdjust ->
        draftCalendarDates.clear()
        draftCalendarDates.addAll(
            selectedCalendarDates.filter { !it.isBefore(today) && YearMonth.from(it) == yearMonth }
        )
        val isTodayOdd = punches.count { timestampToLocalDate(it) == today } % 2 != 0
        if (isTodayOdd && YearMonth.from(today) == yearMonth && draftCalendarDates.isNotEmpty() && today !in draftCalendarDates) {
            draftCalendarDates.add(today)
        }
        val currentMonthHours = calculateMonthHoursWithAdjust(punches, yearMonth, targetAdjust)
        val effectiveTodayH = calculateEffectiveTodayHours(punches, today, yearMonth, targetAdjust)
        val remainingHoursForPrefill = totalWorkHours - currentMonthHours
        val todayIsWorkday = YearMonth.from(today) == yearMonth && (overrides[today] ?: isDefaultWorkday(today))
        val includesToday = if (draftCalendarDates.isNotEmpty()) {
            today in draftCalendarDates
        } else {
            todayIsWorkday || isTodayOdd
        }
        val totalNeeded = if (includesToday) {
            effectiveTodayH + kotlin.math.max(0.0, remainingHoursForPrefill)
        } else {
            kotlin.math.max(0.0, remainingHoursForPrefill)
        }
        val daysFromPlan = if (draftCalendarDates.isNotEmpty()) {
            draftCalendarDates.size
        } else if (plannedDailyHours > 0) {
            kotlin.math.ceil(totalNeeded / plannedDailyHours).toInt()
        } else {
            0
        }
        dailyHoursInput = daysFromPlan.toString()
        if (draftCalendarDates.isNotEmpty() && daysFromPlan > 0) {
            val ceiled = kotlin.math.ceil((totalNeeded / daysFromPlan) * 10) / 10
            plannedDailyHoursInput = String.format(locale, "%.1f", if (ceiled > 0.0) ceiled else plannedDailyHours)
        } else {
            plannedDailyHoursInput = String.format(locale, "%.1f", plannedDailyHours)
        }
        showDailyHoursDialog = true
    }

    val openPlanDialog: () -> Unit = {
        openPlanDialogWithAdjust(adjustInfo)
    }

    val latestPunch = punches.firstOrNull() ?: 0L
    LaunchedEffect(latestPunch) {
        val nowSession = System.currentTimeMillis()
        val diff = nowSession - latestPunch
        if (latestPunch > 0 && diff < 10_000L) {
            lastPunchMillis = latestPunch
            var remain = 10 - (diff / 1000).toInt()
            while (remain > 0) {
                cooldownSeconds = remain
                delay(1000)
                remain -= 1
            }
            cooldownSeconds = 0
        } else {
            lastPunchMillis = latestPunch
            cooldownSeconds = 0
        }
    }
    val punchDisplay by remember {
        derivedStateOf {
            val currentPlannedDailyHours = plannedDailyHours
            val currentPlannedSetDate = plannedSetDate
            val currentPlannedBaselineHours = plannedBaselineHours
            val currentAdjustInfo = adjustInfo
            val currentPlannedDates = selectedCalendarDates.toList()
            val overridesMap = overrides.toMap()

            val targetDate = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
            if (targetDate == null) {
                null
            } else {
                val filtered = punches.filter { ts -> timestampToLocalDate(ts) == targetDate }
                val sorted = filtered.sorted()
                if (sorted.isEmpty()) {
                    "$targetDate 无打卡记录"
                } else {
                val ordered = if (isSortDescending) sorted.reversed() else sorted
                val displayLines = ordered.mapIndexed { index, ts ->
                    val lineNumber = if (isSortDescending) sorted.size - index else index + 1
                    val origIndex = if (isSortDescending) sorted.size - 1 - index else index
                    val label = if (origIndex % 2 == 0) "上班" else "下班"
                    "${lineNumber}. $label：${formatTimestamp(ts, locale)}"
                }.toMutableList()

                // 如果是今天且打卡记录是奇数条（有上班卡但没下班卡）
                if (targetDate == today && sorted.size % 2 == 1) {
                    val difference = if (currentPlannedSetDate != null) {
                        val effectiveSetDate = maxOf(currentPlannedSetDate, yearMonth.atDay(1))
                        if (today.isBefore(effectiveSetDate)) {
                            // 计划从未来日期（如明天）才开始，今天不纳入该计划
                            countWorkdaysUpToDate(yearMonth, today, overridesMap) * dailyHours - monthHours
                        } else {
                            val plannedDaysFromSet = countPlannedDaysInRange(
                                start = effectiveSetDate,
                                endInclusive = today,
                                plannedDates = currentPlannedDates,
                                overrides = overridesMap,
                                punches = punches
                            )
                            val theoreticalFromSet = plannedDaysFromSet * currentPlannedDailyHours
                            val baselineBeforeSet = calculatePlanBaselineHours(
                                punches = punches,
                                month = yearMonth,
                                effectiveSetDate = effectiveSetDate,
                                adjustInfo = currentAdjustInfo,
                                savedBaselineHours = currentPlannedBaselineHours
                            )
                            val actualFromSetIncludingToday = (monthHours - baselineBeforeSet).coerceAtLeast(0.0)
                            theoreticalFromSet - actualFromSetIncludingToday
                        }
                    } else {
                        // 默认按每日标准工时：全部工作日 × dailyHours − 本月已打卡
                        // monthHours 已融合 adjustInfo 与今日已完成成对打卡
                        countWorkdaysUpToDate(yearMonth, today, overridesMap) * dailyHours - monthHours
                    }

                    // 只有当差值 > 0（确实还欠缺工时）时才显示建议下班时间
                    val neededMillis = (difference * 3_600_000).toLong()
                    if (neededMillis > 0L) {
                        val lastClockInTimestamp = sorted.last()
                        val suggestedClockOutMillis = lastClockInTimestamp + neededMillis
                        val suggestedClockOutDate = Instant.ofEpochMilli(suggestedClockOutMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()

                        // 判断建议下班时间是否是今天
                        if (suggestedClockOutDate == today) {
                            // 建议下班时间是今天，显示具体时间
                            val suggestedTime = LocalDateTime.ofInstant(
                                Instant.ofEpochMilli(suggestedClockOutMillis),
                                ZoneId.systemDefault()
                            )
                            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", locale)
                            val plannedHours = if (currentPlannedSetDate != null) currentPlannedDailyHours else dailyHours
                            val plannedHoursLabel = String.format(locale, "%.1f", plannedHours)
                            displayLines.add(0, "建议下班：${suggestedTime.format(timeFormatter)}（${plannedHoursLabel}小时）")
                        } else {
                            // 建议下班时间不是今天，显示工时差提醒
                            val differenceLabel = String.format(locale, "%.1f", difference)
                            displayLines.add(0, "还差${differenceLabel}小时,请注意打卡时间")
                        }
                    }
                }
                
                displayLines.joinToString("\n")
            }
        }
    }
}
    val isClockInNext by remember {
        derivedStateOf { punches.count { timestampToLocalDate(it) == today } % 2 == 0 }
    }
    val fabLabel by remember {
        derivedStateOf { if (isClockInNext) "上班打卡" else "下班打卡" }
    }
    val baseFabVisible by remember {
        derivedStateOf {
            yearMonth == YearMonth.from(today) &&
                (selectedDate == null || selectedDate == today)
        }
    }
    val fabEnabled by remember { derivedStateOf { cooldownSeconds == 0 } }
    val dayHeaders = remember {
        listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY
        )
    }

    val gap = 12.dp
    val fabPadding = 16.dp
    val fabHeight = 56.dp

    Box(modifier = modifier.fillMaxSize()) {
        val contentModifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pointerId = down.id
                    var totalDx = 0f
                    var totalDy = 0f
                    // 0 = 未锁定, 1 = 水平滑动(仅切换日期), 2 = 垂直滑动(仅切换功能模块), -1 = 已被子组件消费
                    var lockedAxis = 0

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) break

                        if (change.isConsumed) {
                            lockedAxis = -1
                            break
                        }

                        val delta = change.position - change.previousPosition
                        totalDx += delta.x
                        totalDy += delta.y

                        if (lockedAxis == 0) {
                            val absDx = kotlin.math.abs(totalDx)
                            val absDy = kotlin.math.abs(totalDy)
                            if (absDx > touchSlop || absDy > touchSlop) {
                                lockedAxis = if (absDx >= absDy) 1 else 2
                                change.consume()
                            }
                        } else if (lockedAxis == 1 || lockedAxis == 2) {
                            change.consume()
                        }
                    }

                    if (lockedAxis == 1) {
                        val threshold = 100f
                        val currentSelected = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
                        if (currentSelected != null) {
                            if (totalDx < -threshold) {
                                // 左滑 -> 前一天
                                val targetDate = currentSelected.minusDays(1)
                                if (YearMonth.from(targetDate) == yearMonth) {
                                    isVerticalSwipeTransition = false
                                    selectedDate = targetDate
                                }
                            } else if (totalDx > threshold) {
                                // 右滑 -> 后一天
                                val targetDate = currentSelected.plusDays(1)
                                if (YearMonth.from(targetDate) == yearMonth) {
                                    isVerticalSwipeTransition = false
                                    selectedDate = targetDate
                                }
                            }
                        }
                    } else if (lockedAxis == 2) {
                        val threshold = 80f
                        if (totalDy < -threshold) {
                            // 上滑 -> 下一个功能模块（首尾循环）
                            switchSecondCardPage(1)
                        } else if (totalDy > threshold) {
                            // 下滑 -> 上一个功能模块（首尾循环）
                            switchSecondCardPage(-1)
                        }
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .padding(bottom = fabHeight + fabPadding + gap)

        val calendarContent: @Composable ColumnScope.() -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showMonthPickerDialog = true }
                ) {
                    Text(
                        text = "${yearMonth.month.getDisplayName(TextStyle.FULL, locale)} ${yearMonth.year}",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { showMonthPickerDialog = true },
                                onLongPress = { showConfigDialog = true }
                            )
                        }
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "选择月份",
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(24.dp)
                    )
                }
                IconButton(
                    onClick = { showSettingsScreen = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "配置",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(
                modifier = (if (isLandscape) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                } else {
                    Modifier.fillMaxWidth()
                }).pointerInput(Unit) {
                    // 日历区域吸收纵向拖拽，避免在日历上滑动时误触下方功能模块切换
                    detectVerticalDragGestures { change, _ -> change.consume() }
                },
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayHeaders.forEach { day ->
                        Text(
                            modifier = Modifier.weight(1f),
                            text = day.getDisplayName(TextStyle.SHORT, locale),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                weeks.forEach { week ->
                    Row(
                        modifier = if (isLandscape) {
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { date ->
                            val isCurrentMonth = date.month == yearMonth.month && date.year == yearMonth.year
                            val effectiveWorkday = if (isCurrentMonth) {
                                overrides[date] ?: isDefaultWorkday(date)
                            } else {
                                false
                            }
                            val isRestDay = !effectiveWorkday
                            val punchCount = punches.count { ts -> timestampToLocalDate(ts) == date }
                            val hasPunch = punchCount > 0
                            val isMissingPunch = isCurrentMonth && date.isBefore(today) && YearMonth.from(date) == YearMonth.from(today) && (
                                punchCount % 2 == 1 || (punchCount == 0 && effectiveWorkday)
                            )
                            val shiftType = if (isCurrentMonth) scheduleShiftMap[date] else null
                            DayCell(
                                date = date,
                                isCurrentMonth = isCurrentMonth,
                                isToday = date == today,
                                isWorkday = effectiveWorkday,
                                isRestDay = isRestDay,
                                hasPunchOnRestDay = isCurrentMonth && hasPunch && (isRestDay || isPastMonth),
                                shiftType = shiftType,
                                isMissingPunch = isMissingPunch,
                                onLongPress = {
                                    if (isCurrentMonth) {
                                        dialogDate = date
                                    }
                                },
                                onDoubleClick = {
                                    if (isCurrentMonth) {
                                        clearPunchDate = date
                                    }
                                },
                                onClick = {
                                    if (isCurrentMonth) {
                                        isVerticalSwipeTransition = false
                                        selectedDate = date
                                    }
                                },
                                modifier = if (isLandscape) {
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(2.dp)
                                } else {
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                },
                                isSelected = date == selectedDate
                            )
                        }
                    }
                }
            }
        }

        val summaryContent: @Composable ColumnScope.() -> Unit = {
            val todayPunches by remember { derivedStateOf { punches.filter { timestampToLocalDate(it) == today } } }
            val currentMonthLabel = if (yearMonth == YearMonth.from(today)) "本月" else "${yearMonth.monthValue}月"
            val hasMonthData by remember {
                derivedStateOf {
                    adjustInfo?.month == yearMonth ||
                    punches.any { timestampToLocalDate(it).let { d -> YearMonth.from(d) == yearMonth } }
                }
            }
            val futureMonthShifts = if (isFutureMonth) {
                scheduleShiftMap.filter { (d, _) -> d.year == yearMonth.year && d.month == yearMonth.month }
            } else {
                emptyMap()
            }
            val futureDayShiftCount = futureMonthShifts.values.count { it == "DAY" }
            val futureNightShiftCount = futureMonthShifts.values.count { it == "NIGHT" }
            val selectedFutureDateText = if (isFutureMonth && selectedDate != null && YearMonth.from(selectedDate) == yearMonth) {
                val target = selectedDate!!
                val dayKind = if (overrides[target] ?: isDefaultWorkday(target)) "工作日" else "休息日"
                val shiftLabel = when (scheduleShiftMap[target]) {
                    "DAY" -> " · 白班"
                    "NIGHT" -> " · 夜班"
                    else -> ""
                }
                "${target.monthValue}月${target.dayOfMonth}日：${dayKind}${shiftLabel}"
            } else {
                ""
            }
            WorkSummary(
                workdays = workdayCount,
                totalHours = totalWorkHours,
                monthlyHours = monthHours,
                targetDateLabel = targetDateLabel,
                targetDateHours = targetDateHours,
                hasPunches = hasTargetDatePunches,
                workdaysUpToToday = workdaysUpToToday,
                dailyHours = dailyHours,
                monthLabel = currentMonthLabel,
                hasMonthData = hasMonthData,
                modifier = Modifier
                    .then(if (isLandscape) Modifier.weight(1f) else Modifier)
                    .onGloballyPositioned { coordinates ->
                        workSummaryHeightDp = with(density) { coordinates.size.height.toDp() }
                    },
                isTimerClickable = ((if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate) == today) && todayPunches.size % 2 != 0,
                isPastMonth = isPastMonth,
                isFutureMonth = isFutureMonth,
                futureDayShiftCount = futureDayShiftCount,
                futureNightShiftCount = futureNightShiftCount,
                selectedFutureDateText = selectedFutureDateText,
                onClick = { showTodayTimerDialog = true },
                onMonthlyStatsClick = {
                    if (hasMonthData) {
                        showMonthlyStatsDialog = true
                    }
                },
                onPlanClick = openPlanDialog,
                onPlanLongClick = {
                    showResetPlannedDialog = true
                }
            )
            AnimatedVisibility(
                visible = effectiveSecondCardPage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isLandscape) Modifier.weight(1f) else Modifier)
                    .padding(bottom = gap)
            ) {
                Surface(
                    modifier = if (isLandscape) {
                        Modifier.fillMaxSize()
                    } else if (workSummaryHeightDp > 0.dp) {
                        Modifier.fillMaxWidth().height(workSummaryHeightDp)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp
                ) {
                    val displayedPage = effectiveSecondCardPage ?: SecondCardPage.FEATURE_TWO
                    AnimatedContent(
                        targetState = displayedPage,
                        transitionSpec = {
                            if (isVerticalSwipeTransition) {
                                if (verticalSlideDirection >= 0) {
                                    (slideInVertically { height -> height } + fadeIn()) togetherWith
                                        (slideOutVertically { height -> -height } + fadeOut())
                                } else {
                                    (slideInVertically { height -> -height } + fadeIn()) togetherWith
                                        (slideOutVertically { height -> height } + fadeOut())
                                }
                            } else {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "secondCardContent"
                    ) { page ->
                        when (page) {
                            SecondCardPage.PUNCH_RECORDS -> {
                                val targetDate = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
                                val punchListState = rememberLazyListState()
                                LaunchedEffect(targetDate) {
                                    punchListState.scrollToItem(0)
                                }
                                val isPunchListScrollable by remember {
                                    derivedStateOf {
                                        punchListState.canScrollForward || punchListState.canScrollBackward
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .scrollableCardBoundarySwitch(
                                            listState = punchListState,
                                            onSwitchPage = switchSecondCardPage
                                        )
                                ) {
                                    punchDisplay?.let { text ->
                                        val lines = text.split("\n")
                                        val filteredPunches = if (targetDate != null) {
                                            punches.filter { ts -> timestampToLocalDate(ts) == targetDate }.sorted()
                                        } else {
                                            emptyList()
                                        }

                                        LazyColumn(
                                            state = punchListState,
                                            userScrollEnabled = isPunchListScrollable,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(1.dp)
                                        ) {
                                            items(
                                                items = lines.mapIndexed { idx, line -> line to idx },
                                                key = { (line, _) ->
                                                    val isPunchLine = line.matches(Regex("^\\d+\\. (上班|下班)：.*"))
                                                    val punchIndex = if (isPunchLine) {
                                                        line.substringBefore(".").toIntOrNull()?.minus(1)
                                                    } else null
                                                    if (punchIndex != null && punchIndex in filteredPunches.indices) {
                                                        filteredPunches[punchIndex]
                                                    } else {
                                                        line
                                                    }
                                                }
                                            ) { (line, idx) ->
                                                var visibleState by remember(targetDate) { mutableStateOf(false) }
                                                LaunchedEffect(targetDate) {
                                                    delay(idx * 40L)
                                                    visibleState = true
                                                }

                                                val itemAlpha by animateFloatAsState(
                                                    targetValue = if (visibleState) 1f else 0f,
                                                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                                                )

                                                val itemOffsetY by animateDpAsState(
                                                    targetValue = if (visibleState) 0.dp else 10.dp,
                                                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                                                )

                                                // 判断是否是打卡记录行（格式：1. 上班：HH:mm:ss 或 2. 下班：HH:mm:ss）
                                                val isPunchLine = line.matches(Regex("^\\d+\\. (上班|下班)：.*"))
                                                val punchIndex = if (isPunchLine) {
                                                    line.substringBefore(".").toIntOrNull()?.minus(1)
                                                } else null

                                                val annotatedString = androidx.compose.ui.text.buildAnnotatedString {
                                                    // 红色显示：建议下班时间 或 工时差提醒
                                                    if (line.startsWith("建议下班：") || line.contains("小时,请注意打卡时间")) {
                                                        withStyle(style = androidx.compose.ui.text.SpanStyle(color = MaterialTheme.colorScheme.error)) {
                                                            append(line)
                                                        }
                                                    } else {
                                                        withStyle(style = androidx.compose.ui.text.SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                                            append(line)
                                                        }
                                                    }
                                                }

                                                val isClickable = isPunchLine && punchIndex != null && punchIndex in filteredPunches.indices && targetDate != null && !targetDate.isAfter(today)

                                                if (isClickable) {
                                                    Text(
                                                        text = annotatedString,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier
                                                            .animateItemPlacement()
                                                            .alpha(itemAlpha)
                                                            .offset(y = itemOffsetY)
                                                            .combinedClickable(
                                                                onClick = {
                                                                    val currentTimestamp = filteredPunches[punchIndex!!]
                                                                    val currentDateTime = LocalDateTime.ofInstant(
                                                                        Instant.ofEpochMilli(currentTimestamp),
                                                                        ZoneId.systemDefault()
                                                                    )
                                                                    val currentTime = currentDateTime.toLocalTime()

                                                                    fun showPicker(initialHour: Int, initialMinute: Int) {
                                                                        TimePickerDialog(
                                                                            context,
                                                                            { _, hour, minute ->
                                                                                val newTime = LocalTime.of(hour, minute)
                                                                                val newDateTime = LocalDateTime.of(targetDate!!, newTime)
                                                                                val newTimestamp = newDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                                                                                val validationError = validatePunchTime(
                                                                                    targetDate = targetDate!!,
                                                                                    editingIndex = punchIndex!!,
                                                                                    newTimestamp = newTimestamp,
                                                                                    allPunches = filteredPunches,
                                                                                    context = context
                                                                                )

                                                                                if (validationError != null) {
                                                                                    Toast.makeText(context, validationError, Toast.LENGTH_SHORT).show()
                                                                                    showPicker(hour, minute)
                                                                                } else {
                                                                                    val oldTimestamp = filteredPunches[punchIndex!!]
                                                                                    val indexInPunches = punches.indexOf(oldTimestamp)
                                                                                    if (indexInPunches != -1) {
                                                                                        punches[indexInPunches] = newTimestamp
                                                                                        punches.sortByDescending { it }
                                                                                        scope.launch { savePunches(context, punches) }
                                                                                    }
                                                                                }
                                                                            },
                                                                            initialHour,
                                                                            initialMinute,
                                                                            true
                                                                        ).show()
                                                                    }

                                                                    showPicker(currentTime.hour, currentTime.minute)
                                                                },
                                                                onLongClick = {
                                                                    deleteTargetTimestamp = filteredPunches[punchIndex!!]
                                                                    showDeletePunchDialog = true
                                                                }
                                                            )
                                                    )
                                                } else {
                                                    Text(
                                                        text = annotatedString,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier
                                                            .animateItemPlacement()
                                                            .alpha(itemAlpha)
                                                            .offset(y = itemOffsetY)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (targetDate != null && punches.count { timestampToLocalDate(it) == targetDate } > 1) {
                                        IconButton(
                                            onClick = { isSortDescending = !isSortDescending },
                                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                        ) {
                                            val rotation by animateFloatAsState(targetValue = if (isSortDescending) 0f else 180f)
                                            Icon(
                                                imageVector = Icons.Filled.KeyboardArrowDown,
                                                contentDescription = "Sort records",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.rotate(rotation)
                                            )
                                        }
                                    }
                                }
                            }

                            SecondCardPage.FEATURE_TWO -> {
                                val targetDate = if (yearMonth == YearMonth.from(today)) (selectedDate ?: today) else selectedDate
                                val dailyRecipe = if (targetDate != null) recipeMap[targetDate] else null
                                if (targetDate != null && dailyRecipe != null && !dailyRecipe.isEmpty()) {
                                    RecipeCardContent(
                                        date = targetDate,
                                        today = today,
                                        recipe = dailyRecipe,
                                        onSwitchPage = switchSecondCardPage
                                    )
                                }
                            }

                            SecondCardPage.FEATURE_THREE -> {
                                val currentCountdown = countdownInfo
                                if (currentCountdown != null) {
                                    CountdownCardContent(
                                        info = currentCountdown,
                                        today = today,
                                        locale = locale,
                                        dateFormatter = dateFormatter,
                                        isCompactHeight = !isLandscape && workSummaryHeightDp > 0.dp && workSummaryHeightDp < 90.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLandscape) {
            Row(
                modifier = contentModifier,
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    calendarContent()
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    summaryContent()
                }
            }
        } else {
            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                calendarContent()
                summaryContent()
            }
        }
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        AnimatedVisibility(
            visible = baseFabVisible,
            enter = scaleIn(initialScale = 0f),
            exit = scaleOut(targetScale = 0f)
        ) {
            ExtendedFloatingActionButton(
                modifier = Modifier,
                containerColor = if (fabEnabled) {
                    if (isClockInNext) MaterialTheme.colorScheme.primary else Color.Black
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                contentColor = if (fabEnabled) {
                    if (isClockInNext) MaterialTheme.colorScheme.onPrimary else Color.White
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                shape = RoundedCornerShape(20.dp),
                onClick = {
                    if (!fabEnabled) return@ExtendedFloatingActionButton
                    val nowTs = System.currentTimeMillis()
                    if (nowTs - lastPunchMillis < 10_000L) return@ExtendedFloatingActionButton
                    val now = System.currentTimeMillis()
                    punches.add(0, now)
                    lastPunchMillis = now
                    cooldownSeconds = 10
                    if (effectiveSecondCardPage != SecondCardPage.PUNCH_RECORDS) {
                        verticalSlideDirection = -1
                        isVerticalSwipeTransition = true
                    }
                    preferredSecondCardPage = SecondCardPage.PUNCH_RECORDS
                    scope.launch {
                        savePunches(context, punches)
                    }
                }
            ) {
                Text(
                    text = if (cooldownSeconds > 0) "${fabLabel}(${cooldownSeconds}s)" else fabLabel,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        AnimatedVisibility(
            visible = showMakeupFab,
            enter = scaleIn(initialScale = 0f),
            exit = scaleOut(targetScale = 0f)
        ) {
            ExtendedFloatingActionButton(
                modifier = Modifier,
                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                ),
                onClick = {
                    val targetDate = selectedDate ?: today
                    if (YearMonth.from(targetDate) != YearMonth.from(today)) {
                        Toast.makeText(context, "补打卡仅对本月有效", Toast.LENGTH_SHORT).show()
                        return@ExtendedFloatingActionButton
                    }
                    val targetPunches = punches.filter { timestampToLocalDate(it) == targetDate }
                    if (targetPunches.isEmpty()) {
                        fullDayMakeupTargetDate = targetDate
                        fullDayMakeupTimes.clear()
                        fullDayMakeupTimes.add(LocalTime.of(9, 0))
                        fullDayMakeupTimes.add(LocalTime.of(18, 0))
                        showFullDayMakeupDialog = true
                    } else {
                        val lastPunch = targetPunches.maxOrNull()
                        val defaultTime = lastPunch?.let {
                            val lastTime = Instant.ofEpochMilli(it)
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime()
                            val candidate = lastTime.plusMinutes(1)
                            if (candidate.isBefore(lastTime)) LocalTime.of(23, 59) else candidate
                        } ?: LocalTime.now()
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                if (YearMonth.from(targetDate) != YearMonth.from(today)) {
                                    Toast.makeText(context, "补打卡仅对本月有效", Toast.LENGTH_SHORT).show()
                                    return@TimePickerDialog
                                }
                                val time = LocalTime.of(hour, minute)
                                val timestamp = LocalDateTime.of(targetDate, time)
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli()
                                if (lastPunch != null && timestamp <= lastPunch) {
                                    Toast.makeText(context, "补打卡时间需晚于当天最后一次打卡", Toast.LENGTH_SHORT).show()
                                } else if (timestamp > System.currentTimeMillis()) {
                                    Toast.makeText(context, "不能选择未来时间", Toast.LENGTH_SHORT).show()
                                } else {
                                    punches.add(0, timestamp)
                                    punches.sortByDescending { it }
                                    if (effectiveSecondCardPage != SecondCardPage.PUNCH_RECORDS) {
                                        verticalSlideDirection = -1
                                        isVerticalSwipeTransition = true
                                    }
                                    preferredSecondCardPage = SecondCardPage.PUNCH_RECORDS
                                    scope.launch { savePunches(context, punches) }
                                }
                            },
                            defaultTime.hour,
                            defaultTime.minute,
                            true
                        ).show()
                    }
                }
            ) {
                Text(
                    text = "补打卡",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
    }

    if (showMonthPickerDialog) {
        val currentRealMonth = YearMonth.from(today)
        val futureMonthsWithData = buildSet {
            scheduleShiftMap.keys.forEach { d ->
                val ym = YearMonth.from(d)
                if (ym.isAfter(currentRealMonth)) add(ym)
            }
            recipeMap.keys.forEach { d ->
                val ym = YearMonth.from(d)
                if (ym.isAfter(currentRealMonth)) add(ym)
            }
            overrides.keys.forEach { d ->
                val ym = YearMonth.from(d)
                if (ym.isAfter(currentRealMonth)) add(ym)
            }
        }
        MonthPickerDialog(
            initialYearMonth = yearMonth,
            currentYearMonth = currentRealMonth,
            futureMonthsWithData = futureMonthsWithData,
            onMonthSelected = { selected ->
                yearMonth = selected
                selectedDate = if (selected == currentRealMonth) today else null
            },
            onDismissRequest = { showMonthPickerDialog = false }
        )
    }

    if (showSettingsScreen) {
        val recipeSubtitle = if (recipeMap.isNotEmpty()) {
            val minD = recipeMap.keys.minOrNull()!!
            val maxD = recipeMap.keys.maxOrNull()!!
            "已导入 ${minD.monthValue}/${minD.dayOfMonth} - ${maxD.monthValue}/${maxD.dayOfMonth}（共${recipeMap.size}天 · 长按清空）"
        } else {
            "未导入"
        }

        val countdownSubtitle = countdownInfo?.let { info ->
            val diff = ChronoUnit.DAYS.between(today, info.date)
            val dateShort = "${info.date.monthValue}/${info.date.dayOfMonth}"
            when {
                diff > 0L -> "${info.title} · 还有 ${diff} 天（$dateShort）"
                diff == 0L -> "${info.title} · 就是今天（$dateShort）"
                else -> "${info.title} · 已过 ${kotlin.math.abs(diff)} 天（$dateShort）"
            }
        } ?: "未设置"

        val hoursFormatted = formatHoursInput(dailyHours, locale)
        val dailyHoursSubtitle = if (kotlin.math.abs(dailyHours - DEFAULT_DAILY_HOURS) < 1e-4) {
            "当前 $hoursFormatted 小时（默认）"
        } else {
            "当前 $hoursFormatted 小时（自定义）"
        }

        val currentRealMonth = YearMonth.from(today)
        val currentMonthShifts = scheduleShiftMap.filter { (d, _) ->
            d.year == yearMonth.year && d.month == yearMonth.month
        }
        val futureScheduledMonths = if (yearMonth == currentRealMonth) {
            scheduleShiftMap.keys
                .map { YearMonth.from(it) }
                .filter { it.isAfter(currentRealMonth) }
                .distinct()
                .sorted()
        } else {
            emptyList()
        }
        val futureScheduleSuffix = if (futureScheduledMonths.isNotEmpty()) {
            val labels = futureScheduledMonths.joinToString("、") { ym ->
                if (ym.year == currentRealMonth.year) "${ym.monthValue}月" else "${ym.year}年${ym.monthValue}月"
            }
            " · 已预排$labels"
        } else {
            ""
        }
        val scheduleSubtitle = if (currentMonthShifts.isNotEmpty()) {
            val dayCount = currentMonthShifts.values.count { it == "DAY" }
            val nightCount = currentMonthShifts.values.count { it == "NIGHT" }
            val userPrefix = if (defaultScheduleUser.isNotBlank()) "${defaultScheduleUser} · " else ""
            "${userPrefix}${yearMonth.monthValue}月 白班${dayCount}天 / 夜班${nightCount}天${futureScheduleSuffix}（长按清空）"
        } else {
            "${yearMonth.monthValue}月未排班${futureScheduleSuffix}"
        }

        val currentAdjust = adjustInfo?.takeIf { it.month == yearMonth }
        val adjustSubtitle = if (currentAdjust != null) {
            val adjDt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(currentAdjust.endMillis),
                ZoneId.systemDefault()
            )
            val isEndDay = adjDt.hour == 23 && adjDt.minute == 59
            val timePart = if (isEndDay) {
                "${adjDt.monthValue}/${adjDt.dayOfMonth}"
            } else {
                "${adjDt.monthValue}/${adjDt.dayOfMonth} ${String.format(locale, "%02d:%02d", adjDt.hour, adjDt.minute)}"
            }
            "已修正：截止 $timePart 共 ${String.format(locale, "%.1f", currentAdjust.hours)}h（长按复位）"
        } else {
            "${yearMonth.monthValue}月未设置基准修正"
        }

        SettingsScreen(
            onDismissRequest = { showSettingsScreen = false },
            recipeSubtitle = recipeSubtitle,
            onImportRecipeClick = {
                try {
                    recipeFilePickerLauncher.launch(arrayOf("*/*"))
                } catch (e: Exception) {
                    Toast.makeText(context, "无法打开文件选择器: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            onImportRecipeLongClick = {
                if (recipeMap.isEmpty()) {
                    Toast.makeText(context, "暂无已导入的菜谱数据", Toast.LENGTH_SHORT).show()
                } else {
                    showClearRecipeDialog = true
                }
            },
            countdownSubtitle = countdownSubtitle,
            onSetCountdownClick = {
                countdownTitleInput = countdownInfo?.title ?: ""
                countdownDateInput = countdownInfo?.date ?: today
                showCountdownDialog = true
            },
            dailyHoursSubtitle = dailyHoursSubtitle,
            onSetDailyHoursClick = {
                standardDailyHoursInput = hoursFormatted
                showStandardDailyHoursDialog = true
            },
            scheduleSubtitle = scheduleSubtitle,
            onScheduleClick = {
                scheduleDialogMonth = yearMonth
                showScheduleDialog = true
            },
            onScheduleLongClick = {
                if (currentMonthShifts.isEmpty()) {
                    Toast.makeText(context, "${yearMonth.monthValue}月暂无排班数据", Toast.LENGTH_SHORT).show()
                } else {
                    showClearScheduleDialog = true
                }
            },
            syncSubtitle = "局域网设备间备份与恢复",
            onSyncClick = {
                showSyncScreen = true
            },
            adjustSubtitle = adjustSubtitle,
            hasActiveAdjust = currentAdjust != null,
            onAdjustClick = {
                adjustFormula = ""
                adjustDate = LocalDate.now().minusDays(1)
                adjustTime = LocalTime.MAX
                showAdjustDialog = true
            },
            onAdjustLongClick = {
                if (currentAdjust == null) {
                    Toast.makeText(context, "${yearMonth.monthValue}月暂未设置基准修正", Toast.LENGTH_SHORT).show()
                } else {
                    showResetAdjust = true
                }
            }
        )
    }

    if (showClearRecipeDialog) {
        AlertDialog(
            onDismissRequest = { showClearRecipeDialog = false },
            title = { Text("清空菜谱数据") },
            text = { Text("是否清空当前已导入的全部菜谱数据（共 ${recipeMap.size} 天）？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        recipeMap.clear()
                        saveRecipes(context, emptyMap())
                        showClearRecipeDialog = false
                        Toast.makeText(context, "已清空菜谱数据", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearRecipeDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showSyncScreen) {
        LanSyncScreen(
            onDismissRequest = { showSyncScreen = false },
            onSyncSuccess = {
                punches.clear()
                punches.addAll(loadPunches(context))
                overrides.clear()
                overrides.putAll(loadOverrides(context))
                dailyHours = loadDailyHours(context)
                clearExpiredMonthlyPlanIfNeeded(
                    context = context,
                    currentRealMonth = YearMonth.from(today),
                    currentDailyHours = dailyHours
                )
                plannedDailyHours = loadPlannedDailyHours(context)
                plannedSetDate = loadPlannedSetDate(context)
                plannedBaselineHours = loadPlannedBaselineHours(context)
                adjustInfo = loadAdjustInfo(context)
                punchMode = getPunchMode(context)
                selectedCalendarDates.clear()
                selectedCalendarDates.addAll(loadSelectedCalendarDates(context).filter { YearMonth.from(it) == yearMonth })
                scheduleShiftMap.clear()
                scheduleShiftMap.putAll(loadScheduleShifts(context))
                defaultScheduleUser = loadScheduleDefaultUser(context)
                countdownInfo = loadCountdownInfo(context)
                clearExpiredRecipesIfNeeded(
                    context = context,
                    currentRealMonth = YearMonth.from(today)
                )
                recipeMap.clear()
                recipeMap.putAll(loadRecipes(context))
            }
        )
    }

    if (showCountdownDialog) {
        AlertDialog(
            onDismissRequest = { showCountdownDialog = false },
            title = { Text("设置倒数日") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = countdownTitleInput,
                        onValueChange = { countdownTitleInput = it },
                        label = { Text("标题") },
                        placeholder = { Text("请输入倒数日标题") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val initial = countdownDateInput
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    countdownDateInput = LocalDate.of(y, m + 1, d)
                                },
                                initial.year,
                                initial.monthValue - 1,
                                initial.dayOfMonth
                            ).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("目标日期：${countdownDateInput.format(dateFormatter)}")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmedTitle = countdownTitleInput.trim()
                        if (trimmedTitle.isEmpty()) {
                            Toast.makeText(context, "请输入倒数日标题", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        val info = CountdownInfo(title = trimmedTitle, date = countdownDateInput)
                        countdownInfo = info
                        saveCountdownInfo(context, info)
                        isVerticalSwipeTransition = false
                        preferredSecondCardPage = SecondCardPage.FEATURE_THREE
                        showCountdownDialog = false
                        Toast.makeText(context, "倒数日已保存", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                Row {
                    if (countdownInfo != null) {
                        TextButton(
                            onClick = {
                                countdownInfo = null
                                saveCountdownInfo(context, null)
                                showCountdownDialog = false
                                Toast.makeText(context, "已清除倒数日", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("清除", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { showCountdownDialog = false }) {
                        Text("取消")
                    }
                }
            }
        )
    }

    if (showStandardDailyHoursDialog) {
        val parsedHours = standardDailyHoursInput.toDoubleOrNull()
        val isHoursError = parsedHours == null || parsedHours <= 0.0 || parsedHours > 24.0
        AlertDialog(
            onDismissRequest = { showStandardDailyHoursDialog = false },
            title = { Text("设置每日工时") },
            text = {
                OutlinedTextField(
                    value = standardDailyHoursInput,
                    onValueChange = { standardDailyHoursInput = it },
                    isError = isHoursError,
                    label = { Text("每日工时(小时)") },
                    placeholder = { Text("默认 7.5 小时") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val value = standardDailyHoursInput.toDoubleOrNull()
                        if (value == null || value <= 0.0 || value > 24.0) {
                            Toast.makeText(context, "请输入有效的工时（0~24小时）", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        dailyHours = value
                        saveDailyHours(context, value)
                        if (plannedSetDate == null) {
                            plannedDailyHours = value
                            savePlannedDailyHours(context, value)
                        }
                        showStandardDailyHoursDialog = false
                        Toast.makeText(context, "每日工时已设置为 ${formatHoursInput(value, locale)} 小时", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStandardDailyHoursDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    dialogDate?.let { target ->
        val currentIsWorkday = overrides[target] ?: isDefaultWorkday(target)
        val targetText = if (currentIsWorkday) "是否改为休息日" else "是否改为工作日"
        AlertDialog(
            onDismissRequest = { dialogDate = null },
            title = { Text(text = targetText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newValue = !currentIsWorkday
                        if (newValue == isDefaultWorkday(target)) {
                            overrides.remove(target)
                        } else {
                            overrides[target] = newValue
                        }
                        scope.launch {
                            saveOverrides(context, overrides)
                        }
                        dialogDate = null
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogDate = null }) {
                    Text("取消")
                }
            }
        )
    }

    clearPunchDate?.let { target ->
        val targetText = "是否清除${target}的打卡记录?"
        AlertDialog(
            onDismissRequest = { clearPunchDate = null },
            title = { Text(text = targetText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val removed = punches.removeAll { ts ->
                            timestampToLocalDate(ts) == target
                        }
                        if (removed) {
                            scope.launch {
                                savePunches(context, punches)
                            }
                        }
                        clearPunchDate = null
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { clearPunchDate = null }) {
                    Text("取消")
                }
            }
        )
    }

    if (showFullDayMakeupDialog && fullDayMakeupTargetDate != null) {
        val targetDate = fullDayMakeupTargetDate!!
        AlertDialog(
            onDismissRequest = { showFullDayMakeupDialog = false },
            title = {
                Text(
                    text = "工作日补打卡",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${targetDate.format(DateTimeFormatter.ofPattern("M月d日", locale))} 暂无打卡记录，需至少补录两次打卡时间戳（上班和下班）：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(fullDayMakeupTimes) { index, time ->
                            val isClockIn = index % 2 == 0
                            val label = if (isClockIn) "第${index + 1}次 (上班)" else "第${index + 1}次 (下班)"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                fullDayMakeupTimes[index] = LocalTime.of(hour, minute)
                                            },
                                            time.hour,
                                            time.minute,
                                            true
                                        ).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = time.format(DateTimeFormatter.ofPattern("HH:mm", locale)),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (fullDayMakeupTimes.size > 2) {
                                        TextButton(
                                            onClick = { fullDayMakeupTimes.removeAt(index) },
                                            modifier = Modifier.padding(0.dp)
                                        ) {
                                            Text(
                                                text = "删除",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            val lastTime = fullDayMakeupTimes.lastOrNull() ?: LocalTime.of(18, 0)
                            val nextTime = lastTime.plusHours(1)
                            fullDayMakeupTimes.add(if (nextTime.isAfter(lastTime)) nextTime else LocalTime.of(23, 59))
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("+ 添加打卡时间")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (YearMonth.from(targetDate) != YearMonth.from(today)) {
                            Toast.makeText(context, "补打卡仅对本月有效", Toast.LENGTH_SHORT).show()
                            showFullDayMakeupDialog = false
                            return@Button
                        }
                        if (fullDayMakeupTimes.size < 2) {
                            Toast.makeText(context, "至少需要输入两次时间戳", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        for (i in 0 until fullDayMakeupTimes.size - 1) {
                            if (!fullDayMakeupTimes[i].isBefore(fullDayMakeupTimes[i + 1])) {
                                Toast.makeText(context, "打卡时间必须依次递增", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                        }
                        val zone = ZoneId.systemDefault()
                        val nowMillis = System.currentTimeMillis()
                        val newTimestamps = fullDayMakeupTimes.map { time ->
                            LocalDateTime.of(targetDate, time).atZone(zone).toInstant().toEpochMilli()
                        }
                        if (newTimestamps.any { it > nowMillis }) {
                            Toast.makeText(context, "打卡时间不能晚于当前时间", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        punches.addAll(newTimestamps)
                        punches.sortByDescending { it }
                        if (effectiveSecondCardPage != SecondCardPage.PUNCH_RECORDS) {
                            verticalSlideDirection = -1
                            isVerticalSwipeTransition = true
                        }
                        preferredSecondCardPage = SecondCardPage.PUNCH_RECORDS
                        scope.launch { savePunches(context, punches) }
                        showFullDayMakeupDialog = false
                        Toast.makeText(context, "补打卡成功", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("确定补打卡")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFullDayMakeupDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showAdjustDialog) {
        val contextForPicker = LocalContext.current
        AlertDialog(
            onDismissRequest = { showAdjustDialog = false },
            title = { Text("修正工时") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = adjustFormula,
                        onValueChange = { adjustFormula = it },
                        placeholder = { Text("请输入精确工时") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    val showTimePicker = {
                        val initial = adjustTime
                        TimePickerDialog(
                            contextForPicker,
                            { _, hour, minute ->
                                val selectedTime = LocalTime.of(hour, minute, 59, 999_999_999)
                                val nowTime = LocalTime.now()
                                adjustTime = if (adjustDate == today && selectedTime.isAfter(nowTime)) {
                                    nowTime
                                } else {
                                    selectedTime
                                }
                            },
                            initial.hour,
                            initial.minute,
                            true
                        ).show()
                    }

                    Button(
                        onClick = {
                            val initial = adjustDate
                            DatePickerDialog(
                                contextForPicker,
                                { _, y, m, d ->
                                    val newDate = LocalDate.of(y, m + 1, d)
                                    adjustDate = newDate
                                    adjustTime = if (newDate == today) LocalTime.now() else LocalTime.MAX
                                    showTimePicker()
                                },
                                initial.year,
                                initial.monthValue - 1,
                                initial.dayOfMonth
                            ).apply {
                                datePicker.maxDate = System.currentTimeMillis()
                            }.show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("精确工时截止日：${adjustDate.format(dateFormatter)}")
                    }
                    Button(
                        onClick = {
                            showTimePicker()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("精确时间：${adjustTime.format(timeFormatter)}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val hours = adjustFormula.toDoubleOrNull()
                    if (hours == null) {
                        Toast.makeText(contextForPicker, "请输入精确工时", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    var finalDate = adjustDate
                    var finalTime = adjustTime
                    var endDateTime = LocalDateTime.of(finalDate, finalTime)
                    val nowDateTime = LocalDateTime.now()
                    if (endDateTime.isAfter(nowDateTime)) {
                        finalDate = LocalDate.now()
                        finalTime = LocalTime.now()
                        adjustDate = finalDate
                        adjustTime = finalTime
                        endDateTime = nowDateTime
                    }
                    if (YearMonth.from(finalDate) != yearMonth) {
                        Toast.makeText(contextForPicker, "请选择当前月份的日期", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    if (endDateTime.isAfter(LocalDateTime.now())) {
                        Toast.makeText(contextForPicker, "截止时间不能晚于当前时间", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    val info = AdjustInfo(
                        month = yearMonth,
                        hours = hours,
                        endMillis = endDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    )
                    adjustInfo = info
                    saveAdjustInfo(contextForPicker, info)
                    showAdjustDialog = false
                    // 如果修正工时的截止时间在设定日期之后，弹出设置每日打卡计划对话框
                    if (plannedSetDate != null) {
                        val setDateStartMillis = plannedSetDate!!.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        if (info.endMillis > setDateStartMillis) {
                            openPlanDialogWithAdjust(info)
                        }
                    }
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdjustDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showResetAdjust) {
        AlertDialog(
            onDismissRequest = { showResetAdjust = false },
            title = { Text("是否将精确工时复位?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        adjustInfo = null
                        saveAdjustInfo(context, null)
                        showResetAdjust = false
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAdjust = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showResetPlannedDialog) {
        val resetHoursLabel = formatHoursInput(dailyHours, locale)
        AlertDialog(
            onDismissRequest = { showResetPlannedDialog = false },
            title = { Text("重置计划每日工时") },
            text = { Text("是否将计划每日工时重置为${resetHoursLabel}小时？") },
            confirmButton = {
                TextButton(onClick = {
                    plannedDailyHours = dailyHours
                    plannedSetDate = null
                    plannedBaselineHours = null
                    selectedCalendarDates.clear()
                    savePlannedDailyHours(context, dailyHours)
                    clearPlannedSetDate(context)
                    savePlannedBaselineHours(context, null)
                    saveSelectedCalendarDates(context, emptyList())
                    showResetPlannedDialog = false
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPlannedDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showTodayTimerDialog) {
        var currentDurationMillis by remember { mutableStateOf(0L) }
        val targetPunches by remember { derivedStateOf { punches.filter { timestampToLocalDate(it) == today }.sorted() } }
        
        LaunchedEffect(targetPunches) {
            while (true) {
                var total = 0L
                for (i in 0 until targetPunches.size step 2) {
                    val start = targetPunches[i]
                    val end = targetPunches.getOrNull(i + 1) ?: System.currentTimeMillis()
                    total += (end - start)
                }
                currentDurationMillis = total
                delay(1000)
            }
        }
        
        val totalSeconds = currentDurationMillis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600

        val latestTodayPunch = targetPunches.lastOrNull() ?: 0L
        val realtimeRemainingMillis = maxOf(0L, ((totalWorkHours - monthHours) * 3_600_000).toLong() - (System.currentTimeMillis() - latestTodayPunch))
        val remainingSeconds = realtimeRemainingMillis / 1000
        val remainingSec = remainingSeconds % 60
        val remainingMin = (remainingSeconds / 60) % 60
        val remainingHr = remainingSeconds / 3600

        Dialog(
            onDismissRequest = { showTodayTimerDialog = false }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val errorColor = MaterialTheme.colorScheme.error

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClockDial(
                            label = "小时",
                            totalUnits = 12,
                            quarterLabels = listOf("12", "3", "6", "9"),
                            handAngleDegrees = ((hours % 12 + minutes / 60f + seconds / 3600f) * 30f - 90f),
                            handColor = primaryColor,
                            handStrokeWidth = 2.5.dp,
                            handLengthRatio = 0.62f,
                            isSecondHand = false,
                            modifier = Modifier.weight(1f)
                        )

                        ClockDial(
                            label = "分钟",
                            totalUnits = 60,
                            quarterLabels = listOf("60", "15", "30", "45"),
                            handAngleDegrees = ((minutes + seconds / 60f) * 6f - 90f),
                            handColor = primaryColor,
                            handStrokeWidth = 2.dp,
                            handLengthRatio = 0.76f,
                            isSecondHand = false,
                            modifier = Modifier.weight(1f)
                        )

                        ClockDial(
                            label = "秒",
                            totalUnits = 60,
                            quarterLabels = listOf("60", "15", "30", "45"),
                            handAngleDegrees = (seconds * 6f - 90f),
                            handColor = errorColor,
                            handStrokeWidth = 1.5.dp,
                            handLengthRatio = 0.82f,
                            isSecondHand = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "已打卡: " + String.format(locale, "%02d:%02d:%02d", hours, minutes, seconds),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (realtimeRemainingMillis > 0) {
                            Text(
                                text = "本月还需打卡: " + String.format(locale, "%02d:%02d:%02d", remainingHr, remainingMin, remainingSec),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMonthlyStatsDialog) {
        MonthlyStatsDialog(
            yearMonth = yearMonth,
            punches = punches,
            overrides = overrides,
            today = today,
            adjustInfo = adjustInfo,
            onDismissRequest = { showMonthlyStatsDialog = false }
        )
    }

    if (showConfigDialog) {
        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            title = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("配置", style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (punchMode == 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) 
                                else Color.Transparent, 
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("标准", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("当前模式为标准模式", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = punchMode == 0,
                            onCheckedChange = { checked ->
                                val next = if (checked) 0 else 1
                                punchMode = next
                                savePunchMode(context, next)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (punchMode == 1) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) 
                                else Color.Transparent, 
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("wifi模式", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("当前模式为wifi模式", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = punchMode == 1,
                            onCheckedChange = { checked ->
                                val next = if (checked) 1 else 0
                                punchMode = next
                                savePunchMode(context, next)
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showDeletePunchDialog) {
        val deleteTimeString = remember(deleteTargetTimestamp) {
            val dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(deleteTargetTimestamp),
                ZoneId.systemDefault()
            )
            val formatter = DateTimeFormatter.ofPattern("M月d日 HH:mm:ss", locale)
            dateTime.format(formatter)
        }
        AlertDialog(
            onDismissRequest = { showDeletePunchDialog = false },
            title = { Text("删除打卡记录") },
            text = { Text("是否删除这条打卡记录（$deleteTimeString）？") },
            confirmButton = {
                TextButton(onClick = {
                    punches.remove(deleteTargetTimestamp)
                    scope.launch { savePunches(context, punches) }
                    showDeletePunchDialog = false
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePunchDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showCalendarSelectDialog) {
        val todayPunches by remember { derivedStateOf { punches.filter { timestampToLocalDate(it) == today } } }
        val isTodayPunchesOdd by remember { derivedStateOf { todayPunches.size % 2 != 0 } }
        LaunchedEffect(isTodayPunchesOdd) {
            draftCalendarDates.removeAll { it.isBefore(today) || YearMonth.from(it) != yearMonth }
            if (isTodayPunchesOdd && YearMonth.from(today) == yearMonth && today !in draftCalendarDates) {
                draftCalendarDates.add(today)
            }
        }

        val calendarWeeks = buildMonthGrid(yearMonth)
        AlertDialog(
            onDismissRequest = { showCalendarSelectDialog = false },
            title = { Text("选择打卡日期") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY).forEach { day ->
                            Text(
                                modifier = Modifier.weight(1f),
                                text = day.getDisplayName(TextStyle.SHORT, locale),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    calendarWeeks.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            week.forEach { date ->
                                val isPast = date.isBefore(today)
                                val isSelected = !isPast && date.month == yearMonth.month && date in draftCalendarDates
                                val isWorkday = date.month == yearMonth.month && (overrides[date] ?: isDefaultWorkday(date))
                                val restricted = date.month != yearMonth.month || isPast
                                val bgColor = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    restricted -> MaterialTheme.colorScheme.surfaceVariant
                                    isWorkday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    restricted -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(1.dp)
                                        .background(bgColor, RoundedCornerShape(4.dp))
                                        .then(if (!restricted) {
                                            Modifier.clickable {
                                                if (date == today && isTodayPunchesOdd) {
                                                    return@clickable
                                                }
                                                if (isSelected) {
                                                    draftCalendarDates.remove(date)
                                                } else {
                                                    draftCalendarDates.add(date)
                                                }
                                            }
                                        } else Modifier),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else textColor,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val days = draftCalendarDates.size
                    dailyHoursInput = days.toString()
                    if (days > 0) {
                        val remainingH = totalWorkHours - monthHours
                        val effectiveTodayH = calculateEffectiveTodayHours(punches, today, yearMonth, adjustInfo)
                        val includesToday = today in draftCalendarDates
                        val raw = if (includesToday) {
                            (effectiveTodayH + kotlin.math.max(0.0, remainingH)) / days
                        } else {
                            kotlin.math.max(0.0, remainingH) / days
                        }
                        val ceiled = kotlin.math.ceil(raw * 10) / 10
                        if (ceiled > 0.0) {
                            plannedDailyHoursInput = String.format(locale, "%.1f", ceiled)
                        }
                    }
                    showCalendarSelectDialog = false
                }) {
                    Text("确定(${draftCalendarDates.size}天)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalendarSelectDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showDailyHoursDialog) {
        val remainingHours = totalWorkHours - monthHours
        val effectiveTodayH = calculateEffectiveTodayHours(punches, today, yearMonth, adjustInfo)
        val daysUntilEndOfMonth = yearMonth.atEndOfMonth().dayOfMonth - today.dayOfMonth + 1
        val todayIsWorkday = today.month == yearMonth.month && (overrides[today] ?: isDefaultWorkday(today))
        val isTodayOdd = punches.count { timestampToLocalDate(it) == today } % 2 != 0
        val remainingWorkdays = workdayCount - workdaysUpToToday + if (todayIsWorkday) 1 else 0
        val remainingHoursLabel = remember(locale, remainingHours) { String.format(locale, "%.1f", kotlin.math.max(0.0, remainingHours)) }

        val daysParsed = dailyHoursInput.toDoubleOrNull()
        val daysError = daysParsed == null || daysParsed <= 0 || daysParsed > maxOf(1, daysUntilEndOfMonth)
        val hoursParsed = plannedDailyHoursInput.toDoubleOrNull()
        val hoursError = hoursParsed == null || hoursParsed <= 0 || hoursParsed >= 24
        val isValid = !daysError && !hoursError

        AlertDialog(
            onDismissRequest = { showDailyHoursDialog = false },
            title = { Text("设置每日打卡计划") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "还需打卡${remainingHoursLabel}小时 | 还剩${maxOf(0, remainingWorkdays)}个工作日",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = dailyHoursInput,
                        onValueChange = { input ->
                            dailyHoursInput = input
                            val parsed = input.toDoubleOrNull()
                            if (parsed != null && parsed > 0) {
                                val parsedDaysInt = kotlin.math.ceil(parsed).toInt()
                                val includesToday = if (draftCalendarDates.isNotEmpty() && draftCalendarDates.size == parsedDaysInt) {
                                    today in draftCalendarDates
                                } else {
                                    todayIsWorkday || isTodayOdd
                                }
                                val raw = if (includesToday) {
                                    (effectiveTodayH + kotlin.math.max(0.0, remainingHours)) / parsed
                                } else {
                                    kotlin.math.max(0.0, remainingHours) / parsed
                                }
                                val ceiled = kotlin.math.ceil(raw * 10) / 10
                                plannedDailyHoursInput = String.format(locale, "%.1f", ceiled)
                            }
                        },
                        isError = daysError,
                        label = { Text("还需打卡(天)") },
                        placeholder = { Text("还需打卡的剩余天数") },
                        trailingIcon = {
                            IconButton(onClick = {
                                val wasEmpty = draftCalendarDates.isEmpty()
                                if (wasEmpty) {
                                    val targetDays = dailyHoursInput.toIntOrNull() ?: 0
                                    if (targetDays > 0) {
                                        var remaining = targetDays
                                        var cursor = today
                                        // 优先选工作日（限当月）
                                        while (remaining > 0 && cursor.month == yearMonth.month) {
                                            if (overrides[cursor] ?: isDefaultWorkday(cursor)) {
                                                draftCalendarDates.add(cursor)
                                                remaining--
                                            }
                                            cursor = cursor.plusDays(1)
                                        }
                                        // 如果不够，补休息日（限当月）
                                        cursor = today
                                        while (remaining > 0 && cursor.month == yearMonth.month) {
                                            if (cursor !in draftCalendarDates) {
                                                draftCalendarDates.add(cursor)
                                                remaining--
                                            }
                                            cursor = cursor.plusDays(1)
                                        }
                                    }
                                }
                                if (isTodayOdd && YearMonth.from(today) == yearMonth && today !in draftCalendarDates) {
                                    draftCalendarDates.add(today)
                                }
                                showCalendarSelectDialog = true
                            }) {
                                Icon(Icons.Filled.DateRange, contentDescription = "选择日期")
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = plannedDailyHoursInput,
                        onValueChange = { input ->
                            plannedDailyHoursInput = input
                            val parsed = input.toDoubleOrNull()
                            if (parsed != null && parsed > 0) {
                                val includesToday = if (draftCalendarDates.isNotEmpty()) {
                                    today in draftCalendarDates
                                } else {
                                    todayIsWorkday || isTodayOdd
                                }
                                val totalNeeded = if (includesToday) {
                                    effectiveTodayH + kotlin.math.max(0.0, remainingHours)
                                } else {
                                    kotlin.math.max(0.0, remainingHours)
                                }
                                val days = kotlin.math.ceil(totalNeeded / parsed).toInt()
                                dailyHoursInput = days.toString()
                            }
                        },
                        isError = hoursError,
                        label = { Text("计划每日工时(小时)") },
                        placeholder = { Text("用于计算建议下班时间") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val plannedValue = plannedDailyHoursInput.toDoubleOrNull()
                        if (plannedValue == null || plannedValue <= 0 || plannedValue >= 24) {
                            return@TextButton
                        }
                        val daysInt = dailyHoursInput.toDoubleOrNull()?.let { kotlin.math.ceil(it).toInt() } ?: 0
                        val useCustomDates = draftCalendarDates.isNotEmpty() && draftCalendarDates.size == daysInt
                        val includesToday = if (useCustomDates) {
                            today in draftCalendarDates
                        } else {
                            todayIsWorkday || isTodayOdd
                        }
                        val targetSetDate = when {
                            useCustomDates -> draftCalendarDates.minOrNull() ?: today
                            includesToday -> today
                            else -> today.plusDays(1)
                        }
                        val baseline = if (targetSetDate == today) {
                            (monthHours - effectiveTodayH).coerceAtLeast(0.0)
                        } else {
                            monthHours.coerceAtLeast(0.0)
                        }

                        plannedDailyHours = plannedValue
                        savePlannedDailyHours(context, plannedValue)
                        plannedSetDate = targetSetDate
                        savePlannedSetDate(context, targetSetDate)
                        plannedBaselineHours = baseline
                        savePlannedBaselineHours(context, baseline)

                        selectedCalendarDates.clear()
                        if (useCustomDates) {
                            selectedCalendarDates.addAll(draftCalendarDates.sorted())
                        }
                        saveSelectedCalendarDates(context, selectedCalendarDates.toList())

                        showDailyHoursDialog = false
                    },
                    enabled = isValid
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDailyHoursDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showScheduleDialog) {
        val calendarWeeks = remember(scheduleDialogMonth) { buildMonthGrid(scheduleDialogMonth) }
        val scheduleDialogTitle = when {
            scheduleDialogMonth == YearMonth.from(today) -> "本月排班"
            scheduleDialogMonth.year == today.year -> "${scheduleDialogMonth.monthValue}月排班"
            else -> "${scheduleDialogMonth.year}年${scheduleDialogMonth.monthValue}月排班"
        }

        AlertDialog(
            onDismissRequest = {
                scheduleShiftMap.clear()
                scheduleShiftMap.putAll(loadScheduleShifts(context))
                showScheduleDialog = false
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = scheduleDialogTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .combinedClickable(
                                onClick = {
                                    try {
                                        filePickerLauncher.launch(arrayOf("*/*"))
                                    } catch (e: Exception) {
                                        try {
                                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                                addCategory(Intent.CATEGORY_OPENABLE)
                                                type = "*/*"
                                            }
                                            context.startActivity(Intent.createChooser(intent, "选择文件"))
                                        } catch (e2: Exception) {
                                            Toast.makeText(context, "无法打开文件系统: ${e2.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onLongClick = {
                                    val toRemove = scheduleShiftMap.keys.filter {
                                        it.year == scheduleDialogMonth.year && it.month == scheduleDialogMonth.month
                                    }
                                    if (toRemove.isEmpty()) {
                                        Toast.makeText(context, "${scheduleDialogMonth.monthValue}月暂无排班数据", Toast.LENGTH_SHORT).show()
                                    } else {
                                        toRemove.forEach { scheduleShiftMap.remove(it) }
                                        saveScheduleShifts(context, scheduleShiftMap.toMap())
                                        Toast.makeText(context, "已清空${scheduleDialogMonth.year}年${scheduleDialogMonth.monthValue}月排班数据", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "白班",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (!isNightShift) FontWeight.Bold else FontWeight.Normal,
                            color = if (!isNightShift) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable { isNightShift = false }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                        Switch(
                            checked = isNightShift,
                            onCheckedChange = { isNightShift = it },
                            modifier = Modifier
                                .scale(0.8f)
                                .padding(horizontal = 2.dp)
                        )
                        Text(
                            text = "夜班",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isNightShift) FontWeight.Bold else FontWeight.Normal,
                            color = if (isNightShift) Color(0xFF4338CA) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable { isNightShift = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(
                            DayOfWeek.MONDAY,
                            DayOfWeek.TUESDAY,
                            DayOfWeek.WEDNESDAY,
                            DayOfWeek.THURSDAY,
                            DayOfWeek.FRIDAY,
                            DayOfWeek.SATURDAY,
                            DayOfWeek.SUNDAY
                        ).forEach { day ->
                            Text(
                                modifier = Modifier.weight(1f),
                                text = day.getDisplayName(TextStyle.SHORT, locale),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    calendarWeeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            week.forEach { date ->
                                val isCurrentMonth = date.month == scheduleDialogMonth.month && date.year == scheduleDialogMonth.year
                                val shiftType = scheduleShiftMap[date] // "DAY", "NIGHT" 或 null

                                val bgColor = when {
                                    shiftType == "DAY" -> Color(0xFFF59E0B) // 白班：阳光琥珀橙
                                    shiftType == "NIGHT" -> Color(0xFF3730A3) // 夜班：深邃星夜蓝
                                    isCurrentMonth -> MaterialTheme.colorScheme.surfaceVariant // 本月未选中：灰色
                                    else -> Color.Transparent // 非本月：透明
                                }
                                val textColor = when {
                                    shiftType != null -> Color.White
                                    isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(1.dp)
                                        .background(bgColor, RoundedCornerShape(4.dp))
                                        .then(
                                            if (isCurrentMonth) {
                                                Modifier.clickable {
                                                    val currentTargetShift = if (isNightShift) "NIGHT" else "DAY"
                                                    if (shiftType == currentTargetShift) {
                                                        scheduleShiftMap.remove(date)
                                                    } else {
                                                        scheduleShiftMap[date] = currentTargetShift
                                                    }
                                                }
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            color = textColor,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (shiftType != null) FontWeight.Bold else FontWeight.Normal,
                                            textAlign = TextAlign.Center
                                        )
                                        if (shiftType != null) {
                                            Text(
                                                text = if (shiftType == "DAY") "白" else "夜",
                                                color = Color.White.copy(alpha = 0.9f),
                                                fontSize = 9.sp,
                                                lineHeight = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                    if (date == today) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth(0.6f)
                                                .height(2.dp)
                                                .background(
                                                    if (shiftType != null) Color.White
                                                    else MaterialTheme.colorScheme.error
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        saveScheduleShifts(context, scheduleShiftMap.toMap())
                        showScheduleDialog = false
                    }
                ) {
                    val monthShifts = scheduleShiftMap.filter { (d, _) ->
                        d.year == scheduleDialogMonth.year && d.month == scheduleDialogMonth.month
                    }
                    val dayCount = monthShifts.values.count { it == "DAY" }
                    val nightCount = monthShifts.values.count { it == "NIGHT" }
                    val countText = if (monthShifts.isNotEmpty()) {
                        "确定(白:$dayCount 夜:$nightCount)"
                    } else {
                        "确定"
                    }
                    Text(countText)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        scheduleShiftMap.clear()
                        scheduleShiftMap.putAll(loadScheduleShifts(context))
                        showScheduleDialog = false
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }

    if (showClearScheduleDialog) {
        val monthTitle = "${yearMonth.year}年${yearMonth.monthValue}月"
        AlertDialog(
            onDismissRequest = { showClearScheduleDialog = false },
            title = { Text("清空排班数据") },
            text = { Text("是否清空${monthTitle}的所有排班数据？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toRemove = scheduleShiftMap.keys.filter {
                            it.year == yearMonth.year && it.month == yearMonth.month
                        }
                        toRemove.forEach { scheduleShiftMap.remove(it) }
                        saveScheduleShifts(context, scheduleShiftMap.toMap())
                        showClearScheduleDialog = false
                        Toast.makeText(context, "已清空${monthTitle}排班数据", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearScheduleDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    pendingScheduleData?.let { data ->
        AlertDialog(
            onDismissRequest = { pendingScheduleData = null },
            title = {
                Text(
                    text = "选择你的姓名",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "识别到以下排班人员，选择后将导入对应的白班/夜班排班：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val defaultUser = defaultScheduleUser
                    val sortedList = data.personSchedules.entries.sortedByDescending { it.value.size }

                    sortedList.forEach { (name, dates) ->
                        val isSelected = selectedPersonForImport == name
                        val isDefault = name == defaultUser
                        val dayCount = dates.count { data.shiftTypes[Pair(name, it)] != "NIGHT" }
                        val nightCount = dates.size - dayCount
                        val countText = when {
                            nightCount > 0 && dayCount > 0 -> "${dates.size} 天（白$dayCount/夜$nightCount）"
                            nightCount > 0 -> "${dates.size} 天（夜班）"
                            else -> "${dates.size} 天（白班）"
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPersonForImport = name }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPersonForImport = name }
                                    )
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isDefault) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "默认",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = selectedPersonForImport
                        if (name.isNotBlank()) {
                            saveScheduleDefaultUser(context, name)
                            defaultScheduleUser = name

                            if (data.allDates.isNotEmpty()) {
                                val targetMonth = data.allDates
                                    .groupingBy { YearMonth.from(it) }
                                    .eachCount()
                                    .maxByOrNull { it.value }
                                    ?.key ?: YearMonth.from(data.allDates.first())
                                scheduleDialogMonth = targetMonth
                                val currentRealMonth = YearMonth.from(today)
                                if (!targetMonth.isAfter(currentRealMonth) && targetMonth != yearMonth) {
                                    yearMonth = targetMonth
                                }
                            }

                            data.allDates.forEach { date ->
                                scheduleShiftMap.remove(date)
                            }

                            val userDates = data.personSchedules[name] ?: emptyList()
                            var importedDayCount = 0
                            var importedNightCount = 0
                            userDates.forEach { date ->
                                val shift = data.shiftTypes[Pair(name, date)] ?: "DAY"
                                scheduleShiftMap[date] = shift
                                if (shift == "NIGHT") importedNightCount++ else importedDayCount++
                            }

                            saveScheduleShifts(context, scheduleShiftMap.toMap())
                            val toastMsg = when {
                                importedNightCount > 0 && importedDayCount > 0 ->
                                    "已导入 $name 的排班，共 ${userDates.size} 天（白班 $importedDayCount 天，夜班 $importedNightCount 天）"
                                importedNightCount > 0 ->
                                    "已导入 $name 的排班，共 ${userDates.size} 天（夜班）"
                                else ->
                                    "已导入 $name 的排班，共 ${userDates.size} 天（白班）"
                            }
                            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                        }
                        pendingScheduleData = null
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingScheduleData = null }) {
                    Text("取消")
                }
            }
        )
    }

}

@Composable
private fun ClockDial(
    label: String,
    totalUnits: Int,
    quarterLabels: List<String>,
    handAngleDegrees: Float,
    handColor: Color,
    handStrokeWidth: Dp,
    handLengthRatio: Float,
    isSecondHand: Boolean = false,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val textPaint = remember(onSurfaceColor) {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            color = android.graphics.Color.argb(
                (onSurfaceColor.alpha * 180).toInt(),
                (onSurfaceColor.red * 255).toInt(),
                (onSurfaceColor.green * 255).toInt(),
                (onSurfaceColor.blue * 255).toInt()
            )
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f - 2.dp.toPx()

                // 表盘背景与外圈边框
                drawCircle(
                    color = onSurfaceColor.copy(alpha = 0.04f),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = onSurfaceColor.copy(alpha = 0.15f),
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                )

                textPaint.textSize = radius * 0.22f
                val stepAngle = 360f / totalUnits

                for (i in 0 until totalUnits) {
                    val angleRad = (i * stepAngle - 90f) * (Math.PI / 180f)
                    val isQuarter = (i % (totalUnits / 4) == 0)
                    val isFive = (totalUnits == 60 && i % 5 == 0)

                    val tickLength = when {
                        isQuarter -> radius * 0.18f
                        isFive -> radius * 0.13f
                        else -> radius * 0.08f
                    }
                    val strokeW = when {
                        isQuarter -> 1.8.dp.toPx()
                        isFive -> 1.2.dp.toPx()
                        else -> 0.7.dp.toPx()
                    }
                    val alpha = when {
                        isQuarter -> 0.65f
                        isFive -> 0.45f
                        else -> 0.25f
                    }

                    val start = androidx.compose.ui.geometry.Offset(
                        x = center.x + (radius - tickLength) * kotlin.math.cos(angleRad).toFloat(),
                        y = center.y + (radius - tickLength) * kotlin.math.sin(angleRad).toFloat()
                    )
                    val end = androidx.compose.ui.geometry.Offset(
                        x = center.x + radius * kotlin.math.cos(angleRad).toFloat(),
                        y = center.y + radius * kotlin.math.sin(angleRad).toFloat()
                    )
                    drawLine(
                        color = onSurfaceColor.copy(alpha = alpha),
                        start = start,
                        end = end,
                        strokeWidth = strokeW
                    )

                    // 4个刻度数字 (上、右、下、左)
                    if (isQuarter) {
                        val quarterIndex = (i / (totalUnits / 4)) % quarterLabels.size
                        val text = quarterLabels[quarterIndex]
                        val textRadius = radius * 0.65f
                        val textX = center.x + textRadius * kotlin.math.cos(angleRad).toFloat()
                        val textY = center.y + textRadius * kotlin.math.sin(angleRad).toFloat() - (textPaint.descent() + textPaint.ascent()) / 2
                        drawContext.canvas.nativeCanvas.drawText(text, textX, textY, textPaint)
                    }
                }

                // 指针
                val handAngleRad = handAngleDegrees * (Math.PI / 180f)
                val handLength = radius * handLengthRatio
                val handEnd = androidx.compose.ui.geometry.Offset(
                    x = center.x + handLength * kotlin.math.cos(handAngleRad).toFloat(),
                    y = center.y + handLength * kotlin.math.sin(handAngleRad).toFloat()
                )

                if (isSecondHand) {
                    // 秒针带配重尾部
                    val tailLength = radius * 0.18f
                    val tailStart = androidx.compose.ui.geometry.Offset(
                        x = center.x - tailLength * kotlin.math.cos(handAngleRad).toFloat(),
                        y = center.y - tailLength * kotlin.math.sin(handAngleRad).toFloat()
                    )
                    drawLine(
                        color = handColor,
                        start = tailStart,
                        end = handEnd,
                        strokeWidth = handStrokeWidth.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = handColor,
                        start = center,
                        end = handEnd,
                        strokeWidth = handStrokeWidth.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }

                // 中心轴点
                val centerRadius = if (isSecondHand) 2.5.dp.toPx() else 3.5.dp.toPx()
                drawCircle(
                    color = handColor,
                    radius = centerRadius,
                    center = center
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WorkSummary(
    workdays: Int,
    totalHours: Double,
    monthlyHours: Double,
    targetDateLabel: String,
    targetDateHours: Double,
    hasPunches: Boolean,
    workdaysUpToToday: Int,
    dailyHours: Double,
    monthLabel: String = "本月",
    modifier: Modifier = Modifier,
    isTimerClickable: Boolean = false,
    isPastMonth: Boolean = false,
    isFutureMonth: Boolean = false,
    futureDayShiftCount: Int = 0,
    futureNightShiftCount: Int = 0,
    selectedFutureDateText: String = "",
    hasMonthData: Boolean = false,
    onClick: () -> Unit = {},
    onMonthlyStatsClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    onPlanLongClick: () -> Unit = {}
) {
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val totalHoursLabel = remember(locale, totalHours) { String.format(locale, "%.1f", totalHours) }
    val monthlyHoursLabel = remember(locale, monthlyHours) { String.format(locale, "%.1f", monthlyHours) }
    val remaining = totalHours - monthlyHours
    val isOvertime = remaining <= 0
    val displayHours = if (isOvertime) -remaining else remaining
    val displayHoursLabel = remember(locale, displayHours) {
        String.format(locale, "%.1f", displayHours)
    }
    val targetDateHoursLabel = remember(locale, targetDateHours) { String.format(locale, "%.1f", targetDateHours) }
    val dailyHoursLabel = remember(locale, dailyHours) { String.format(locale, "%.1f", dailyHours) }
    
    // 计算截止今天的理论工时
    val theoreticalHours = workdaysUpToToday * dailyHours
    val theoreticalHoursLabel = remember(locale, theoreticalHours) { String.format(locale, "%.1f", theoreticalHours) }
    val difference = theoreticalHours - monthlyHours
    val differenceLabel = remember(locale, difference) { String.format(locale, "%.1f", kotlin.math.abs(difference)) }
    val isShortage = difference > 0 // 少打了
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "共有${workdays}个工作日，总工时${totalHoursLabel}小时",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            if (isFutureMonth) {
                val hasFutureShifts = futureDayShiftCount > 0 || futureNightShiftCount > 0
                Text(
                    text = if (hasFutureShifts) {
                        "${monthLabel}排班：白班 ${futureDayShiftCount} 天 / 夜班 ${futureNightShiftCount} 天"
                    } else {
                        "${monthLabel}暂未导入排班"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (selectedFutureDateText.isNotEmpty()) {
                        selectedFutureDateText
                    } else {
                        "${monthLabel}尚未开始打卡"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val isMonthlyClickable = hasMonthData

                // 新格式：XX月已打卡：X +/- Y = XX小时
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (isMonthlyClickable) Modifier.clickable { onMonthlyStatsClick() } else Modifier
                ) {
                    Text(
                        text = "${monthLabel}已打卡：${workdaysUpToToday} X ${dailyHoursLabel} ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isShortage) "- " else "+ ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = differenceLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isShortage) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
                    )
                    Text(
                        text = " = ${monthlyHoursLabel}小时",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!isPastMonth) {
                    Text(
                        text = if (isOvertime) "${monthLabel}已多打：${displayHoursLabel}小时" else "还需打卡：${displayHoursLabel}小时",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = rememberRipple(),
                            onClick = onPlanClick,
                            onLongClick = onPlanLongClick
                        )
                    )
                    Text(
                        text = if (hasPunches) {
                            "${targetDateLabel}：${targetDateHoursLabel}小时"
                        } else {
                            targetDateLabel.replace("已打卡", "无打卡记录")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = if (isTimerClickable) Modifier.clickable { onClick() } else Modifier
                    )
                } else if (targetDateLabel.isNotEmpty()) {
                    Text(
                        text = if (hasPunches) {
                            "${targetDateLabel}：${targetDateHoursLabel}小时"
                        } else {
                            targetDateLabel.replace("已打卡", "无打卡记录")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    isWorkday: Boolean,
    isRestDay: Boolean,
    hasPunchOnRestDay: Boolean,
    onLongPress: () -> Unit,
    onDoubleClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    shiftType: String? = null,
    isMissingPunch: Boolean = false
) {
    val textColor = when {
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        isRestDay && shiftType == null -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    val background = when {
        !isCurrentMonth -> Color.Transparent
        isWorkday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        else -> Color.Transparent
    }

    val animatedAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.6f else 0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "selectedAlpha"
    )
    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isSelected) 3.dp else 0.dp,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "selectedBorderWidth"
    )

    val borderStroke = if (animatedBorderWidth > 0.1.dp && !isToday) {
        androidx.compose.foundation.BorderStroke(
            width = animatedBorderWidth,
            color = MaterialTheme.colorScheme.error.copy(alpha = animatedAlpha)
        )
    } else {
        null
    }

    Surface(
        modifier = modifier
            .combinedClickable(
                onLongClick = { if (isCurrentMonth) onLongPress() },
                onClick = { if (isCurrentMonth) onClick() },
                onDoubleClick = { if (isCurrentMonth) onDoubleClick() }
            ),
        color = background,
        tonalElevation = if (isToday) 4.dp else 0.dp,
        border = borderStroke,
        shape = RoundedCornerShape(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = if (isMissingPunch) "!" else date.dayOfMonth.toString(),
                color = if (isMissingPunch) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else textColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isMissingPunch) FontWeight.Bold else if (shiftType != null) FontWeight.SemiBold else FontWeight.Normal
            )
            if (isCurrentMonth && shiftType != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                        .background(
                            color = if (shiftType == "DAY") Color(0xFFF59E0B) else Color(0xFF3730A3),
                            shape = RoundedCornerShape(2.dp)
                        )
                        .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = if (shiftType == "DAY") "白" else "夜",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp
                    )
                }
            }
            if (isCurrentMonth && hasPunchOnRestDay) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(6.dp)
                        .background(MaterialTheme.colorScheme.error, shape = CircleShape)
                )
            }
            if (isToday) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                )
            }
        }
    }
}

private fun countWorkdays(month: YearMonth, overrides: Map<LocalDate, Boolean>): Int {
    val start = month.atDay(1)
    val end = month.atEndOfMonth()
    return generateSequence(start) { it.plusDays(1) }
        .takeWhile { !it.isAfter(end) }
        .count { date ->
            overrides[date] ?: isDefaultWorkday(date)
        }
}

private fun countWorkdaysUpToDate(month: YearMonth, today: LocalDate, overrides: Map<LocalDate, Boolean>): Int {
    val start = month.atDay(1)
    val end = when {
        today.isBefore(start) -> return 0
        today.month == month.month && today.year == month.year -> today
        else -> month.atEndOfMonth()
    }
    return generateSequence(start) { it.plusDays(1) }
        .takeWhile { !it.isAfter(end) }
        .count { date ->
            overrides[date] ?: isDefaultWorkday(date)
        }
}


private fun buildMonthGrid(month: YearMonth): List<List<LocalDate>> {
    val firstDay = month.atDay(1)
    val start = firstDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val lastDay = month.atEndOfMonth()
    val end = lastDay.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    val days = generateSequence(start) { it.plusDays(1) }
        .takeWhile { !it.isAfter(end) }
        .toList()

    return days.chunked(7)
}

private fun buildWeekWindow(
    monthGrid: List<List<LocalDate>>,
    today: LocalDate,
    count: Int
): List<List<LocalDate>> {
    if (monthGrid.size <= count) return monthGrid
    val todayIndex = monthGrid.indexOfFirst { week -> week.contains(today) }
    if (todayIndex == -1) return monthGrid.take(count)
    val start = (todayIndex - 1).coerceIn(0, monthGrid.size - count)
    return monthGrid.subList(start, start + count)
}

private fun isDefaultWorkday(date: LocalDate): Boolean {
    return date.dayOfWeek.value in DayOfWeek.MONDAY.value..DayOfWeek.FRIDAY.value
}



fun addPunchTimestamp(context: Context, timestamp: Long = System.currentTimeMillis()) {
    val updated = loadPunches(context).toMutableList().apply {
        add(0, timestamp)
    }
    savePunches(context, updated)
}

class PunchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, createRemoteViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_PUNCH) {
            val punches = loadPunches(context)
            val lastPunch = punches.firstOrNull() ?: 0L
            val now = System.currentTimeMillis()
            if (now - lastPunch < 10_000L) {
                val remain = 10 - (now - lastPunch) / 1000
                Toast.makeText(context, "请等待 ${remain} 秒后再打卡", Toast.LENGTH_SHORT).show()
                return
            }

            addPunchTimestamp(context)
            Toast.makeText(context, "打卡成功", Toast.LENGTH_SHORT).show()
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, PunchWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(component)
            onUpdate(context, appWidgetManager, ids)
        }
    }

    private fun createRemoteViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_punch)
        val today = LocalDate.now()
        val isClockInNext = loadPunches(context).count { timestampToLocalDate(it) == today } % 2 == 0
        if (isClockInNext) {
            views.setTextViewText(R.id.widgetButton, "上班打卡")
            views.setInt(R.id.widgetButton, "setBackgroundResource", R.drawable.bg_widget_clock_in)
        } else {
            views.setTextViewText(R.id.widgetButton, "下班打卡")
            views.setInt(R.id.widgetButton, "setBackgroundResource", R.drawable.bg_widget_clock_out)
        }
        val intent = Intent(context, PunchWidgetProvider::class.java).apply {
            action = ACTION_PUNCH
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(R.id.widgetButton, pendingIntent)

        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val appPendingIntent = PendingIntent.getActivity(
            context,
            1, // Request code 1 for launching app to differentiate from broadcast
            appIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(R.id.widgetIcon, appPendingIntent)

        return views
    }

    companion object {
        const val ACTION_PUNCH = "com.example.dingding.action.PUNCH"
    }
}

private const val PREF_NAME = "dingding_calendar"
private const val PREF_OVERRIDES = "overrides"
private const val PREF_PUNCHES = "punches"
private const val PREF_DAILY_HOURS = "daily_hours"
private const val PREF_PLANNED_DAILY_HOURS = "planned_daily_hours"
private const val PREF_PLANNED_SET_DATE = "planned_set_date"
private const val PREF_PLANNED_BASELINE_HOURS = "planned_baseline_hours"
private const val PREF_PLAN_ACTIVE_MONTH = "plan_active_month"
private const val PREF_SELECTED_CALENDAR_DATES = "selected_calendar_dates"
private const val PREF_SCHEDULE_SHIFTS = "schedule_shifts"
private const val PREF_SCHEDULE_DEFAULT_USER = "schedule_default_user"
private const val PREF_COUNTDOWN_TITLE = "countdown_title"
private const val PREF_COUNTDOWN_DATE = "countdown_date"
private const val PREF_RECIPES_JSON = "recipes_json"

data class CountdownInfo(
    val title: String,
    val date: LocalDate
)

/** 默认每日标准工时（小时） */
const val DEFAULT_DAILY_HOURS = 7.5

/** 默认计划每日工时（小时）——用于计算建议下班时间 */
const val DEFAULT_PLANNED_DAILY_HOURS = 7.5

private fun loadOverrides(context: Context): Map<LocalDate, Boolean> {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    val raw = prefs.getString(PREF_OVERRIDES, "") ?: ""
    if (raw.isBlank()) return emptyMap()
    return raw.split(",")
        .mapNotNull { entry ->
            val parts = entry.split("=")
            if (parts.size != 2) return@mapNotNull null
            val date = runCatching { LocalDate.parse(parts[0]) }.getOrNull() ?: return@mapNotNull null
            val isWorkday = parts[1] == "1"
            date to isWorkday
        }
        .toMap()
}

private fun saveOverrides(context: Context, overrides: Map<LocalDate, Boolean>) {
    val serialized = overrides.entries.joinToString(",") { (date, isWorkday) ->
        "${date}=${if (isWorkday) "1" else "0"}"
    }
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_OVERRIDES, serialized)
        .apply()
}

private fun loadPunches(context: Context): List<Long> {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    val raw = prefs.getString(PREF_PUNCHES, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(",")
        .mapNotNull { it.toLongOrNull() }
        .filter { it > 0 }
}

private fun savePunches(context: Context, punches: List<Long>) {
    val serialized = punches.joinToString(",")
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_PUNCHES, serialized)
        .apply()

    // 发送广播触发桌面 Widget 更新状态
    val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
    val component = android.content.ComponentName(context, PunchWidgetProvider::class.java)
    val ids = appWidgetManager.getAppWidgetIds(component)
    val updateIntent = android.content.Intent(context, PunchWidgetProvider::class.java).apply {
        action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
        putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
    }
    context.sendBroadcast(updateIntent)
}

private fun loadAdjustInfo(context: Context): AdjustInfo? {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    val monthStr = prefs.getString(PREF_ADJUST_MONTH, null) ?: return null
    val hours = Double.fromBits(prefs.getLong(PREF_ADJUST_HOURS, Double.NaN.toRawBits()))
    val end = prefs.getLong(PREF_ADJUST_END, -1L)
    if (hours.isNaN() || end <= 0) return null
    val month = runCatching { YearMonth.parse(monthStr) }.getOrNull() ?: return null
    return AdjustInfo(month = month, hours = hours, endMillis = end)
}

private fun saveAdjustInfo(context: Context, info: AdjustInfo?) {
    val edit = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
    if (info == null) {
        edit.remove(PREF_ADJUST_MONTH)
        edit.remove(PREF_ADJUST_HOURS)
        edit.remove(PREF_ADJUST_END)
    } else {
        edit.putString(PREF_ADJUST_MONTH, info.month.toString())
        edit.putLong(PREF_ADJUST_HOURS, info.hours.toRawBits())
        edit.putLong(PREF_ADJUST_END, info.endMillis)
    }
    edit.apply()
}

private fun loadDailyHours(context: Context): Double {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return prefs.getFloat(PREF_DAILY_HOURS, DEFAULT_DAILY_HOURS.toFloat()).toDouble()
}

private fun saveDailyHours(context: Context, hours: Double) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putFloat(PREF_DAILY_HOURS, hours.toFloat())
        .apply()
}

private fun loadCountdownInfo(context: Context): CountdownInfo? {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    val title = prefs.getString(PREF_COUNTDOWN_TITLE, null)?.trim() ?: return null
    val dateRaw = prefs.getString(PREF_COUNTDOWN_DATE, null) ?: return null
    if (title.isEmpty()) return null
    val date = runCatching { LocalDate.parse(dateRaw) }.getOrNull() ?: return null
    return CountdownInfo(title = title, date = date)
}

private fun saveCountdownInfo(context: Context, info: CountdownInfo?) {
    val edit = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
    if (info == null) {
        edit.remove(PREF_COUNTDOWN_TITLE)
        edit.remove(PREF_COUNTDOWN_DATE)
    } else {
        edit.putString(PREF_COUNTDOWN_TITLE, info.title.trim())
        edit.putString(PREF_COUNTDOWN_DATE, info.date.toString())
    }
    edit.apply()
}

private val recipeGson = Gson()

private fun loadRecipes(context: Context): Map<LocalDate, DailyRecipe> {
    val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getString(PREF_RECIPES_JSON, "") ?: ""
    if (raw.isBlank()) return emptyMap()
    return runCatching {
        val type = object : TypeToken<Map<String, DailyRecipe>>() {}.type
        val parsed: Map<String, DailyRecipe> = recipeGson.fromJson(raw, type) ?: emptyMap()
        parsed.mapNotNull { (dateStr, recipe) ->
            val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@mapNotNull null
            if (recipe.isEmpty()) null else (date to recipe)
        }.toMap()
    }.getOrDefault(emptyMap())
}

private fun saveRecipes(context: Context, recipes: Map<LocalDate, DailyRecipe>) {
    val serializedMap = recipes
        .filterValues { !it.isEmpty() }
        .mapKeys { (date, _) -> date.toString() }
    val edit = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
    if (serializedMap.isEmpty()) {
        edit.remove(PREF_RECIPES_JSON)
    } else {
        edit.putString(PREF_RECIPES_JSON, recipeGson.toJson(serializedMap))
    }
    edit.apply()
}

private fun clearExpiredRecipesIfNeeded(
    context: Context,
    currentRealMonth: YearMonth
): Boolean {
    val loaded = loadRecipes(context)
    if (loaded.isEmpty()) return false
    val firstDayOfCurrentMonth = currentRealMonth.atDay(1)
    val remaining = loaded.filterKeys { !it.isBefore(firstDayOfCurrentMonth) }
    if (remaining.size != loaded.size) {
        saveRecipes(context, remaining)
        return true
    }
    return false
}

private data class MealSectionDisplay(
    val keyPrefix: String,
    val title: String,
    val groups: List<RecipeCategoryGroup>,
    val accentColor: Color,
    val badgeBgColor: Color
)

@Composable
private fun Modifier.scrollableCardBoundarySwitch(
    listState: LazyListState,
    onSwitchPage: (Int) -> Unit
): Modifier {
    val currentOnSwitchPage by rememberUpdatedState(onSwitchPage)
    return this.pointerInput(listState) {
        val touchSlop = viewConfiguration.touchSlop
        val switchThreshold = 80f
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val pointerId = down.id
            val startedAtTop = !listState.canScrollBackward
            val startedAtBottom = !listState.canScrollForward
            var totalDx = 0f
            var totalDy = 0f
            // 0 = 未决定, 1 = 水平滑动(交由外层切换日期), 2 = 列表正常滚动(阻止冒泡), 3 = 到顶/到底后继续滑动(切换显示内容)
            var mode = 0

            while (true) {
                val initialEvent = awaitPointerEvent(PointerEventPass.Initial)
                val initialChange = initialEvent.changes.firstOrNull { it.id == pointerId } ?: break
                if (!initialChange.pressed) break

                val delta = initialChange.position - initialChange.previousPosition
                totalDx += delta.x
                totalDy += delta.y

                if (mode == 0) {
                    val absDx = kotlin.math.abs(totalDx)
                    val absDy = kotlin.math.abs(totalDy)
                    if (absDx > touchSlop || absDy > touchSlop) {
                        mode = if (absDx >= absDy) {
                            1
                        } else if ((totalDy < 0f && startedAtBottom) || (totalDy > 0f && startedAtTop)) {
                            3
                        } else {
                            2
                        }
                    }
                }

                if (mode == 3) {
                    initialChange.consume()
                }

                val mainEvent = awaitPointerEvent(PointerEventPass.Main)
                val mainChange = mainEvent.changes.firstOrNull { it.id == pointerId } ?: break
                if (!mainChange.pressed) break

                if (mode == 2) {
                    mainChange.consume()
                }
            }

            if (mode == 3) {
                if (totalDy < -switchThreshold && startedAtBottom) {
                    currentOnSwitchPage(1)
                } else if (totalDy > switchThreshold && startedAtTop) {
                    currentOnSwitchPage(-1)
                }
            }
        }
    }
}

@Composable
private fun RecipeCardContent(
    date: LocalDate,
    today: LocalDate,
    recipe: DailyRecipe,
    onSwitchPage: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, date, today) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && date == today) {
                currentTime = LocalTime.now()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(date, today) {
        if (date == today) {
            while (true) {
                currentTime = LocalTime.now()
                delay(15_000L)
            }
        }
    }

    // 显示当天菜谱时：08:30 以前默认（先早餐后午餐），08:30 及以后倒向（先午餐后早餐）；非当天保持默认顺序
    val showLunchFirst = date == today && !currentTime.isBefore(LocalTime.of(8, 30))

    LaunchedEffect(date, showLunchFirst) {
        listState.scrollToItem(0)
    }
    val isScrollable by remember {
        derivedStateOf {
            listState.canScrollForward || listState.canScrollBackward
        }
    }

    val breakfastAccent = Color(0xFFD97706)
    val breakfastBg = Color(0xFFF59E0B).copy(alpha = 0.14f)
    val lunchAccent = MaterialTheme.colorScheme.primary
    val lunchBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val dateLabel = "${date.monthValue}月${date.dayOfMonth}日"

    val breakfastSection = MealSectionDisplay(
        keyPrefix = "bf",
        title = "早餐",
        groups = recipe.breakfast,
        accentColor = breakfastAccent,
        badgeBgColor = breakfastBg
    )
    val lunchSection = MealSectionDisplay(
        keyPrefix = "lc",
        title = "午餐",
        groups = recipe.lunch,
        accentColor = lunchAccent,
        badgeBgColor = lunchBg
    )
    val orderedSections = if (showLunchFirst) {
        listOf(lunchSection, breakfastSection)
    } else {
        listOf(breakfastSection, lunchSection)
    }.filter { it.groups.isNotEmpty() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scrollableCardBoundarySwitch(
                listState = listState,
                onSwitchPage = onSwitchPage
            )
    ) {
        LazyColumn(
            state = listState,
            userScrollEnabled = isScrollable,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            orderedSections.forEachIndexed { sectionIndex, section ->
                item(key = "header_${section.keyPrefix}_$date") {
                    Row(
                        modifier = Modifier.padding(top = if (sectionIndex > 0) 4.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(section.badgeBgColor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = section.accentColor
                            )
                        }
                        if (sectionIndex == 0) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = section.groups,
                    key = { idx, group -> "${section.keyPrefix}_${date}_${idx}_${group.category}" }
                ) { _, group ->
                    RecipeCategoryRow(
                        category = group.category,
                        items = group.items,
                        accentColor = section.accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeCategoryRow(
    category: String,
    items: List<String>,
    accentColor: Color
) {
    Text(
        text = androidx.compose.ui.text.buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            ) {
                append("${category}：")
            }
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                append(items.joinToString(" · "))
            }
        },
        style = MaterialTheme.typography.bodySmall,
        lineHeight = 18.sp
    )
}

private fun formatHoursInput(hours: Double, locale: Locale): String {
    return if (hours * 10.0 == kotlin.math.floor(hours * 10.0)) {
        String.format(locale, "%.1f", hours)
    } else {
        hours.toBigDecimal().stripTrailingZeros().toPlainString()
    }
}

@Composable
private fun CountdownCardContent(
    info: CountdownInfo,
    today: LocalDate,
    locale: Locale,
    dateFormatter: DateTimeFormatter,
    isCompactHeight: Boolean = false
) {
    val daysDiff = remember(today, info.date) {
        ChronoUnit.DAYS.between(today, info.date)
    }
    val weekdayLabel = remember(info.date, locale) {
        info.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
    }

    val accentColor = when {
        daysDiff > 0L -> MaterialTheme.colorScheme.primary
        daysDiff == 0L -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val tagBgColor = when {
        daysDiff > 0L -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        daysDiff == 0L -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }
    val tagLabel = when {
        daysDiff > 0L -> "倒数日"
        daysDiff == 0L -> "就是今天"
        else -> "已过去"
    }
    val badgeBgColor = when {
        daysDiff > 0L -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        daysDiff == 0L -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = if (isCompactHeight) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(tagBgColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tagLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                }
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "目标日：${info.date.format(dateFormatter)}（${weekdayLabel}）",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .background(badgeBgColor, RoundedCornerShape(10.dp))
                .padding(
                    horizontal = 14.dp,
                    vertical = if (isCompactHeight) 6.dp else 10.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            if (daysDiff == 0L) {
                Text(
                    text = "今天",
                    fontSize = if (isCompactHeight) 20.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            } else {
                val absDays = kotlin.math.abs(daysDiff)
                val prefixText = if (daysDiff > 0L) "还有" else "已过"
                if (isCompactHeight) {
                    Text(
                        text = androidx.compose.ui.text.buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append("$prefixText ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            ) {
                                append(absDays.toString())
                            }
                            withStyle(
                                SpanStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(" 天")
                            }
                        }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Text(
                            text = prefixText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = androidx.compose.ui.text.buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                ) {
                                    append(absDays.toString())
                                }
                                withStyle(
                                    SpanStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    append(" 天")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun SettingsScreen(
    onDismissRequest: () -> Unit,
    recipeSubtitle: String,
    onImportRecipeClick: () -> Unit,
    onImportRecipeLongClick: () -> Unit,
    countdownSubtitle: String,
    onSetCountdownClick: () -> Unit,
    dailyHoursSubtitle: String,
    onSetDailyHoursClick: () -> Unit,
    scheduleSubtitle: String,
    onScheduleClick: () -> Unit,
    onScheduleLongClick: () -> Unit,
    syncSubtitle: String,
    onSyncClick: () -> Unit,
    adjustSubtitle: String,
    hasActiveAdjust: Boolean,
    onAdjustClick: () -> Unit,
    onAdjustLongClick: () -> Unit
) {
    BackHandler(onBack = onDismissRequest)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("配置", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismissRequest) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SettingsActionButton(
                text = "导入菜谱",
                subtitle = recipeSubtitle,
                onClick = onImportRecipeClick,
                onLongClick = onImportRecipeLongClick
            )

            SettingsActionButton(
                text = "设置倒数日",
                subtitle = countdownSubtitle,
                onClick = onSetCountdownClick
            )

            SettingsActionButton(
                text = "设置每日工时",
                subtitle = dailyHoursSubtitle,
                onClick = onSetDailyHoursClick
            )

            SettingsActionButton(
                text = "本月排班",
                subtitle = scheduleSubtitle,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onScheduleClick,
                onLongClick = onScheduleLongClick
            )

            SettingsActionButton(
                text = "数据同步",
                subtitle = syncSubtitle,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onSyncClick
            )

            SettingsActionButton(
                text = "修正工时",
                subtitle = adjustSubtitle,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                showBadgeDot = hasActiveAdjust,
                onClick = onAdjustClick,
                onLongClick = onAdjustLongClick
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SettingsActionButton(
    text: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    showBadgeDot: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (subtitle != null) 62.dp else 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(),
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Box {
                    Text(
                        text = text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (showBadgeDot) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 10.dp, y = (-2).dp)
                                .size(7.dp)
                                .background(MaterialTheme.colorScheme.error, shape = CircleShape)
                        )
                    }
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun loadPlannedDailyHours(context: Context): Double {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return prefs.getFloat(PREF_PLANNED_DAILY_HOURS, DEFAULT_PLANNED_DAILY_HOURS.toFloat()).toDouble()
}

private fun savePlannedDailyHours(context: Context, hours: Double) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putFloat(PREF_PLANNED_DAILY_HOURS, hours.toFloat())
        .apply()
}

private fun loadPlannedSetDate(context: Context): LocalDate? {
    val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getString(PREF_PLANNED_SET_DATE, null) ?: return null
    return runCatching { LocalDate.parse(raw) }.getOrNull()
}

private fun savePlannedSetDate(context: Context, date: LocalDate) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_PLANNED_SET_DATE, date.toString())
        .putString(PREF_PLAN_ACTIVE_MONTH, YearMonth.from(date).toString())
        .apply()
}

private fun clearExpiredMonthlyPlanIfNeeded(
    context: Context,
    currentRealMonth: YearMonth,
    currentDailyHours: Double
): Boolean {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    val savedSetDate = loadPlannedSetDate(context)
    val savedDates = loadSelectedCalendarDates(context)
    val savedActiveMonth = prefs.getString(PREF_PLAN_ACTIVE_MONTH, null)
        ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }

    val isSetDateExpired = savedSetDate != null && YearMonth.from(savedSetDate) != currentRealMonth
    val areSelectedDatesExpired = savedDates.isNotEmpty() && savedDates.all { YearMonth.from(it) != currentRealMonth }
    val isRecordedMonthExpired = savedActiveMonth != null && savedActiveMonth != currentRealMonth

    if (isSetDateExpired || areSelectedDatesExpired || isRecordedMonthExpired) {
        prefs.edit()
            .putFloat(PREF_PLANNED_DAILY_HOURS, currentDailyHours.toFloat())
            .remove(PREF_PLANNED_SET_DATE)
            .remove(PREF_PLANNED_BASELINE_HOURS)
            .putString(PREF_SELECTED_CALENDAR_DATES, "")
            .putString(PREF_PLAN_ACTIVE_MONTH, currentRealMonth.toString())
            .apply()
        return true
    }

    if (savedActiveMonth != currentRealMonth) {
        prefs.edit().putString(PREF_PLAN_ACTIVE_MONTH, currentRealMonth.toString()).apply()
    }
    return false
}

private fun clearPlannedSetDate(context: Context) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .remove(PREF_PLANNED_SET_DATE)
        .apply()
}

private fun loadPlannedBaselineHours(context: Context): Double? {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    if (!prefs.contains(PREF_PLANNED_BASELINE_HOURS)) return null
    val value = Double.fromBits(prefs.getLong(PREF_PLANNED_BASELINE_HOURS, Double.NaN.toRawBits()))
    return value.takeIf { !it.isNaN() && it >= 0.0 }
}

private fun savePlannedBaselineHours(context: Context, hours: Double?) {
    val edit = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
    if (hours == null || hours.isNaN()) {
        edit.remove(PREF_PLANNED_BASELINE_HOURS)
    } else {
        edit.putLong(PREF_PLANNED_BASELINE_HOURS, hours.toRawBits())
    }
    edit.apply()
}

private fun countPlannedDaysInRange(
    start: LocalDate,
    endInclusive: LocalDate,
    plannedDates: List<LocalDate>,
    overrides: Map<LocalDate, Boolean>,
    punches: List<Long>
): Int {
    if (endInclusive.isBefore(start)) return 0
    val targetMonth = YearMonth.from(start)
    val validPlannedInMonth = plannedDates.filter {
        YearMonth.from(it) == targetMonth && !it.isBefore(start)
    }
    if (validPlannedInMonth.isNotEmpty()) {
        return validPlannedInMonth.count { !it.isAfter(endInclusive) }
    }
    val workdayCount = generateSequence(start) { it.plusDays(1) }
        .takeWhile { !it.isAfter(endInclusive) }
        .count { date -> overrides[date] ?: isDefaultWorkday(date) }
    val startIsWorkday = overrides[start] ?: isDefaultWorkday(start)
    val extraStartRestDay = if (!startIsWorkday && punches.any { timestampToLocalDate(it) == start }) 1 else 0
    return workdayCount + extraStartRestDay
}

private fun calculatePlanBaselineHours(
    punches: List<Long>,
    month: YearMonth,
    effectiveSetDate: LocalDate,
    adjustInfo: AdjustInfo?,
    savedBaselineHours: Double?
): Double {
    val zone = ZoneId.systemDefault()
    val monthStart = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val setDateStart = effectiveSetDate.atStartOfDay(zone).toInstant().toEpochMilli()
    if (setDateStart <= monthStart) {
        return 0.0
    }
    // 1. 无修正工时：动态统计月初至计划起始日零点前的本地已成对工时
    if (adjustInfo == null || adjustInfo.month != month) {
        return calculateWorkedMillis(punches, monthStart, setDateStart) / 3_600_000.0
    }
    // 2. 修正截止时间早于计划起始日零点：修正工时 + [修正截止时间, 计划起始日零点) 之间完成的成对工时
    if (adjustInfo.endMillis < setDateStart) {
        val sorted = punches.sorted()
        var betweenMillis = 0L
        var i = 0
        while (i < sorted.size) {
            val s = sorted[i]
            val e = sorted.getOrNull(i + 1)
            val sDate = timestampToLocalDate(s)
            if (e == null || sDate != timestampToLocalDate(e)) {
                i += 1
                continue
            }
            if (YearMonth.from(sDate) == month && e > adjustInfo.endMillis && e <= setDateStart && e > s) {
                betweenMillis += (e - s)
            }
            i += 2
        }
        return adjustInfo.hours + betweenMillis / 3_600_000.0
    }
    // 3. 修正截止时间落在计划起始日当天或之后（例如今日中途修正后设定的计划，或计划设定后做了修正但未重设计划）：优先使用设定计划时的基准工时
    return savedBaselineHours ?: (calculateWorkedMillis(punches, monthStart, setDateStart) / 3_600_000.0)
}

private fun calculateEffectiveTodayHours(
    punches: List<Long>,
    today: LocalDate,
    month: YearMonth,
    adjustInfo: AdjustInfo?
): Double {
    if (YearMonth.from(today) != month) return 0.0
    if (adjustInfo == null || adjustInfo.month != month) {
        return calculateHoursForDay(punches, today)
    }
    val zone = ZoneId.systemDefault()
    val startOfToday = today.atStartOfDay(zone).toInstant().toEpochMilli()
    val endOfToday = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    if (adjustInfo.endMillis < startOfToday) {
        return calculateHoursForDay(punches, today)
    }

    val todayPunches = punches.filter { timestampToLocalDate(it) == today }.sorted()
    var afterAdjustMillis = 0L
    var localBeforeAdjustMillis = 0L
    for (i in 0 until todayPunches.size step 2) {
        val s = todayPunches[i]
        val e = todayPunches.getOrNull(i + 1) ?: continue
        if (e > s) {
            if (e > adjustInfo.endMillis) {
                afterAdjustMillis += (e - s)
            } else {
                localBeforeAdjustMillis += (e - s)
            }
        }
    }

    val monthStart = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val localBeforeTodayHours = calculateWorkedMillis(punches, monthStart, startOfToday) / 3_600_000.0
    val inferredBeforeAdjustHours = adjustInfo.hours - localBeforeTodayHours
    val maxPossibleBeforeAdjustHours = (minOf(adjustInfo.endMillis, endOfToday) - startOfToday).coerceAtLeast(0L) / 3_600_000.0
    val beforeAdjustHours = if (inferredBeforeAdjustHours in 0.0..(maxPossibleBeforeAdjustHours + 1e-6)) {
        inferredBeforeAdjustHours
    } else {
        localBeforeAdjustMillis / 3_600_000.0
    }
    return beforeAdjustHours + afterAdjustMillis / 3_600_000.0
}


private fun loadSelectedCalendarDates(context: Context): List<LocalDate> {
    val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getString(PREF_SELECTED_CALENDAR_DATES, "") ?: ""
    if (raw.isEmpty()) return emptyList()
    return raw.split(",").mapNotNull {
        runCatching { LocalDate.parse(it) }.getOrNull()
    }
}

private fun saveSelectedCalendarDates(context: Context, dates: List<LocalDate>) {
    val serialized = dates.joinToString(",") { it.toString() }
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_SELECTED_CALENDAR_DATES, serialized)
        .apply()
}

fun loadScheduleShifts(context: Context): Map<LocalDate, String> {
    val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getString(PREF_SCHEDULE_SHIFTS, "") ?: ""
    if (raw.isBlank()) return emptyMap()
    return raw.split(",")
        .mapNotNull { entry ->
            val parts = entry.split("=")
            if (parts.size != 2) return@mapNotNull null
            val date = runCatching { LocalDate.parse(parts[0]) }.getOrNull() ?: return@mapNotNull null
            val shift = parts[1].trim()
            if (shift == "DAY" || shift == "NIGHT") date to shift else null
        }
        .toMap()
}

fun saveScheduleShifts(context: Context, scheduleMap: Map<LocalDate, String>) {
    val serialized = scheduleMap.entries.joinToString(",") { (date, shift) ->
        "${date}=${shift}"
    }
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_SCHEDULE_SHIFTS, serialized)
        .apply()
}

fun loadScheduleDefaultUser(context: Context): String {
    return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getString(PREF_SCHEDULE_DEFAULT_USER, "") ?: ""
}

fun saveScheduleDefaultUser(context: Context, userName: String) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PREF_SCHEDULE_DEFAULT_USER, userName)
        .apply()
}

private fun calculateHoursForDay(punches: List<Long>, date: LocalDate): Double {
    val zone = ZoneId.systemDefault()
    val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val millis = calculateWorkedMillis(punches, start, end)
    return millis / 3_600_000.0
}

@Composable
private fun MonthlyStatsDialog(
    yearMonth: YearMonth,
    punches: List<Long>,
    overrides: Map<LocalDate, Boolean>,
    today: LocalDate,
    adjustInfo: AdjustInfo?,
    onDismissRequest: () -> Unit
) {
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    
    val stats = remember(yearMonth, punches, overrides, today, adjustInfo) {
        val adjustedEnd = if (adjustInfo != null && adjustInfo.month == yearMonth) {
            adjustInfo.endMillis
        } else null
        val adjustedEndDate = adjustedEnd?.let { timestampToLocalDate(it) }

        val daysInMonth = (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
        val now = System.currentTimeMillis()
        daysInMonth.filter { date ->
            val isFullyAdjusted = adjustedEndDate != null && date < adjustedEndDate
            val isDateValid = if (date == today) {
                val todayPunches = punches.filter { timestampToLocalDate(it) == today }
                todayPunches.isNotEmpty()
            } else {
                date < today
            }
            isDateValid && !isFullyAdjusted
        }.map { date ->
            val isWorkday = overrides[date] ?: isDefaultWorkday(date)
            val dailyPunches = punches.filter { timestampToLocalDate(it) == date }.sorted()
            var dailyTotalMillis = 0L
            for (i in 0 until dailyPunches.size step 2) {
                val start = dailyPunches[i]
                val end = dailyPunches.getOrNull(i + 1)
                if (end != null) {
                    // 只有下班时间戳晚于修正截止时间的成对打卡，才未包含在修正工时内，整段计入后续工时
                    if (end >= start && (adjustedEnd == null || end > adjustedEnd)) {
                        dailyTotalMillis += (end - start)
                    }
                } else if (date == today) {
                    // 今日奇数次打卡（上班进行中），实时计算从打卡起到当前的时间
                    if (now > start && (adjustedEnd == null || now > adjustedEnd)) {
                        dailyTotalMillis += (now - start)
                    }
                }
            }
            Triple(date, dailyTotalMillis / (1000.0 * 3600.0), isWorkday)
        }.filter { it.second > 0.0 }.reversed()
    }

    if (stats.isEmpty() && (adjustInfo == null || adjustInfo.month != yearMonth)) {
        LaunchedEffect(Unit) {
            onDismissRequest()
        }
        return
    }

    val maxHours = remember(stats) {
        val maxInStats = stats.maxOfOrNull { it.second } ?: 0.0
        maxOf(8.0, maxInStats)
    }
    
    var isAnimateStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(50L)
        isAnimateStarted = true
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { 
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("本月打卡统计", style = MaterialTheme.typography.titleMedium) 
            }
        },
        text = {
            Box(modifier = Modifier.heightIn(max = 400.dp)) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(stats) { index, (date, hours, isWorkday) ->
                        val targetFraction = (hours / maxHours).toFloat().coerceIn(0f, 1f)
                        var itemAnimateStarted by remember { mutableStateOf(false) }
                        LaunchedEffect(isAnimateStarted) {
                            if (isAnimateStarted) {
                                delay(index * 30L)
                                itemAnimateStarted = true
                            }
                        }

                        val animatedFraction by animateFloatAsState(
                            targetValue = if (itemAnimateStarted) targetFraction else 0f,
                            animationSpec = tween(
                                durationMillis = 600,
                                easing = FastOutSlowInEasing
                            )
                        )

                        val barColor = if (isWorkday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        val dateColor = if (isWorkday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.tertiary

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${date.monthValue}/${date.dayOfMonth}",
                                style = MaterialTheme.typography.bodySmall,
                                color = dateColor,
                                modifier = Modifier.width(45.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(16.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedFraction)
                                        .height(16.dp)
                                        .background(barColor, RoundedCornerShape(4.dp))
                                )
                            }
                            Text(
                                text = String.format(locale, "%.1fh", hours),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = dateColor,
                                modifier = Modifier.width(45.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                    
                    if (adjustInfo != null && adjustInfo.month == yearMonth) {
                        item {
                            val adjustedEndDateTime = LocalDateTime.ofInstant(
                                Instant.ofEpochMilli(adjustInfo.endMillis),
                                ZoneId.systemDefault()
                            )
                            val adjustedEndDate = adjustedEndDateTime.toLocalDate()
                            val startLabel = "${yearMonth.monthValue}/1"
                            val isEndOfDay = adjustedEndDateTime.hour == 23 && adjustedEndDateTime.minute == 59
                            val endLabel = if (isEndOfDay) {
                                "${adjustedEndDate.monthValue}/${adjustedEndDate.dayOfMonth}"
                            } else {
                                "${adjustedEndDate.monthValue}/${adjustedEndDate.dayOfMonth} ${String.format(locale, "%02d:%02d", adjustedEndDateTime.hour, adjustedEndDateTime.minute)}"
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "基准修正：${startLabel} - ${endLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "共计打卡：${String.format(locale, "%.1f", adjustInfo.hours)}h",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

private fun calculateMonthHoursWithAdjust(
    punches: List<Long>,
    month: YearMonth,
    adjustInfo: AdjustInfo?
): Double {
    val zone = ZoneId.systemDefault()
    val start = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    if (adjustInfo == null || adjustInfo.month != month) {
        val millis = calculateWorkedMillis(punches, start, end)
        return millis / 3_600_000.0
    }
    val adjustedEnd = adjustInfo.endMillis.coerceAtMost(end)
    if (adjustedEnd < start) {
        val millis = calculateWorkedMillis(punches, start, end)
        return millis / 3_600_000.0
    }
    val afterMillis = calculateWorkedMillisAfterAdjust(punches, month, adjustedEnd)
    return adjustInfo.hours + afterMillis / 3_600_000.0
}

/**
 * 统计当月在修正截止时间之后才完成配对（即下班卡 end > adjustedEnd）的完整成对工时。
 * 若某段打卡在 adjustedEnd 时尚未打下班卡（例如 09:00~14:00，修正时间为 10:00），
 * 则该段未包含在修正工时中，下班后整段（14:00 - 09:00 = 5h）计入后续工时；
 * 若某段打卡在 adjustedEnd 前已完成成对（例如 09:00~14:00，修正时间为 16:00），
 * 则该段已包含在修正工时中，不再重复计入。
 */
private fun calculateWorkedMillisAfterAdjust(
    punches: List<Long>,
    month: YearMonth,
    adjustedEnd: Long
): Long {
    if (punches.isEmpty()) return 0L
    val sorted = punches.sorted()
    var total = 0L
    var i = 0
    while (i < sorted.size) {
        val start = sorted[i]
        val end = sorted.getOrNull(i + 1)
        val startDate = timestampToLocalDate(start)

        // 只在同一个自然日内两两配对；跨天则说明当天是奇数条，最后一条单独记录不参与工时计算
        if (end == null || startDate != timestampToLocalDate(end)) {
            i += 1
            continue
        }

        if (YearMonth.from(startDate) == month && end > adjustedEnd && end > start) {
            total += (end - start)
        }
        i += 2
    }
    return total
}

private fun calculateWorkedMillis(punches: List<Long>, rangeStart: Long, rangeEnd: Long): Long {
    if (punches.isEmpty()) return 0L
    val sorted = punches.sorted()
    var total = 0L
    var i = 0
    while (i < sorted.size) {
        val start = sorted[i]
        val end = sorted.getOrNull(i + 1)

        // 只在同一个自然日内两两配对；跨天则说明当天是奇数条，最后一条单独记录不参与工时计算
        if (end == null || timestampToLocalDate(start) != timestampToLocalDate(end)) {
            i += 1
            continue
        }

        val intervalStart = maxOf(start, rangeStart)
        val intervalEnd = minOf(end, rangeEnd)
        if (intervalEnd > intervalStart) {
            total += intervalEnd - intervalStart
        }
        i += 2
    }
    return total
}

private fun formatTimestamp(timestamp: Long, locale: Locale): String {
    val dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss", locale)
    return dateTime.format(formatter)
}

private fun timestampToLocalDate(timestamp: Long): LocalDate {
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
}

/**
 * 验证打卡时间是否合理
 * @param targetDate 目标日期
 * @param editingIndex 正在编辑的打卡记录索引
 * @param newTimestamp 新的时间戳
 * @param allPunches 当天的所有打卡记录
 * @param context 上下文
 * @return 错误信息，如果时间合理则返回null
 */
private fun validatePunchTime(
    targetDate: LocalDate,
    editingIndex: Int,
    newTimestamp: Long,
    allPunches: List<Long>,
    context: Context
): String? {
    // 1. 验证时间不能是未来时间
    val now = System.currentTimeMillis()
    if (newTimestamp > now) {
        return "不能选择未来时间"
    }

    // 2. 创建临时列表来验证时间顺序
    val tempList = allPunches.toMutableList()
    tempList[editingIndex] = newTimestamp
    val sorted = tempList.sorted()

    // 3. 验证是否改变了原有的打卡先后顺序（防止时间错位导致身份互换）
    if (sorted.indexOf(newTimestamp) != editingIndex) {
        return if (editingIndex % 2 == 0) {
            "修改后的上班时间不能晚于原本关联的下班时间"
        } else {
            "修改后的下班时间不能早于原本关联的上班时间"
        }
    }

    // 4. 验证相邻打卡时间不能太近（至少间隔1分钟）
    for (i in 0 until sorted.size - 1) {
        val diff = sorted[i + 1] - sorted[i]
        if (diff < 60_000) { // 少于1分钟
            return "打卡时间间隔不能少于1分钟"
        }
    }

    // 5. 验证每日总工时不能超过24小时
    var totalMillis = 0L
    for (i in sorted.indices step 2) {
        if (i + 1 < sorted.size) {
            totalMillis += (sorted[i + 1] - sorted[i])
        }
    }
    if (totalMillis > 24 * 3_600_000L) {
        return "每日总工时不能超过24小时"
    }

    return null // 时间合理，返回null
}

private data class AdjustInfo(
    val month: YearMonth,
    val hours: Double,
    val endMillis: Long
)

private const val PREF_ADJUST_MONTH = "adjust_month"
private const val PREF_ADJUST_HOURS = "adjust_hours"
private const val PREF_ADJUST_END = "adjust_end"

private const val PREF_PUNCH_MODE = "punch_mode"

private fun getPunchMode(context: Context): Int {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return prefs.getInt(PREF_PUNCH_MODE, 0)
}

private fun savePunchMode(context: Context, mode: Int) {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    prefs.edit().putInt(PREF_PUNCH_MODE, mode).apply()
}

@Composable
private fun MonthPickerDialog(
    initialYearMonth: YearMonth,
    currentYearMonth: YearMonth,
    futureMonthsWithData: Set<YearMonth> = emptySet(),
    onMonthSelected: (YearMonth) -> Unit,
    onDismissRequest: () -> Unit
) {
    var pickerYear by remember { mutableStateOf(initialYearMonth.year) }
    val maxSelectableYear = maxOf(
        currentYearMonth.year,
        initialYearMonth.year,
        futureMonthsWithData.maxOfOrNull { it.year } ?: currentYearMonth.year
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { pickerYear -= 1 }) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "上一年"
                    )
                }
                Text(
                    text = "${pickerYear}年",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { pickerYear += 1 },
                    enabled = pickerYear < maxSelectableYear
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "下一年"
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val months = (1..12)
                val rows = months.chunked(3)
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { m ->
                            val itemYearMonth = YearMonth.of(pickerYear, m)
                            val isSelected = itemYearMonth == initialYearMonth
                            val isCurrentRealMonth = itemYearMonth == currentYearMonth
                            val isFuture = itemYearMonth.isAfter(currentYearMonth)
                            val hasFutureData = isFuture && itemYearMonth in futureMonthsWithData
                            val isSelectable = !isFuture || hasFutureData

                            val containerColor = when {
                                !isSelectable -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                isSelected -> MaterialTheme.colorScheme.primary
                                isCurrentRealMonth -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                            val contentColor = when {
                                !isSelectable -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isCurrentRealMonth -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable(enabled = isSelectable) {
                                        onMonthSelected(itemYearMonth)
                                        onDismissRequest()
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = containerColor,
                                contentColor = contentColor,
                                border = when {
                                    isCurrentRealMonth && !isSelected -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                    hasFutureData && !isSelected -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                    else -> null
                                }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = "${m}月",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isCurrentRealMonth || hasFutureData) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onMonthSelected(currentYearMonth)
                    onDismissRequest()
                }
            ) {
                Text("回到本月")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("取消")
            }
        }
    )
}
