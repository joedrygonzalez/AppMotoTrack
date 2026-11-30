
package iticbcn.appmototrack.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import iticbcn.appmototrack.R
import iticbcn.appmototrack.MainActivity
import iticbcn.appmototrack.fragments.MotorcycleFragment
import android.view.WindowManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetBehavior
import android.widget.FrameLayout


class EditMotorcycleFragment : BottomSheetDialogFragment() {

    override fun onStart() {

        super.onStart()
        android.util.Log.d("EDIT_MENU", "onStart ejecutado")
        val bottomSheetDialog = dialog as? BottomSheetDialog ?: return

        val bottomSheet = bottomSheetDialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        ) ?: return

        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        bottomSheet.requestLayout()

        BottomSheetBehavior.from(bottomSheet).apply {
            isFitToContents = true
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }

        bottomSheetDialog.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
    }

    private val preferences by lazy {
        requireContext().getSharedPreferences(
            "MotorcycleData",
            android.content.Context.MODE_PRIVATE
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        android.util.Log.d("EDIT_MENU", "onViewCreated ejecutado")
        return inflater.inflate(
            R.layout.fragment_edit_motorcycle,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val totalKm = view.findViewById<EditText>(R.id.etTotalKm)
        val tripA = view.findViewById<EditText>(R.id.etTripA)
        val tripB = view.findViewById<EditText>(R.id.etTripB)
        val oilKm = view.findViewById<EditText>(R.id.etOilKm)
        val rearBrakeKm = view.findViewById<EditText>(R.id.etRearBrakeKm)
        val frontBrakeKm = view.findViewById<EditText>(R.id.etFrontBrakeKm)

        // Cargar datos guardados
        totalKm.setText(preferences.getString("totalKm", ""))
        tripA.setText(preferences.getString("tripA", ""))
        tripB.setText(preferences.getString("tripB", ""))
        oilKm.setText(preferences.getString("oilKm", ""))
        rearBrakeKm.setText(preferences.getString("rearBrakeKm", ""))
        frontBrakeKm.setText(preferences.getString("frontBrakeKm", ""))

        // Guardar datos
        view.findViewById<Button>(R.id.btnSaveMotorcycle)
            .setOnClickListener {

                preferences.edit().apply {
                    putString("totalKm", totalKm.text.toString())
                    putString("tripA", tripA.text.toString())
                    putString("tripB", tripB.text.toString())
                    putString("oilKm", oilKm.text.toString())
                    putString("rearBrakeKm", rearBrakeKm.text.toString())
                    putString("frontBrakeKm", frontBrakeKm.text.toString())
                    apply()
                }

                parentFragmentManager.setFragmentResult(
                    "motorcycleUpdated",
                    Bundle()
                )

                dismiss()
            }

        // Cancelar
        view.findViewById<Button>(R.id.btnCancelMotorcycle)
            .setOnClickListener {
                android.util.Log.d("EDIT_MENU", "Pulsado cancelar")
                dismiss()
            }
    }
}