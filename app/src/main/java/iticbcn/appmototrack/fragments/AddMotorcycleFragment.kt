
package iticbcn.appmototrack.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import iticbcn.appmototrack.R
import iticbcn.appmototrack.models.Motorcycle
import iticbcn.appmototrack.utils.MotorcycleStorage
import java.util.UUID

class AddMotorcycleFragment : BottomSheetDialogFragment() {

    private var selectedImageUri: String? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedImageUri = uri.toString()

                view?.findViewById<ImageView>(R.id.imgNewMotorcycle)
                    ?.setImageURI(uri)
            }
        }

    override fun onStart() {
        super.onStart()

        val bottomSheetDialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = bottomSheetDialog.findViewById<android.widget.FrameLayout>(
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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_motorcycle,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = view.findViewById<EditText>(R.id.etMotorcycleName)
        val type = view.findViewById<Spinner>(R.id.spMotorcycleType)
        val image = view.findViewById<ImageView>(R.id.imgNewMotorcycle)

        val types = listOf(
            "Deportiva",
            "Naked",
            "Touring",
            "Scooter",
            "Trail",
            "Custom",
            "Otra"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            types
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        type.adapter = adapter

        view.findViewById<Button>(R.id.btnSelectMotorcycleImage)
            .setOnClickListener {
                imagePicker.launch(arrayOf("image/*"))
            }

        view.findViewById<Button>(R.id.btnSaveNewMotorcycle)
            .setOnClickListener {

                val motorcycleName = name.text.toString().trim()

                if (motorcycleName.isEmpty()) {
                    name.error = "Introduce un nombre"
                    return@setOnClickListener
                }

                val motorcycle = Motorcycle(
                    id = UUID.randomUUID().toString(),
                    name = motorcycleName,
                    type = type.selectedItem.toString(),
                    imageUri = selectedImageUri
                )

                MotorcycleStorage.addMotorcycle(
                    requireContext(),
                    motorcycle
                )

                parentFragmentManager.setFragmentResult(
                    "motorcyclesUpdated",
                    Bundle()
                )

                dismiss()
            }

        view.findViewById<Button>(R.id.btnCancelNewMotorcycle)
            .setOnClickListener {
                dismiss()
            }
    }
}
