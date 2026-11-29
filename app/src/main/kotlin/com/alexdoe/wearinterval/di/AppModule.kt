package com.alexdoe.wearinterval.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.alexdoe.wearinterval.data.HistoryManager
import com.alexdoe.wearinterval.data.PreferencesManager
import com.alexdoe.wearinterval.data.TimerRepositoryImpl
import com.alexdoe.wearinterval.domain.TimerRepository
import com.alexdoe.wearinterval.domain.TimerUseCase
import com.alexdoe.wearinterval.timer.NotificationManager
import com.alexdoe.wearinterval.timer.TimerManager
import com.alexdoe.wearinterval.ui.viewmodel.TimerViewModelFactory

/**
 * Simple dependency injection module for the timer architecture.
 * Provides singleton instances of all core components.
 */
object AppModule {
    
    @Volatile
    private var INSTANCE: AppContainer? = null
    
    fun getContainer(context: Context): AppContainer {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: AppContainer(context.applicationContext).also { INSTANCE = it }
        }
    }
}

/**
 * Application-level dependency container
 */
class AppContainer(private val context: Context) {
    
    // Data layer
    private val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(context)
    }
    
    private val historyManager: HistoryManager by lazy {
        HistoryManager(context)
    }
    
    private val timerRepository: TimerRepository by lazy {
        TimerRepositoryImpl(context, preferencesManager, historyManager)
    }
    
    // Domain layer
    private val timerUseCase: TimerUseCase by lazy {
        TimerUseCase(timerRepository)
    }
    
    // Timer infrastructure
    private val notificationManager: NotificationManager by lazy {
        NotificationManager(context, preferencesManager)
    }
    
    private val timerManager: TimerManager by lazy {
        TimerManager(
            context = context,
            timerUseCase = timerUseCase,
            notificationManager = notificationManager,
            coroutineScope = kotlinx.coroutines.MainScope()
        )
    }
    
    // ViewModels
    fun getTimerViewModelFactory(): ViewModelProvider.Factory {
        return TimerViewModelFactory(timerUseCase, timerManager)
    }
    
    // Direct access for non-UI components
    fun provideTimerUseCase(): TimerUseCase = timerUseCase
    fun provideTimerRepository(): TimerRepository = timerRepository
    fun provideTimerManager(): TimerManager = timerManager
    fun provideNotificationManager(): NotificationManager = notificationManager
    fun providePreferencesManager(): PreferencesManager = preferencesManager
    fun provideHistoryManager(): HistoryManager = historyManager
}