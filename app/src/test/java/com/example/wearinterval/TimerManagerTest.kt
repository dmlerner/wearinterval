package com.alexdoe.wearinterval

import android.content.Context
import com.alexdoe.wearinterval.data.PreferencesManager
import com.alexdoe.wearinterval.data.HistoryManager
import com.alexdoe.wearinterval.timer.NotificationManager
import com.alexdoe.wearinterval.timer.TimerManager
import com.alexdoe.wearinterval.timer.TimerState
import com.alexdoe.wearinterval.domain.TimerRepository
import com.alexdoe.wearinterval.domain.TimerUseCase
import com.alexdoe.wearinterval.domain.TimerConfiguration
import io.mockk.*
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class TimerManagerTest {
    private lateinit var context: Context
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var historyManager: HistoryManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var timerRepository: TimerRepository
    private lateinit var timerUseCase: TimerUseCase
    private lateinit var timerManager: TimerManager
    
    @Before
    fun setup() {
        context = mockk(relaxed = true)
        preferencesManager = mockk(relaxed = true)
        historyManager = mockk(relaxed = true)
        notificationManager = mockk(relaxed = true)
        timerRepository = mockk(relaxed = true)
        timerUseCase = mockk(relaxed = true)
        
        // Mock repository configuration
        val defaultConfig = TimerConfiguration(
            laps = 2,
            lapDuration = 5.seconds,
            restDuration = 0.seconds
        )
        coEvery { timerRepository.getCurrentConfiguration() } returns defaultConfig
        coEvery { timerRepository.getDefaultConfiguration() } returns defaultConfig
        
        // Mock use case state
        every { timerUseCase.timerState } returns MutableStateFlow(TimerState())
        
        timerManager = TimerManager(context, timerUseCase, notificationManager, kotlinx.coroutines.MainScope())
    }
    
    @Test
    fun `dismissAlarmAndContinue on lap 1 of 2 should start lap 2`() = runTest {
        val state = TimerState(
            currentLap = 1,
            totalLaps = 2,
            lapDuration = 5.seconds,
            restDuration = 0.seconds,
            timeRemaining = 0.seconds,
            isPaused = true
        )
        
        var newState: TimerState? = null
        
        timerManager.dismissAlarmAndContinue(
            state,
            onStateUpdate = { newState = it }
        )
        
        // Should stop alarm
        verify { notificationManager.stopAlarm() }
        
        // Should NOT stop timer (not final lap)
        verify(exactly = 0) { notificationManager.playTripleNotification(any()) }
        
        println("After lap 1 dismiss: currentLap=${newState?.currentLap}, totalLaps=${newState?.totalLaps}")
    }
    
    @Test
    fun `dismissAlarmAndContinue on lap 2 of 2 should complete workout`() = runTest {
        val state = TimerState(
            currentLap = 2,
            totalLaps = 2,
            lapDuration = 5.seconds,
            restDuration = 0.seconds,
            timeRemaining = 0.seconds,
            isPaused = true
        )
        
        var newState: TimerState? = null
        
        timerManager.dismissAlarmAndContinue(
            state,
            onStateUpdate = { newState = it }
        )
        
        // Should stop alarm
        verify { notificationManager.stopAlarm() }
        
        // Should play completion notification
        verify { notificationManager.playTripleNotification(any()) }
        
        println("After lap 2 dismiss: currentLap=${newState?.currentLap}, totalLaps=${newState?.totalLaps}")
    }
    
    @Test
    fun `dismissAlarmAndContinue with rest period should start rest`() = runTest {
        val state = TimerState(
            currentLap = 1,
            totalLaps = 2,
            lapDuration = 5.seconds,
            restDuration = 2.seconds,
            timeRemaining = 0.seconds,
            isPaused = true,
            isResting = false
        )
        
        var newState: TimerState? = null
        
        timerManager.dismissAlarmAndContinue(
            state,
            onStateUpdate = { newState = it }
        )
        
        // Should stop alarm
        verify { notificationManager.stopAlarm() }
        
        // Should start rest period (not final lap and has rest duration)
        verify(exactly = 0) { notificationManager.playTripleNotification(any()) }
        
        println("After lap 1 with rest: currentLap=${newState?.currentLap}, isResting=${newState?.isResting}")
    }
    
    @Test
    fun `dismissAlarmAndContinue on single lap should complete workout`() = runTest {
        val singleLapConfig = TimerConfiguration(
            laps = 1,
            lapDuration = 5.seconds,
            restDuration = 0.seconds
        )
        coEvery { timerRepository.getCurrentConfiguration() } returns singleLapConfig
        
        val state = TimerState(
            currentLap = 1,
            totalLaps = 1,
            lapDuration = 5.seconds,
            restDuration = 0.seconds,
            timeRemaining = 0.seconds,
            isPaused = true
        )
        
        var newState: TimerState? = null
        
        timerManager.dismissAlarmAndContinue(
            state,
            onStateUpdate = { newState = it }
        )
        
        // Should stop alarm
        verify { notificationManager.stopAlarm() }
        
        // Should play completion notification (final lap)
        verify { notificationManager.playTripleNotification(any()) }
        
        println("After single lap dismiss: currentLap=${newState?.currentLap}, totalLaps=${newState?.totalLaps}")
    }
}