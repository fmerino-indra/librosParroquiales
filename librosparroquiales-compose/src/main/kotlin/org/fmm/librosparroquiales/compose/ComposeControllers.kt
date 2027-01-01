package org.fmm.librosparroquiales.compose

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.fmm.librosparroquiales.common.model.Address
import org.fmm.librosparroquiales.common.model.BaptismRequest
import org.fmm.librosparroquiales.common.model.BaptismalCandidate
import org.fmm.librosparroquiales.common.model.Person
import org.fmm.librosparroquiales.common.model.Relative
import org.fmm.librosparroquiales.common.model.baptism.Father
import org.fmm.librosparroquiales.common.model.baptism.GrandFather
import org.fmm.librosparroquiales.common.model.baptism.GrandMother
import org.fmm.librosparroquiales.common.model.baptism.Mother
import org.fmm.librosparroquiales.common.service.AddressService
import org.fmm.librosparroquiales.common.service.BaptismRequestService
import org.fmm.librosparroquiales.common.service.PersonService
import org.fmm.librosparroquiales.common.util.enums.BaptismRelativeEnum
import org.fmm.librosparroquiales.common.util.enums.GenderEnum
import java.awt.Desktop
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException

enum class ComposeScreen {
    DASHBOARD,
    BAPTISM_FORM,
    BAPTISM_CERTIFICATE,
}

enum class PersonRole(val title: String, val fieldLabel: String, val gender: GenderEnum?) {
    FATHER("Buscar Padre", "Datos del Padre", GenderEnum.M),
    MOTHER("Buscar Madre", "Datos de la Madre", GenderEnum.F),
    GODFATHER("Buscar Padrino", "Nombre y apellidos del Padrino", GenderEnum.M),
    GODMOTHER("Buscar Madrina", "Nombre y apellidos de la Madrina", GenderEnum.F),
    FATHER_GRANDFATHER("Buscar Abuelo", "Abuelo paterno", GenderEnum.M),
    FATHER_GRANDMOTHER("Buscar Abuela", "Abuela paterna", GenderEnum.F),
    MOTHER_GRANDFATHER("Buscar Abuelo", "Abuelo materno", GenderEnum.M),
    MOTHER_GRANDMOTHER("Buscar Abuela", "Abuela materna", GenderEnum.F),
    CELEBRANT("Search Celebrant Minister", "Celebrant", GenderEnum.M),
}

class MainLayoutController(
    val dashboard: DashboardController,
    val baptismForm: BaptismFormController,
    val certificate: BaptismCertificateController,
) {
    var screen by mutableStateOf(ComposeScreen.DASHBOARD)
        private set

    fun showDashboard() {
        screen = ComposeScreen.DASHBOARD
    }

    fun showNewBaptism() {
        baptismForm.startNew()
        screen = ComposeScreen.BAPTISM_FORM
    }

    fun showEditBaptism(request: BaptismRequest) {
        baptismForm.load(request)
        screen = ComposeScreen.BAPTISM_FORM
    }

    fun showCertificate(request: BaptismRequest) {
        certificate.load(request)
        screen = ComposeScreen.BAPTISM_CERTIFICATE
    }
}

class DashboardController(private val baptismRequestService: BaptismRequestService) {
    var filter by mutableStateOf("")
    var selectedRequest by mutableStateOf<BaptismRequest?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    val requests = mutableStateListOf<BaptismRequest>()

    init {
        search()
    }

    fun select(request: BaptismRequest?) {
        selectedRequest = request
    }

    fun clear() {
        selectedRequest = null
    }

    fun dismissMessage() {
        error = null
    }

    fun search() {
        try {
            requests.clear()
            requests.addAll(baptismRequestService.getBaptismRequest(filter.trim(), null, null).content)
            selectedRequest = null
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudieron cargar las solicitudes de bautismo."
        }
    }
}

class GenderFragmentController {
    var gender by mutableStateOf<GenderEnum?>(null)

    fun select(value: GenderEnum) {
        gender = value
    }

    fun clear() {
        gender = null
    }
}

class PersonFormFragmentController {
    var name by mutableStateOf("")
    var surname1 by mutableStateOf("")
    var surname2 by mutableStateOf("")
    var birthday by mutableStateOf("")
    val gender = GenderFragmentController()

    fun createPerson(inheritedGender: GenderEnum? = null): Person = Person().apply {
        this.name = this@PersonFormFragmentController.name
        this.surname1 = this@PersonFormFragmentController.surname1
        this.surname2 = this@PersonFormFragmentController.surname2
        this.birthday = this@PersonFormFragmentController.birthday.toLocalDateOrNull()
        this.gender = this@PersonFormFragmentController.gender.gender ?: inheritedGender ?: GenderEnum.N
    }

    fun clear() {
        name = ""
        surname1 = ""
        surname2 = ""
        birthday = ""
        gender.clear()
    }
}

class PersonSelectorController(private val personService: PersonService) {
    var title by mutableStateOf("Buscar Persona")
    var filter by mutableStateOf("")
    var birthLocation by mutableStateOf("")
    var genderCriteria by mutableStateOf<GenderEnum?>(null)
    var selectedPerson by mutableStateOf<Person?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var createMode by mutableStateOf(false)
    val results = mutableStateListOf<Person>()
    val personForm = PersonFormFragmentController()

    fun configure(title: String, criteria: String, gender: GenderEnum?) {
        this.title = title
        filter = criteria
        genderCriteria = gender
        search()
    }

    fun search() {
        try {
            val criteria = filter.trim()
            selectedPerson = null
            results.clear()
//            results.addAll(personService.findPersonByGender(criteria, criteria, criteria, genderCriteria))
            results.addAll(elements = personService.findPersonByCriteria(criteria, genderCriteria))
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudo buscar personas."
        }
    }

    fun select(person: Person) {
        selectedPerson = person
    }

    fun createPerson(): Person {
        val person = personForm.createPerson(genderCriteria)
        selectedPerson = person
        return person
    }
    fun clear() {
        this.selectedPerson = null
    }
}

class PersonSearcherFragmentController(
    val role: PersonRole,
    private val onPersonSelected: (PersonRole, Person?) -> Unit,
) {
    var selectedPerson by mutableStateOf<Person?>(null)
        private set

    fun select(person: Person) {
        selectedPerson = person
        onPersonSelected(role, person)
    }

    fun clear() {
        selectedPerson = null
        onPersonSelected(role, null)
    }

    fun setPerson(person: Person?) {
        selectedPerson = person
    }
}

class AddressFragmentController {
    var street by mutableStateOf("")
    var number by mutableStateOf("")
    var floor by mutableStateOf("")
    var door by mutableStateOf("")
    var postalCode by mutableStateOf("")
    var city by mutableStateOf("")
    var province by mutableStateOf("")
    var country by mutableStateOf("")

    fun createAddress(): Address = Address().apply {
        streetName = this@AddressFragmentController.street.trim()
        streetNumber = this@AddressFragmentController.number.trim()
        floor = this@AddressFragmentController.floor.trim()
        door = this@AddressFragmentController.door.trim()
        postalCode = this@AddressFragmentController.postalCode.trim()
        city = this@AddressFragmentController.city.trim()
        province = this@AddressFragmentController.province.trim()
        country = this@AddressFragmentController.country.trim()
    }

    fun display(address: Address?) {
        street = address?.streetName.orEmpty()
        number = address?.streetNumber.orEmpty()
        floor = address?.floor.orEmpty()
        door = address?.door.orEmpty()
        postalCode = address?.postalCode.orEmpty()
        city = address?.city.orEmpty()
        province = address?.province.orEmpty()
        country = address?.country.orEmpty()
    }
}

class AddressSelectorController(private val addressService: AddressService) {
    var filter by mutableStateOf("")
    var createMode by mutableStateOf(false)

    var selectedAddress by mutableStateOf<Address?>(null)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    val results = mutableStateListOf<Address>()

    val addressForm = AddressFragmentController()

    init {
        search()
    }

    fun search() {
        try {
            selectedAddress = null
            results.clear()
            results.addAll(addressService.findAddressByCriteria(filter.trim()))
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudieron buscar direcciones."
        }
    }

    fun select(address: Address) {
        selectedAddress = address
        error = null
    }

    fun clearSelection() {
        selectedAddress = null
    }

    fun cancelCreate() {
        error = null
        createMode = false
    }
    fun createAndSaveAddress(): Address? {
        if (addressForm.street.isBlank() || addressForm.number.isBlank() ||
            addressForm.postalCode.isBlank() || addressForm.city.isBlank()
        ) {
            error = "Por favor, rellene Calle, Número, Código Postal y Población."
            return null
        }
        return try {
            val saved = addressService.save(addressForm.createAddress())
            selectedAddress = saved
            error = null
            saved
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudo guardar la dirección."
            null
        }
    }

    fun requireSelection() {
        error = "Por favor, seleccione una dirección de la lista o cree una nueva en el panel lateral."
    }
}

class AddressShortFragmentController(
    val panelTitle: String,
    private val onAddressChange: (Address?) -> Unit,
) {
    var selectedAddress by mutableStateOf<Address?>(null)
        private set
    var pickerOpen by mutableStateOf(false)

    fun openPicker() {
        pickerOpen = true
    }

    fun select(address: Address?) {
        if (address == null)
            clear()
        else {
            selectedAddress = address
            pickerOpen = false
            onAddressChange(address)
        }
    }

    fun clear() {
        selectedAddress = null
        onAddressChange(null)
    }

    fun setAddress(address: Address?) {
        selectedAddress = address
    }
}

class ParentFormController(person: Person, role: BaptismRelativeEnum) {
    val title = role.description
    val personName = listOfNotNull(person.name, person.surname1, person.surname2).joinToString(" ")
    var nif by mutableStateOf("")
    var birthLocation by mutableStateOf("")
    var accepted by mutableStateOf(false)
        private set
    val relative: Relative = newRelative(role).apply { personData = person }

    fun accept() {
        relative.nif = nif.trim()
        relative.birthLocation = birthLocation.trim()
        accepted = true
    }

    private fun newRelative(role: BaptismRelativeEnum): Relative = when (role) {
        BaptismRelativeEnum.FATHER -> Father()
        BaptismRelativeEnum.MOTHER -> Mother()
        BaptismRelativeEnum.GRANDFATHER -> GrandFather()
        BaptismRelativeEnum.GRANDMOTHER -> GrandMother()
        else -> throw IllegalArgumentException("Unsupported relative role: $role")
    }
}

class BaptismFormController(
    private val baptismRequestService: BaptismRequestService,
    private val personService: PersonService,
    private val addressService: AddressService
) {
    var request by mutableStateOf(BaptismRequest())
        private set
    var currentStep by mutableStateOf(1)
        private set
    var candidateName by mutableStateOf("")
    var candidateSurname1 by mutableStateOf("")
    var candidateSurname2 by mutableStateOf("")
    var candidateBirthday by mutableStateOf("")
    var candidateBirthLocation by mutableStateOf("")
    val candidateGender = GenderFragmentController()
    var parentsFiliation by mutableStateOf("")
    var celebrationDate by mutableStateOf("")
    var book by mutableStateOf("")
    var sheet by mutableStateOf("")
    var number by mutableStateOf("")
    var observations by mutableStateOf("")
    var commonAddressMode by mutableStateOf(true)
        private set
    var commonAddress by mutableStateOf<Address?>(null)
        private set
    var candidateAddress by mutableStateOf<Address?>(null)
        private set
    var fatherAddress by mutableStateOf<Address?>(null)
        private set
    var motherAddress by mutableStateOf<Address?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var pendingParent by mutableStateOf<ParentFormController?>(null)
        private set
    var pendingUnification by mutableStateOf<Pair<String, Address?>?>(null)
        private set
    private var pendingRole: PersonRole? = null
    private val selectedPeople = mutableMapOf<PersonRole, Person>()

    fun startNew() {
        request = BaptismRequest()
        currentStep = 1
        candidateName = ""
        candidateSurname1 = ""
        candidateSurname2 = ""
        candidateBirthday = ""
        candidateBirthLocation = ""
        candidateGender.clear()
        parentsFiliation = ""
        celebrationDate = ""
        book = ""
        sheet = ""
        number = ""
        observations = ""
        commonAddressMode = true
        commonAddress = null
        candidateAddress = null
        fatherAddress = null
        motherAddress = null
        selectedPeople.clear()
        pendingParent = null
        pendingRole = null
        pendingUnification = null
        error = null
        notice = null
    }

    fun load(selected: BaptismRequest) {
        request = selected
        currentStep = 1
        error = null
        notice = null
        pendingParent = null
        pendingRole = null
        pendingUnification = null
        val candidate = selected.candidate
        val person = candidate?.personData
        candidateName = person?.name.orEmpty()
        candidateSurname1 = person?.surname1.orEmpty()
        candidateSurname2 = person?.surname2.orEmpty()
        candidateBirthday = person?.birthday?.toString().orEmpty()
        candidateBirthLocation = candidate?.birthLocation.orEmpty()
        candidateGender.gender = person?.gender
        celebrationDate = selected.appointment?.toString().orEmpty()
        book = selected.book?.toString().orEmpty()
        sheet = selected.sheet?.toString().orEmpty()
        number = selected.number?.toString().orEmpty()
        commonAddressMode = selected.isCommonAddress
        commonAddress = if (selected.isCommonAddress) selected.father?.address ?: candidate?.address else null
        candidateAddress = if (selected.isCommonAddress) null else candidate?.address
        fatherAddress = selected.father?.address
        motherAddress = selected.mother?.address
        selected.father?.personData?.let { selectedPeople[PersonRole.FATHER] = it }
        selected.mother?.personData?.let { selectedPeople[PersonRole.MOTHER] = it }
        selected.godFather?.let { selectedPeople[PersonRole.GODFATHER] = it }
        selected.godMother?.let { selectedPeople[PersonRole.GODMOTHER] = it }
        selected.fatherGrandFather?.personData?.let { selectedPeople[PersonRole.FATHER_GRANDFATHER] = it }
        selected.fatherGrandMother?.personData?.let { selectedPeople[PersonRole.FATHER_GRANDMOTHER] = it }
        selected.motherGrandFather?.personData?.let { selectedPeople[PersonRole.MOTHER_GRANDFATHER] = it }
        selected.motherGrandMother?.personData?.let { selectedPeople[PersonRole.MOTHER_GRANDMOTHER] = it }
        selected.minister?.let { selectedPeople[PersonRole.CELEBRANT] = it }
    }

    fun selectedPerson(role: PersonRole): Person? = selectedPeople[role]

    fun openPersonPicker(role: PersonRole): PersonSelectorController =
        PersonSelectorController(personService).apply {
            configure(role.title, selectedPeople[role]?.fullName.orEmpty(), role.gender)
        }

    fun choosePerson(role: PersonRole, person: Person?) {
        if (person == null) {
            selectedPeople.remove(role)
            assignPerson(role, null)
            return
        }

        selectedPeople[role] = person
        try {
            when (role) {
                PersonRole.FATHER -> personService.findFatherByPerson(person).orElse(null)?.let {
                    request.father = it
                } ?: requestParentDetails(person, role, BaptismRelativeEnum.FATHER)
                PersonRole.MOTHER -> personService.findMotherByPerson(person).orElse(null)?.let {
                    request.mother = it
                } ?: requestParentDetails(person, role, BaptismRelativeEnum.MOTHER)
                PersonRole.FATHER_GRANDFATHER,
                PersonRole.MOTHER_GRANDFATHER -> personService.findGrandFatherByPerson(person).orElse(null)?.let {
                    if (role == PersonRole.FATHER_GRANDFATHER) request.fatherGrandFather = it
                    else request.motherGrandFather = it
                } ?: requestParentDetails(person, role, BaptismRelativeEnum.GRANDFATHER)
                PersonRole.FATHER_GRANDMOTHER,
                PersonRole.MOTHER_GRANDMOTHER -> personService.findGrandMotherByPerson(person).orElse(null)?.let {
                    if (role == PersonRole.FATHER_GRANDMOTHER) request.fatherGrandMother = it
                    else request.motherGrandMother = it
                } ?: requestParentDetails(person, role, BaptismRelativeEnum.GRANDMOTHER)
                else -> assignPerson(role, person)
            }
        } catch (exception: Exception) {
            selectedPeople.remove(role)
            error = exception.message ?: "No se pudo asociar la persona seleccionada."
        }
    }

    private fun requestParentDetails(person: Person, role: PersonRole, relativeRole: BaptismRelativeEnum) {
        assignPerson(role, null)
        pendingRole = role
        pendingParent = ParentFormController(person, relativeRole)
    }

    fun acceptParentDetails() {
        val parent = pendingParent ?: return
        if (!parent.accepted) parent.accept()
        val role = pendingRole ?: return
        when (role) {
            PersonRole.FATHER -> request.father = parent.relative as Father
            PersonRole.MOTHER -> request.mother = parent.relative as Mother
            PersonRole.FATHER_GRANDFATHER -> request.fatherGrandFather = parent.relative as GrandFather
            PersonRole.MOTHER_GRANDFATHER -> request.motherGrandFather = parent.relative as GrandFather
            PersonRole.FATHER_GRANDMOTHER -> request.fatherGrandMother = parent.relative as GrandMother
            PersonRole.MOTHER_GRANDMOTHER -> request.motherGrandMother = parent.relative as GrandMother
            else -> Unit
        }
        pendingParent = null
        pendingRole = null
    }

    fun cancelParentDetails() {
        pendingParent = null
        pendingRole?.let { selectedPeople.remove(it) }
        pendingRole = null
    }

    private fun assignPerson(role: PersonRole, person: Person?) {
        when (role) {
            PersonRole.FATHER -> request.father = person as? Father
            PersonRole.MOTHER -> request.mother = person as? Mother
            PersonRole.GODFATHER -> request.godFather = person
            PersonRole.GODMOTHER -> request.godMother = person
            PersonRole.FATHER_GRANDFATHER -> request.fatherGrandFather = person as? GrandFather
            PersonRole.MOTHER_GRANDFATHER -> request.motherGrandFather = person as? GrandFather
            PersonRole.FATHER_GRANDMOTHER -> request.fatherGrandMother = person as? GrandMother
            PersonRole.MOTHER_GRANDMOTHER -> request.motherGrandMother = person as? GrandMother
            PersonRole.CELEBRANT -> request.minister = person
        }
    }

    // Antes: openAddressPicker
    fun createController(): AddressSelectorController =
        AddressSelectorController(addressService)

    fun setAddress(kind: String, address: Address?) {
        when (kind) {
            "candidate" -> candidateAddress = address
            "common" -> {
                commonAddress = address
                fatherAddress = address
                motherAddress = address
                request.isCommonAddress = address != null
            }
            "father" -> fatherAddress = address
            "mother" -> motherAddress = address
        }
    }

    fun separateAddresses() {
        commonAddressMode = false
        fatherAddress = commonAddress
        motherAddress = commonAddress
        commonAddress = null
        candidateAddress = null
        request.isCommonAddress = false
    }

    fun unifyAddresses(useAddress: Address?) {
        commonAddressMode = true
        commonAddress = useAddress
        fatherAddress = useAddress
        motherAddress = useAddress
        candidateAddress = null
        request.isCommonAddress = useAddress != null
    }

    fun requestAddressUnification(source: String, address: Address?) {
        pendingUnification = source to address
    }

    fun confirmAddressUnification() {
        pendingUnification?.let { unifyAddresses(it.second) }
        pendingUnification = null
    }

    fun cancelAddressUnification() {
        pendingUnification = null
    }

    fun previousStep() {
        if (currentStep > 1) currentStep--
    }

    fun nextStep() {
        if (currentStep == 1 && (candidateName.isBlank() || candidateSurname1.isBlank() ||
                    candidateBirthday.toLocalDateOrNull() == null)
        ) {
            error = "Por favor, rellene el Nombre, Primer Apellido y Fecha de Nacimiento (AAAA-MM-DD)."
            return
        }
        error = null
        if (currentStep < 4) {
            currentStep++
        } else {
            save()
        }
    }

    fun save() {
        try {
            val candidate = request.candidate ?: BaptismalCandidate()
            request.candidate = candidate
            val person = candidate.personData ?: Person()
            candidate.personData = person
            person.name = candidateName.trim()
            person.surname1 = candidateSurname1.trim()
            person.surname2 = candidateSurname2.trim()
            person.birthday = candidateBirthday.toLocalDateOrNull()
            person.gender = candidateGender.gender ?: GenderEnum.N
            person.married = false
            candidate.birthLocation = candidateBirthLocation.trim()
            candidate.active = true
            candidate.address = if (Person.isAdultToday(person.birthday)) {
                candidateAddress
            } else if (commonAddressMode) {
                commonAddress
            } else {
                fatherAddress
            }
            request.father?.address = fatherAddress
            request.mother?.address = motherAddress
            celebrationDate.toLocalDateOrNull()?.let { request.appointment = it }

            request.isCelebrated = false
            request.isCelebrated = book.isNotBlank() && sheet.isNotBlank() && number.isNotBlank()
                    && celebrationDate.isNotBlank()

            if (book.isNotBlank()) request.book = book.trim().toInt()
            if (sheet.isNotBlank()) request.sheet = sheet.trim().toInt()
            if (number.isNotBlank()) request.number = number.trim().toInt()

            baptismRequestService.baptismRequestCreate(request)
            notice = "El registro del bautismo se ha guardado con éxito en la base de datos."
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudo guardar el registro del bautismo."
        }
    }

    fun dismissMessage() {
        error = null
        notice = null
    }
}

class BaptismCertificateController(
    private val baptismRequestService: BaptismRequestService,
    private val desktopSupported: Boolean,
) {
    var request by mutableStateOf<BaptismRequest?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var generating by mutableStateOf(false)
        private set

    fun load(selected: BaptismRequest) {
        request = selected
        error = null
        notice = null
    }

    fun generate() {
        val selected = request ?: run {
            error = "Selecciona una partida para generar el certificado."
            return
        }
        if (!desktopSupported) {
            error = "La plataforma no permite abrir el PDF generado."
            return
        }
        generating = true
        error = null
        notice = null
        Thread({
            try {
                val parameters = HashMap<String, Any>()
                parameters["ID_PARTIDA"] = selected.id
                    ?: throw IllegalStateException("La partida seleccionada no tiene identificador.")
                parameters["BaptismRequest"] = selected
                val bytes = baptismRequestService.exportToPdf(parameters, selected)
                val pdf = File.createTempFile("certificado_bautismo_${selected.id}_", ".pdf")
                pdf.writeBytes(bytes)
                Desktop.getDesktop().open(pdf)
                notice = "Certificado generado: ${pdf.absolutePath}"
            } catch (exception: Exception) {
                error = exception.message ?: "No se pudo generar el certificado."
            } finally {
                generating = false
            }
        }, "compose-certificate-generation").apply {
            isDaemon = true
            start()
        }
    }

    fun dismissMessage() {
        error = null
        notice = null
    }
}

fun String.toLocalDateOrNull(): LocalDate? =
    try {
        if (isBlank()) null else LocalDate.parse(trim())
    } catch (_: DateTimeParseException) {
        null
    }
