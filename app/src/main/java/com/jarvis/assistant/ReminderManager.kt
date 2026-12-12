
package com.jarvis.assistant

import android.content.Context
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.ReminderEntity

class ReminderManager(context: Context) {

    private val reminderDao =
        JarvisDatabase.getDatabase(context).reminderDao()

    private val scheduler =
        ReminderScheduler(context)

    suspend fun createReminder(
    title: String,
    triggerAtMillis: Long
): Boolean {

    if (triggerAtMillis <= System.currentTimeMillis()) {
        return false
    }

    val reminder = ReminderEntity(
        title = title,
        triggerAtMillis = triggerAtMillis
    )

    val generatedId = reminderDao.insert(reminder)

    val savedReminder = reminder.copy(
        id = generatedId.toInt()
    )

    val scheduled = scheduler.schedule(savedReminder)

    if (!scheduled) {
        reminderDao.deleteById(savedReminder.id)
        return false
    }

    return true
    }
    
    fun observeReminders(): kotlinx.coroutines.flow.Flow<List<ReminderEntity>> {
    return reminderDao.observeAll()
}

suspend fun cancelReminder(id: Int): Boolean {
    val reminder = reminderDao.getById(id) ?: return false

    scheduler.cancel(id)
    reminderDao.delete(reminder)

    return true
}
}
