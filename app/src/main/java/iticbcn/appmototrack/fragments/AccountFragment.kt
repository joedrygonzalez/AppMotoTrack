package iticbcn.appmototrack.fragments

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import iticbcn.appmototrack.IniciActivity
import iticbcn.appmototrack.MainActivity
import iticbcn.appmototrack.R
import iticbcn.appmototrack.UsuarioRepository

class AccountFragment : Fragment() {
    private var isInitialSelection = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_account,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Cargar datos del usuario actual desde el repositorio
        val currentUserEmail = UsuarioRepository.currentUserEmail
        val currentUser = currentUserEmail?.let { UsuarioRepository.getUser(it) }

        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val tvUserEmail = view.findViewById<TextView>(R.id.tvUserEmail)
        val tvIniciales = view.findViewById<TextView>(R.id.tvIniciales)

        if (currentUser != null) {
            tvUserName?.text = currentUser.user
            tvUserEmail?.text = currentUser.email

            val iniciales = currentUser.user.split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.take(1).uppercase() }
            tvIniciales?.text = if (iniciales.isNotEmpty()) iniciales else currentUser.user.take(2).uppercase()
        }

        val switchTheme = view.findViewById<SwitchCompat>(R.id.switchTheme)

        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        switchTheme?.isChecked = currentNightMode == Configuration.UI_MODE_NIGHT_YES

        switchTheme?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        view.findViewById<View>(R.id.layoutSettings)?.setOnClickListener {
            (activity as? MainActivity)?.selectFragment(SettingsFragment(), -1)
        }

        view.findViewById<Button>(R.id.btnLogout)?.setOnClickListener {
            val intent = Intent(requireContext(), IniciActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Configuración del Spinner de Idiomas
        val spinner = view.findViewById<Spinner>(R.id.language_spinner)
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.language_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }

        // Sincronizar selección actual
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (!currentLocales.isEmpty) {
            when (currentLocales.get(0)?.language) {
                "en" -> spinner.setSelection(0)
                "ca" -> spinner.setSelection(1)
                "es" -> spinner.setSelection(2)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (isInitialSelection) {
                    isInitialSelection = false
                    return
                }
                val tag = when (position) {
                    0 -> "en"
                    1 -> "ca"
                    2 -> "es"
                    else -> "en"
                }
                val currentTag = AppCompatDelegate.getApplicationLocales().get(0)?.language
                if (currentTag != tag) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }
}
