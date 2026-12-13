# Documentació Tècnica d'AppMotoTrack

**AppMotoTrack** és una aplicació nativa Android desenvolupada en Kotlin per al seguiment de manteniments, control de quilometratge, gestió de despeses i recordatoris per a motocicletes.

---

## Flux d'Usuari i Arquitectura del Projecte

El projecte s'organitza en una arquitectura basada en **Activities** per a la fase d'autenticació, **Fragments** per a la navegació del menú principal, i **ViewModels** amb **LiveData** per a la gestió d'estat.

```text
app/src/main/java/iticbcn/appmototrack/
├── IniciActivity.kt              # Splash Screen i botons d'entrada (Login / Registre / Fast Access)
├── LoginActivity.kt              # Formulari d'inici de sessió amb validació visual
├── SignActivity.kt               # Formulari de registre d'usuari
├── MainActivity.kt               # Contenidor principal (FragmentContainerView + BottomMenu)
├── LoginViewModel.kt             # Gestió d'estat i autenticació per a l'inici de sessió
├── SignViewModel.kt              # Gestió d'estat i validació per al registre d'usuaris
├── Validaciones.kt               # Regles de validació de credencials i resultats segellats
├── UsuarioRepository.kt          # Repositori singleton en memòria per a usuaris i sessió activa
├── adapters/
│   ├── RemindersAdapter.kt       # Adaptador + ReminderViewHolder amb filtre i eliminació
│   └── MotorcycleSlideAdapter.kt # Adaptador de ViewPager2 amb SlideViewHolder i AddViewHolder
├── fragments/
│   ├── HomeFragment.kt           # Panell principal amb accés ràpid per CardViews
│   ├── MotorcycleFragment.kt     # Slider de motos, KMs totals, Trips A/B i recordatoris
│   ├── AddMotorcycleFragment.kt  # BottomSheet per afegir una nova motocicleta
│   ├── EditMotorcycleFragment.kt # Edició de KMs, trips i manteniments de la moto
│   ├── RemindersFragment.kt      # Llista interactiva amb cerca en temps real i swipe-to-delete
│   ├── AddReminderFragment.kt    # BottomSheet per crear recordatoris amb Date/TimePicker
│   ├── StatsFragment.kt          # Resum de despeses per categories i períodes
│   ├── AccountFragment.kt        # Perfil d'usuari, canvi d'idioma, tema fosc i tancament de sessió
│   ├── SettingsFragment.kt       # Configuració de l'aplicació
│   └── HelpFragment.kt           # Pantalla d'ajuda i onboarding
├── models/
│   ├── User.kt                   # Data class del model d'usuari
│   ├── Reminder.kt               # Data class del model de recordatoris
│   └── Motorcycle.kt             # Data class del model de motocicleta
└── utils/
    ├── DateUtils.kt              # Object singleton i funcions d'extensió per a dates i text
    ├── RemindersStorage.kt       # Persistència JSON en SharedPreferences per a recordatoris
    └── MotorcycleStorage.kt      # Persistència JSON en SharedPreferences per a motocicletes
```

---

## Gestió d'Estat i Arquitectura ViewModel i LiveData

### 1. Capa de ViewModel i LiveData
L'aplicació implementa el patró MVVM a la fase d'autenticació mitjançant **`AndroidViewModel`** per a `LoginViewModel` i `SignViewModel`. Heretar d'`AndroidViewModel` permet conservar l'estat davant canvis de configuració i accedir al context d'aplicació (`getApplication<Application>()`) per obtenir missatges localitzats des de `strings.xml`.

La comunicació reactiva amb `LoginActivity` i `SignActivity` es fa exposant **`LiveData`** immutable (`estado`) recolzat per un **`MutableLiveData`** privat (`_estado`):
- **`LoginViewModel` i `EstadoLogin`**:
  - `iniciarSesion(email, password)`: comprova que cap camp estigui en blanc (`R.string.ErrIncompleteFields`) i delega l'autenticació a `UsuarioRepository.autenticar(email, password)`.
  - Emet `EstadoLogin.Exitoso(usuario: User)` si les credencials coincideixen o `EstadoLogin.Error(mensaje: String)` si són incorrectes (`R.string.ErrPassEmailIncorrect`).
- **`SignViewModel` i `EstadoSign`**:
  - `sign(user, email, password, confirmPassword)`: executa `validarSign(...)` i tracta el resultat segellat `ResultadoValidacion` (`Exitoso` o `Error` amb `@StringRes`).
  - Comprova la duplicitat amb `UsuarioRepository.exist(email)` (`R.string.ErrEmailExist`); si és vàlid, registra l'usuari amb `UsuarioRepository.sign(User(...))` i emet `EstadoSign.Exitoso(email)`.

### 2. Utilitats de Validació, Repositori i Persistència Local
- **`Validaciones.kt`**: Proporciona la funció pura `validarSign` que retorna `ResultadoValidacion` (amb identificadors de recursos de text `@StringRes`).
- **`UsuarioRepository.kt`**: Repositori singleton en memòria (`mutableMapOf`) per a l'emmagatzematge i autenticació d'usuaris. Manté `currentUserEmail` actualitzat en `sign(...)` i `autenticar(...)`, i exposa `getUser(email)` perquè `AccountFragment` recuperi el nom, correu i inicials de l'usuari actiu.
- **`RemindersStorage.kt` i `MotorcycleStorage.kt`**: Gestionen la persistència local en format JSON dins `SharedPreferences` (`RemindersData` i `MotorcyclesData`), amb càrrega inicial per defecte (`seedDefaults`) i comunicació de canvis entre `BottomSheetDialogFragment` i fragments pare mitjançant `FragmentResultListener` (`"reminderAdded"`, `"motorcyclesUpdated"`, `"motorcycleUpdated"`).
- **`User.kt`, `Reminder.kt` i `Motorcycle.kt`**: Models de dades (`data class`) del domini.

---

## Explicació Detallada de Pantalles i Codi

### 1. Cicle d'Inici i Autenticació
* **`IniciActivity`**:
  - Inicialitza la Splash Screen nativa d'Android (`installSplashScreen()`) mantenint la pantalla de càrrega durant 3 segons (`setKeepOnScreenCondition`).
  - Disposa dels botons `btn_login` i `btn_sign` que inicien les activitats `LoginActivity` i `SignActivity` mitjançant `Intent`.
* **`LoginActivity` i `SignActivity`**:
  - Utilitzen camps d'entrada personalitzats (`custom_input.xml`) amb icones integrades (`custom_email_icon`, `custom_lock_icon`, `custom_eye_icon`, `custom_user_icon`).
  - S'integren amb `LoginViewModel` i `SignViewModel` respectivament mitjançant el delegat `viewModels()` i observen `LiveData` per gestionar respostes d'èxit o error.

### 2. Contenidor Principal i Navegació (`MainActivity`)
* Conté el contenidor de fragments `fragmentContainer` (`FragmentContainerView`) i el menú inferior `BottomMenu` (`LinearLayout`).
* El menú inferior inclou 5 botons (`BtnReminders`, `BtnStats`, `BtnHome`, `BtnMotos`, `BtnAccount`) amb els seus respectius `TextView` i icones superiors (`drawableTopCompat`).
* La funció `selectFragment(fragment, selectedIndex)` s'encarrega d'executar el reemplaçament de fragments en `supportFragmentManager` i d'actualitzar l'estat seleccionat (`buttons[i].isSelected`) per aplicar els colors d'estat (`custom_input_main.xml` i `custom_bottom_menu_color.xml`).

### 3. Pantalles Principals (Fragments)

#### `HomeFragment`
* Mostra una imatge de capçalera `MotoSlideImg` (`foto_fondo.jpg` optimitzada a 1200x800 px) amb la cantonada inferior arrodonida (`@style/FondoRedondeado`).
* Inclou el botó d'ajuda `CV_help` (`@id/IconMenuHelp`) que permet navegar directament cap a `HelpFragment`.
* Inclou 4 targetes principals (`CardView`):
  - `CV_StatsMainMenu` ➔ Navega a `StatsFragment` (Estadístiques).
  - `CV_RemainderMainMenu` ➔ Navega a `RemindersFragment` (Recordatoris).
  - `CV_SettingsMainMenu` ➔ Navega a `SettingsFragment` (Configuració).
  - `CV_MotorcycleMainMenu` ➔ Navega a `MotorcycleFragment` (Moto).

#### `MotorcycleFragment`
* **Slider de Motos (`ViewPager2`)**: Utilitza `MotoSlideImg` amb `MotorcycleSlideAdapter` per mostrar les motocicletes guardades a `MotorcycleStorage` i una targeta final per afegir-ne una de nova mitjançant `AddMotorcycleFragment` (`R.array.type_array` traduït a EN/ES/CA).
* **Control de KM i Trips**: Targetes `CV_KmMotorcycle` (KM totals) i `CV_TripMotorcycle` (parcials `TripAMotorcycle` i `TripBMotorcycle`).
* **Informació de Canvis**: Targeta `CV_MotorcycleInfo` amb el control de canvis d'oli (`CV_MotorcycleInfoOil`), líquid de fre darrere (`CV_MotorcycleInfoBrakeFluidRear`) i líquid de fre davant (`CV_MotorcycleInfoBrakeFluidFront`).
* **Recordatoris integrats**: Utilitza un `RecyclerView` (`@id/rvMotorcycleReminders`) connectat a `RemindersAdapter` amb les dades de `RemindersStorage.getAll(requireContext())`.
* **Accions**: Botons `CV_help` (obrir ajuda) i `CV_edit` (obrir `EditMotorcycleFragment`).

#### `RemindersFragment`
* Mostra la llista completa de recordatoris utilitzant un `RecyclerView` (`@id/rvReminders`) configurat amb `LinearLayoutManager` i `RemindersAdapter`.
* **Cerca en temps real**: `etSearchReminder` utilitza un `TextWatcher` que crida `remindersAdapter.filter(...)` per filtrar per assumpte, motocicleta o descripció.
* **Afegir i eliminar**: El botó `btnAddReminder` obre `AddReminderFragment` (`BottomSheetDialogFragment`) i escolta el resultat `"reminderAdded"`. A més, integra `ItemTouchHelper` (lliscar a la dreta) per eliminar registres a `RemindersStorage` i `RemindersAdapter`, mostrant un `Snackbar`.
* Utilitza la plantilla visual `item_reminder.xml` amb `ic_calendar_add_on`, assumpte, motocicleta, descripció opcional i data/hora.

#### `AccountFragment`
* Mostra nom, correu i inicials de l'usuari recuperats amb `UsuarioRepository.currentUserEmail` i `UsuarioRepository.getUser(...)`.
* Permet canviar el tema clar/fosc (`switchTheme` amb `AppCompatDelegate.setDefaultNightMode`), l'idioma (`language_spinner` amb `R.array.language_array` i `AppCompatDelegate.setApplicationLocales`), accedir a `SettingsFragment` (`layoutSettings`) i tancar sessió (`btnLogout`).

#### `StatsFragment`
* Selector de període per mes i any (`CV_Month`, `CV_Year`).
* Targeta de resum (`cvSummary`) amb el total acumulat (`tvTotalSpentValue`) i la despesa del període seleccionat (`tvMonthlySpentValue`).
* Desglossament per categories mitjançant targetes `CardView`: Combustible (`cvCatFuel`), Manteniment (`cvCatMaintenance`), Assegurança (`cvCatInsurance`), Reparatge (`cvCatRepairs`), Pneumàtics (`cvCatTires`), Oli (`cvCatOil`), Recordatoris (`cvCatReminders`) i General (`cvCatGeneral`).

#### `SettingsFragment`
* Capçalera amb botó enrere `btnBack` (`ic_arrow_back`). En prémer el botó enrere o accions de tancament, s'executa `showLogoutDialog()`, que mostra un diàleg de confirmació `AlertDialog` (`AlertDialog.Builder`) per tancar la sessió i tornar a `IniciActivity`.
* Inclou interruptors de configuració (`switchReviews`) i informació de la versió de l'aplicació.

#### `HelpFragment`
* Secció d'ajuda i onboarding amb la imatge `cvHelpImage`, el títol `tvHelpTitle` i la descripció `tvHelpDescription`.
* Disposa d'un indicador de pàgines (`layoutDotsIndicator`) i els botons `btnSkip` i `btnNext` per tornar al menú principal.

---

## Models de Dades, Adaptadors i ViewHolders

* **`Reminder` (`data class`)**:
  ```kotlin
  data class Reminder(
      val id: String = System.currentTimeMillis().toString(),
      val subject: String,
      val description: String = "",
      val date: String = "",
      val time: String = "",
      val motorcycle: String = "",
      val category: String = "General"
  ) {
      val title: String get() = subject
  }
  ```
* **`Motorcycle` (`data class`)**:
  ```kotlin
  data class Motorcycle(
      val id: String,
      val name: String,
      val type: String,
      val imageUri: String? = null,
      val totalKm: String = "",
      val tripA: String = "",
      val tripB: String = "",
      val oilKm: String = "",
      val rearBrakeKm: String = "",
      val frontBrakeKm: String = ""
  )
  ```
* **`User` (`data class`)**:
  ```kotlin
  data class User(
      val user: String,
      val email: String,
      val password: String
  )
  ```

### `RemindersAdapter` i `ReminderViewHolder` (`RecyclerView.Adapter`)
* **Gestió de llistes i filtre**: Manté internament `allItems: MutableList<Reminder>` (llista completa) i `displayedItems: MutableList<Reminder>` (elements visibles), juntament amb `currentQuery: String` per conservar el filtre actiu en recarregar dades.
* **`ReminderViewHolder` (`RecyclerView.ViewHolder`)**: Enllaça els components de `item_reminder.xml`: `tvSubject` (`tvReminderSubject`), `tvMotorcycle` (`tvReminderMotorcycle`), `tvDescription` (`tvReminderDescription`), `tvDateTime` (`tvReminderDateTime`) i `tvReminderText` (camp de compatibilitat).
* **`onBindViewHolder`**:
  - Aplica `toCapitalized()` sobre `subject` (amb fallback a `title`).
  - Mostra o amaga (`View.VISIBLE` / `View.GONE`) `tvMotorcycle` i `tvDescription` segons si tenen contingut.
  - Construeix `dateTimeText` combinant `date` i `time` (`"dd/MM/yyyy - HH:mm"` si tots dos hi són).
* **Mètodes públics rellevants**:
  - `getItem(position: Int)`: retorna el `Reminder` a la posició visible (usat per `ItemTouchHelper`).
  - `removeItem(position: Int)`: elimina l'element de `displayedItems` i `allItems` i notifica amb `notifyItemRemoved(position)`.
  - `updateData(newItems: List<Reminder>)`: substitueix `allItems` i reaplica `filter(currentQuery)`.
  - `filter(query: String)`: filtra insensiblement a majúscules/minúscules per `subject`, `motorcycle` o `description` i refresca amb `notifyDataSetChanged()`.

### `MotorcycleSlideAdapter`, `SlideViewHolder` i `AddViewHolder` (`RecyclerView.Adapter`)
* **Múltiples tipus de vista (`ViewPager2`)**: Implementa `getItemViewType(position)` diferenciant entre `TYPE_MOTORCYCLE (0)` i `TYPE_ADD (1)`, amb `getItemCount() = motorcycles.size + 1` per incloure sempre una darrera diapositiva d'addició.
* **`SlideViewHolder` (`RecyclerView.ViewHolder`)**: Enllaça `image` (`imgMotorcycleSlide`) i `name` (`tvMotorcycleName`) de `item_motorcycle_slide.xml`. En `onBindViewHolder`, carrega `motorcycle.imageUri` si existeix o fa servir `R.drawable.r1_sample_img` per defecte.
* **`AddViewHolder` (`RecyclerView.ViewHolder`)**: Enllaça `btnAdd: ImageButton` (`R.id.btnAddMotorcycle` de `item_motorcycle_add.xml`) i connecta el seu `setOnClickListener` al callback `onAddClick: () -> Unit` per obrir `AddMotorcycleFragment`.

* **`DateUtils` (`object`)**:
  - Singleton amb la constant `DEFAULT_DATE_FORMAT = "dd/MM/yyyy"` i funcions d'extensió (`String.toCapitalized()`, `Date.toFormattedString()`).

---

## Paleta de Colors i Estils

* **Colors Principals**:
  - Groc primari: `@color/yellow_primary` (`#FACC15`)
  - Blau primari: `@color/blue_primary` (`#2563EB`)
  - Fons clar: `@color/background_light` (`#F3F4F6`)
  - Fons fosc: `@color/background_dark` (`#111827`)
  - Superfície clara: `@color/surface_white` (`#FFFFFF`)
  - Superfície fosca: `@color/surface_dark` (`#1F2937`)

---
