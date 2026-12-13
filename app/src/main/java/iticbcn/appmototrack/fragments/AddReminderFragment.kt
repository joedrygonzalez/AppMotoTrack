package iticbcn.appmototrack.fragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import iticbcn.appmototrack.R
import iticbcn.appmototrack.models.Reminder
import iticbcn.appmototrack.utils.RemindersStorage
import java.util.Calendar
import java.util.Locale

class AddReminderFragment : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_add_reminder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSubject = view.findViewById<EditText>(R.id.etReminderSubject)
        val etDescription = view.findViewById<EditText>(R.id.etReminderDescription)
        val etDate = view.findViewById<EditText>(R.id.etReminderDate)
        val etTime = view.findViewById<EditText>(R.id.etReminderTime)
        val etMotorcycle = view.findViewById<EditText>(R.id.etReminderMotorcycle)
        val btnSave = view.findViewById<Button>(R.id.btnSaveReminder)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelReminder)

        val calendar = Calendar.getInstance()

        etDate.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                etDate.setText(formattedDate)
            }, year, month, day).show()
        }

        etTime.setOnClickListener {
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
                val formattedTime = String.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    selectedHour,
                    selectedMinute
                )
                etTime.setText(formattedTime)
            }, hour, minute, true).show()
        }

        btnSave.setOnClickListener {
            val subject = etSubject.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val date = etDate.text.toString().trim()
            val time = etTime.text.toString().trim()
            val motorcycle = etMotorcycle.text.toString().trim()

            if (subject.isEmpty()) {
                etSubject.error = getString(R.string.field_required)
                return@setOnClickListener
            }

            if (date.isEmpty()) {
                etDate.error = getString(R.string.field_required)
                return@setOnClickListener
            }

            if (motorcycle.isEmpty()) {
                etMotorcycle.error = getString(R.string.field_required)
                return@setOnClickListener
            }

            val newReminder = Reminder(
                id = System.currentTimeMillis().toString(),
                subject = subject,
                description = description,
                date = date,
                time = time,
                motorcycle = motorcycle
            )

            RemindersStorage.add(requireContext(), newReminder)

            parentFragmentManager.setFragmentResult("reminderAdded", Bundle())
            dismiss()
        }

        btnCancel.setOnClickListener {
            dismiss()
        }
    }
}
