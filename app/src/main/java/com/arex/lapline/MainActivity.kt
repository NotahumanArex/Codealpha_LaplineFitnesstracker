package com.arex.lapline

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arex.lapline.adapter.EntryAdapter
import com.arex.lapline.databinding.ActivityMainBinding
import com.arex.lapline.databinding.ItemBarBinding
import com.arex.lapline.databinding.RowStatBinding
import com.arex.lapline.model.Goals
import com.arex.lapline.model.WeekSummary
import com.arex.lapline.util.DateUtils
import com.arex.lapline.viewmodel.FitnessViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: FitnessViewModel
    private lateinit var entryAdapter: EntryAdapter

    private val activityTypes = listOf(
        "Running", "Walking", "Cycling", "Strength", "Yoga", "Swimming", "Sports", "Other"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[FitnessViewModel::class.java]

        setupEntryList()
        observeViewModel()

        binding.addEntryFab.setOnClickListener { showAddEntryDialog() }
        binding.goalsButton.setOnClickListener { showGoalsDialog(viewModel.goals.value ?: Goals()) }
    }

    private fun setupEntryList() {
        entryAdapter = EntryAdapter(onDelete = { entry -> viewModel.deleteEntry(entry.id) })
        binding.entriesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.entriesRecyclerView.adapter = entryAdapter
    }

    private fun observeViewModel() {
        viewModel.todayEntries.observe(this) { entries ->
            entryAdapter.submitList(entries)
            binding.emptyStateText.visibility = if (entries.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.todayTotals.observe(this) { totals ->
            binding.todayStepsValue.text = "%,d".format(totals.steps)
            binding.todayCaloriesValue.text = totals.calories.toString()
            binding.todayMinutesValue.text = totals.minutes.toString()
        }

        viewModel.weekSummary.observe(this) { summary -> renderWeekChart(summary) }

        viewModel.goals.observe(this) { renderStats(it, viewModel.weekSummary.value) }
    }

    private fun renderWeekChart(summary: WeekSummary) {
        binding.weekChartContainer.removeAllViews()
        val maxCalories = summary.perDay.maxOfOrNull { it.calories }?.coerceAtLeast(1) ?: 1

        summary.perDay.forEach { day ->
            val barBinding = ItemBarBinding.inflate(LayoutInflater.from(this), binding.weekChartContainer, false)
            val heightDp = if (day.calories == 0) 4 else (4 + (day.calories.toFloat() / maxCalories) * 100).toInt()
            val heightPx = (heightDp * resources.displayMetrics.density).toInt()
            barBinding.barFill.layoutParams = barBinding.barFill.layoutParams.apply { height = heightPx }
            barBinding.barDayLabel.text = DateUtils.dayLabel(dateFromIso(day.date))
            binding.weekChartContainer.addView(barBinding.root)
        }

        renderStats(viewModel.goals.value ?: Goals(), summary)
    }

    private fun renderStats(goals: Goals, summary: WeekSummary?) {
        val s = summary ?: return
        binding.statsContainer.removeAllViews()

        val rows = listOf(
            "Total workouts" to s.totalWorkouts.toString(),
            "Total steps" to "%,d".format(s.totalSteps),
            "Total calories" to "${s.totalCalories} kcal",
            "Total minutes" to "${s.totalMinutes} min",
            "Daily step goal" to "%,d".format(goals.steps),
            "Daily calorie goal" to "${goals.calories} kcal"
        )

        rows.forEachIndexed { index, (key, value) ->
            val rowBinding = RowStatBinding.inflate(LayoutInflater.from(this), binding.statsContainer, false)
            rowBinding.statKey.text = key
            rowBinding.statValue.text = value
            if (index == rows.lastIndex) rowBinding.root.setBackgroundResource(0)
            binding.statsContainer.addView(rowBinding.root)
        }
    }

    private fun showAddEntryDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_entry, null)
        val typeSpinner = dialogView.findViewById<Spinner>(R.id.typeSpinner)
        val durationInput = dialogView.findViewById<EditText>(R.id.durationInput)
        val caloriesInput = dialogView.findViewById<EditText>(R.id.caloriesInput)
        val stepsInput = dialogView.findViewById<EditText>(R.id.stepsInput)

        typeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, activityTypes)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_entry)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val type = activityTypes[typeSpinner.selectedItemPosition]
                val duration = durationInput.text.toString().toIntOrNull() ?: 0
                val calories = caloriesInput.text.toString().toIntOrNull() ?: 0
                val steps = stepsInput.text.toString().toIntOrNull() ?: 0
                viewModel.addEntry(type, duration, calories, steps)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showGoalsDialog(current: Goals) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_goals, null)
        val stepsInput = dialogView.findViewById<EditText>(R.id.goalStepsInput)
        val caloriesInput = dialogView.findViewById<EditText>(R.id.goalCaloriesInput)
        val minutesInput = dialogView.findViewById<EditText>(R.id.goalMinutesInput)

        stepsInput.setText(current.steps.toString())
        caloriesInput.setText(current.calories.toString())
        minutesInput.setText(current.minutes.toString())

        AlertDialog.Builder(this)
            .setTitle(R.string.edit_goals)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val steps = stepsInput.text.toString().toIntOrNull() ?: current.steps
                val calories = caloriesInput.text.toString().toIntOrNull() ?: current.calories
                val minutes = minutesInput.text.toString().toIntOrNull() ?: current.minutes
                viewModel.saveGoals(steps, calories, minutes)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Parses a "yyyy-MM-dd" string back into a Date for day-label formatting. */
    private fun dateFromIso(iso: String): java.util.Date {
        return try {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse(iso) ?: java.util.Date()
        } catch (e: Exception) {
            java.util.Date()
        }
    }
}
