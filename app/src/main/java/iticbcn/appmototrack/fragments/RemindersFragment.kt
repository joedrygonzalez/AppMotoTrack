package iticbcn.appmototrack.fragments

import android.graphics.Canvas
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator
import iticbcn.appmototrack.MainActivity
import iticbcn.appmototrack.R
import iticbcn.appmototrack.adapters.RemindersAdapter
import iticbcn.appmototrack.models.Reminder
import iticbcn.appmototrack.utils.RemindersStorage


class RemindersFragment : Fragment() {

    private lateinit var remindersAdapter: RemindersAdapter
    private var remindersList: MutableList<Reminder> = mutableListOf()
    private var etSearch: EditText? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_remainders,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<CardView>(R.id.CV_help)?.setOnClickListener {
            (activity as? MainActivity)?.selectFragment(HelpFragment(), -1)
        }

        view.findViewById<Button>(R.id.btnAddReminder)?.setOnClickListener {
            AddReminderFragment().show(childFragmentManager, "AddReminder")
        }

        val rvReminders = view.findViewById<RecyclerView>(R.id.rvReminders)
        remindersList = RemindersStorage.getAll(requireContext())
        remindersAdapter = RemindersAdapter(remindersList)
        rvReminders?.adapter = remindersAdapter

        // Filtro de búsqueda en tiempo real
        etSearch = view.findViewById(R.id.etSearchReminder)
        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                remindersAdapter.filter(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Swipe right to delete
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && position in 0 until remindersAdapter.itemCount) {
                    val deletedReminder = remindersAdapter.getItem(position)
                    RemindersStorage.delete(requireContext(), deletedReminder.id)
                    remindersAdapter.removeItem(position)

                    Snackbar.make(view, deletedReminder.subject, Snackbar.LENGTH_LONG).show()
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {

                RecyclerViewSwipeDecorator.Builder(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
                    .addBackgroundColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.error_red
                        )
                    )
                    .addActionIcon(R.drawable.ic_delete)
                    .create()
                    .decorate()

                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(rvReminders)

        childFragmentManager.setFragmentResultListener(
            "reminderAdded",
            viewLifecycleOwner
        ) { _, _ ->
            reloadReminders()
        }
    }

    override fun onResume() {
        super.onResume()
        reloadReminders()
    }

    private fun reloadReminders() {
        remindersList = RemindersStorage.getAll(requireContext())
        remindersAdapter.updateData(remindersList)
        etSearch?.text?.toString()?.let { query ->
            if (query.isNotEmpty()) {
                remindersAdapter.filter(query)
            }
        }
    }
}
