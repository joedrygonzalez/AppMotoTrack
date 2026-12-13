package iticbcn.appmototrack.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import iticbcn.appmototrack.R
import iticbcn.appmototrack.models.Reminder
import iticbcn.appmototrack.utils.toCapitalized
import java.util.Locale

/**
 * Adapter i ViewHolder per al RecyclerView de recordatoris.
 */
class RemindersAdapter(initialItems: List<Reminder>) :
    RecyclerView.Adapter<RemindersAdapter.ReminderViewHolder>() {

    private val allItems: MutableList<Reminder> = initialItems.toMutableList()
    private val displayedItems: MutableList<Reminder> = initialItems.toMutableList()
    private var currentQuery: String = ""

    class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvReminderSubject)
        val tvMotorcycle: TextView = view.findViewById(R.id.tvReminderMotorcycle)
        val tvDescription: TextView = view.findViewById(R.id.tvReminderDescription)
        val tvDateTime: TextView = view.findViewById(R.id.tvReminderDateTime)
        val tvReminderText: TextView? = view.findViewById(R.id.tvReminderText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = displayedItems[position]
        val subject = reminder.subject.ifBlank { reminder.title }.toCapitalized()

        holder.tvSubject.text = subject

        if (reminder.motorcycle.isNotBlank()) {
            holder.tvMotorcycle.visibility = View.VISIBLE
            holder.tvMotorcycle.text = reminder.motorcycle
        } else {
            holder.tvMotorcycle.visibility = View.GONE
        }

        if (reminder.description.isNotBlank()) {
            holder.tvDescription.visibility = View.VISIBLE
            holder.tvDescription.text = reminder.description
        } else {
            holder.tvDescription.visibility = View.GONE
        }

        val dateTimeText = buildString {
            if (reminder.date.isNotBlank()) {
                append(reminder.date)
            }
            if (reminder.time.isNotBlank()) {
                if (isNotEmpty()) append(" - ")
                append(reminder.time)
            }
        }
        holder.tvDateTime.text = dateTimeText

        // Compatibility fallback
        holder.tvReminderText?.text = "$subject - $dateTimeText"
    }

    override fun getItemCount(): Int = displayedItems.size

    fun getItem(position: Int): Reminder = displayedItems[position]

    fun removeItem(position: Int) {
        if (position in 0 until displayedItems.size) {
            val itemToRemove = displayedItems[position]
            displayedItems.removeAt(position)
            allItems.removeAll { it.id == itemToRemove.id }
            notifyItemRemoved(position)
        }
    }

    fun updateData(newItems: List<Reminder>) {
        allItems.clear()
        allItems.addAll(newItems)
        filter(currentQuery)
    }

    fun filter(query: String) {
        currentQuery = query
        displayedItems.clear()
        if (query.isBlank()) {
            displayedItems.addAll(allItems)
        } else {
            val lowerQuery = query.lowercase(Locale.getDefault())
            displayedItems.addAll(
                allItems.filter { reminder ->
                    reminder.subject.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                            reminder.motorcycle.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                            reminder.description.lowercase(Locale.getDefault()).contains(lowerQuery)
                }
            )
        }
        notifyDataSetChanged()
    }
}
