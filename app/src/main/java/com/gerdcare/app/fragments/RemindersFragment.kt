package com.gerdcare.app.fragments

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.adapters.ReminderAdapter
import com.gerdcare.app.models.Reminder
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.gerdcare.app.utils.ReminderManager

import java.util.*

class RemindersFragment : Fragment() {

    private lateinit var reminderManager: ReminderManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ReminderAdapter
    private lateinit var fabAdd: Button
    private lateinit var emptyView: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_reminders, container, false)

        reminderManager = ReminderManager(requireContext())

        initViews(view)
        setupRecyclerView()
        loadReminders()

        return view
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recycler_view_reminders)
        fabAdd = view.findViewById(R.id.fab_add_reminder)
        emptyView = view.findViewById(R.id.empty_view)

        fabAdd.setOnClickListener {
            showAddReminderDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = ReminderAdapter(
            onToggle = { reminder ->
                 lifecycleScope.launch {
                    reminderManager.toggleReminderEnabled(reminder.id)
                    loadReminders()
                 }
            },
            onDelete = { reminder ->
                 lifecycleScope.launch {
                    reminderManager.deleteReminder(reminder.id)
                    loadReminders()
                 }
            },
            onItemClick = { reminder ->
                showAddReminderDialog(reminder)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun loadReminders() {
        lifecycleScope.launch {
            val reminders = reminderManager.getReminders() // Suspend function
            adapter.submitList(reminders)

            if (reminders.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyView.visibility = View.GONE
            }
        }
    }

    private fun showAddReminderDialog(reminderToEdit: Reminder? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reminder, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_reminder_name)
        val tvTime = dialogView.findViewById<TextView>(R.id.tv_reminder_time)
        val btnSelectTime = dialogView.findViewById<Button>(R.id.btn_select_time)

        // Default or Existing Data
        val calendar = Calendar.getInstance()
        var currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        var currentMinute = calendar.get(Calendar.MINUTE)

        if (reminderToEdit != null) {
            etName.setText(reminderToEdit.name)
            val parts = reminderToEdit.time.split(":")
            if (parts.size == 2) {
                currentHour = parts[0].toInt()
                currentMinute = parts[1].toInt()
            }
        }

        // Store selected time
        var selectedTime = String.format("%02d:%02d", currentHour, currentMinute)
        tvTime.text = selectedTime

        btnSelectTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                R.style.MyTimePickerTheme, 
                { _, hourOfDay, minuteOfHour ->
                    currentHour = hourOfDay
                    currentMinute = minuteOfHour
                    selectedTime = String.format("%02d:%02d", hourOfDay, minuteOfHour)
                    tvTime.text = selectedTime
                },
                currentHour,
                currentMinute,
                true
            ).show()
        }

        val title = if (reminderToEdit != null) "Ubah Pengingat" else "Tambah Pengingat"
        val positiveBtn = if (reminderToEdit != null) "Simpan" else "Tambah"

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton(positiveBtn) { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isNotEmpty()) {
                    lifecycleScope.launch {
                        if (reminderToEdit != null) {
                            // Update existing
                            val updatedReminder = reminderToEdit.copy(
                                name = name,
                                time = selectedTime
                            )
                            reminderManager.updateReminder(updatedReminder)
                        } else {
                            // Add new
                            val reminder = Reminder(
                                id = System.currentTimeMillis().toString(),
                                name = name,
                                time = selectedTime,
                                enabled = true
                            )
                            reminderManager.addReminder(reminder)
                        }
                        loadReminders()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Nama pengingat tidak boleh kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}