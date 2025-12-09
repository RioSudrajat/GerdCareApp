package com.gerdcare.app.fragments

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.cardview.widget.CardView
import com.gerdcare.app.R
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.gerdcare.app.utils.ReminderManager
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var reminderManager: ReminderManager
    private lateinit var tvCurrentTime: TextView
    private lateinit var tvCurrentDate: TextView
    private lateinit var tvNextMealName: TextView
    private lateinit var tvNextMealTime: TextView
    private lateinit var tvNextMealCountdown: TextView
    private lateinit var cardNextMeal: CardView
    private lateinit var cardNoReminder: CardView

    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateTime()
            handler.postDelayed(this, 1000) // Update every second
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        reminderManager = ReminderManager(requireContext())

        initViews(view)
        updateTime()
        updateNextMeal()

        return view
    }

    private fun initViews(view: View) {
        tvCurrentTime = view.findViewById(R.id.tv_current_time)
        tvCurrentDate = view.findViewById(R.id.tv_current_date)
        tvNextMealName = view.findViewById(R.id.tv_next_meal_name)
        tvNextMealTime = view.findViewById(R.id.tv_next_meal_time)
        tvNextMealCountdown = view.findViewById(R.id.tv_next_meal_countdown)
        cardNextMeal = view.findViewById(R.id.card_next_meal)
        cardNoReminder = view.findViewById(R.id.card_no_reminder)

        setupMoodTracker(view)
        setupWaterTracker(view)
    }

    private var currentWater = 0

    private fun setupWaterTracker(view: View) {
        val tvWaterCount = view.findViewById<TextView>(R.id.tv_water_count)
        val btnMinus = view.findViewById<View>(R.id.btn_water_minus)
        val btnPlus = view.findViewById<View>(R.id.btn_water_plus)
        
        lifecycleScope.launch {
            currentWater = reminderManager.getWaterIntake()
            tvWaterCount.text = currentWater.toString()
        }

        btnPlus.setOnClickListener {
            if (currentWater < 20) {
                currentWater++
                updateWater(tvWaterCount, currentWater)
            }
        }

        btnMinus.setOnClickListener {
            if (currentWater > 0) {
                currentWater--
                updateWater(tvWaterCount, currentWater)
            }
        }
    }

    private fun updateWater(tv: TextView, count: Int) {
        tv.text = count.toString()
        lifecycleScope.launch {
            reminderManager.saveWaterIntake(count)
        }
    }

    private fun setupMoodTracker(view: View) {
        val moods = listOf(
            view.findViewById<android.widget.ImageView>(R.id.btn_mood_great) to 1,
            view.findViewById<android.widget.ImageView>(R.id.btn_mood_good) to 2,
            view.findViewById<android.widget.ImageView>(R.id.btn_mood_okay) to 3,
            view.findViewById<android.widget.ImageView>(R.id.btn_mood_bad) to 4,
            view.findViewById<android.widget.ImageView>(R.id.btn_mood_terrible) to 5
        )

        moods.forEach { (view, severity) ->
            view.setOnClickListener {
                lifecycleScope.launch {
                    reminderManager.saveSymptomLog(severity)
                }
                android.widget.Toast.makeText(
                    requireContext(),
                    getString(R.string.symptom_logged),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                
                // Simple animation feedback
                view.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(100)
                    .withEndAction {
                        view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start()
                    }
                    .start()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateTimeRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateTimeRunnable)
    }

    private fun updateTime() {
        val calendar = Calendar.getInstance()

        // Update time
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        tvCurrentTime.text = timeFormat.format(calendar.time)

        // Update date
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
        tvCurrentDate.text = dateFormat.format(calendar.time)

        // Update next meal every minute
        if (calendar.get(Calendar.SECOND) == 0) {
            updateNextMeal()
        }
    }

    private fun updateNextMeal() {
        lifecycleScope.launch {
            val nextReminder = reminderManager.getNextReminder()

            if (nextReminder != null) {
                cardNextMeal.visibility = View.VISIBLE
                cardNoReminder.visibility = View.GONE

                tvNextMealName.text = nextReminder.name
                tvNextMealTime.text = nextReminder.time

                val countdown = reminderManager.getCountdownToNextMeal()
                tvNextMealCountdown.text = "dalam $countdown"
            } else {
                cardNextMeal.visibility = View.GONE
                cardNoReminder.visibility = View.VISIBLE
            }
        }
    }
}