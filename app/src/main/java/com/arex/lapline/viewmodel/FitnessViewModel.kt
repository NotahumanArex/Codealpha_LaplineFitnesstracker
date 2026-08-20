package com.arex.lapline.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.arex.lapline.model.DayTotals
import com.arex.lapline.model.Entry
import com.arex.lapline.model.Goals
import com.arex.lapline.model.WeekSummary
import com.arex.lapline.repository.FitnessRepository
import com.arex.lapline.util.DateUtils

class FitnessViewModel : ViewModel() {

    private val repository = FitnessRepository()

    val goals: LiveData<Goals> = repository.goals
    val isReady: LiveData<Boolean> = repository.isReady

    /** Today's totals, recomputed whenever the entries snapshot changes. */
    val todayTotals: MediatorLiveData<DayTotals> = MediatorLiveData()

    /** Last-7-days chart data + aggregate totals. */
    val weekSummary: MediatorLiveData<WeekSummary> = MediatorLiveData()

    /** Just today's entries, newest first, for the RecyclerView. */
    val todayEntries: MediatorLiveData<List<Entry>> = MediatorLiveData()

    init {
        todayTotals.addSource(repository.entries) { recompute(it) }
        weekSummary.addSource(repository.entries) { recompute(it) }
        todayEntries.addSource(repository.entries) { recompute(it) }
        repository.start()
    }

    private fun recompute(entries: List<Entry>) {
        val today = DateUtils.todayStr()

        val todayList = entries.filter { it.date == today }
        todayEntries.value = todayList

        todayTotals.value = totalsFor(entries, today)

        val days = DateUtils.last7Days()
        val perDay = days.map { d ->
            val dateStr = DateUtils.todayStr(d)
            totalsFor(entries, dateStr)
        }
        weekSummary.value = WeekSummary(
            perDay = perDay,
            totalCalories = perDay.sumOf { it.calories },
            totalMinutes = perDay.sumOf { it.minutes },
            totalSteps = perDay.sumOf { it.steps },
            totalWorkouts = perDay.sumOf { it.count }
        )
    }

    private fun totalsFor(entries: List<Entry>, date: String): DayTotals {
        val list = entries.filter { it.date == date }
        return DayTotals(
            date = date,
            calories = list.sumOf { it.calories },
            minutes = list.sumOf { it.duration },
            steps = list.sumOf { it.steps },
            count = list.size
        )
    }

    fun addEntry(type: String, duration: Int, calories: Int, steps: Int) {
        repository.addEntry(
            Entry(
                date = DateUtils.todayStr(),
                timestamp = System.currentTimeMillis(),
                type = type,
                duration = duration,
                calories = calories,
                steps = steps
            )
        )
    }

    fun deleteEntry(id: String) = repository.deleteEntry(id)

    fun saveGoals(steps: Int, calories: Int, minutes: Int) {
        repository.saveGoals(Goals(steps = steps, calories = calories, minutes = minutes))
    }

    override fun onCleared() {
        super.onCleared()
        repository.stop()
    }
}
