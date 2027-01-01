package org.fmm.librosparroquiales.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import org.fmm.librosparroquiales.common.model.Address
import org.fmm.librosparroquiales.common.model.BaptismRequest
import org.fmm.librosparroquiales.common.model.Person
import org.fmm.librosparroquiales.common.util.enums.GenderEnum
import java.time.LocalDate
import java.time.ZoneOffset

private val Navy = Color(0xFF2C3E50)
private val Sidebar = Color(0xFF34495E)
private val Background = Color(0xFFECF0F1)
private val Blue = Color(0xFF3498DB)
private val Green = Color(0xFF2ECC71)
private val Orange = Color(0xFFE67E22)
private val Gray = Color(0xFFBDC3C7)

@Composable
fun MainLayout(controller: MainLayoutController) {
    Column(Modifier.fillMaxSize().background(Background)) {
        Surface(color = Navy, modifier = Modifier.fillMaxWidth()) {
            Text(
                "Gestión de Libros Parroquiales",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 15.dp),
            )
        }
        Row(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.width(220.dp).fillMaxHeight().background(Sidebar).padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NavigationButton("🔎 Buscador / Tablero") { controller.showDashboard() }
                NavigationButton("➕ Nuevo Bautismo") { controller.showNewBaptism() }
                NavigationButton("📄 Certificados", enabled = false) {}
            }
            Column(Modifier.weight(1f).fillMaxHeight().padding(20.dp)) {
                when (controller.screen) {
                    ComposeScreen.DASHBOARD -> DashboardScreen(
                        controller.dashboard,
                        onEdit = controller::showEditBaptism,
                        onCertificate = controller::showCertificate,
                    )
                    ComposeScreen.BAPTISM_FORM -> BaptismFormScreen(controller.baptismForm)
                    ComposeScreen.BAPTISM_CERTIFICATE -> CertificateScreen(controller.certificate) {
                        controller.showDashboard()
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(45.dp).padding(horizontal = 8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Text(text, color = if (enabled) Color.White else Color.LightGray, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun DashboardScreen(
    controller: DashboardController,
    onEdit: (BaptismRequest) -> Unit,
    onCertificate: (BaptismRequest) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxSize()) {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = controller.filter,
                    onValueChange = { controller.filter = it },
                    label = { Text("Buscar por apellidos del bautizado, nombre...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                ActionButton("Buscar", Blue, onClick = controller::search)
                ActionButton(
                    "Modificar",
                    Orange,
                    enabled = controller.selectedRequest != null,
                    onClick = { controller.selectedRequest?.let(onEdit) },
                )
                ActionButton(
                    "Certificate",
                    Orange,
                    enabled = controller.selectedRequest != null,
                    onClick = { controller.selectedRequest?.let(onCertificate) },
                )
            }
        }
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    listOf("Fecha Bautismo", "Bautizado", "Padres", "Libro / Folio / Nº", "Estado").forEachIndexed { index, label ->
                        Text(
                            label,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(listOf(1f, 2f, 2f, 1.2f, 1f)[index]).padding(horizontal = 6.dp),
                        )
                    }
                }
                HorizontalDivider()
                LazyColumn(Modifier.fillMaxSize()) {
                    items(controller.requests) { request ->
                        val selected = request == controller.selectedRequest
                        val interactionSource = remember { MutableInteractionSource() }
                        val isHovered by interactionSource.collectIsHoveredAsState()

                        val rowBackground = when {
                            selected -> Color(0xFFD6EAF8)
                            isHovered -> Color(0xFFEBF5FB)
                            else -> Color.Transparent
                        }

                        Row(
                            Modifier.fillMaxWidth()
                                .hoverable(interactionSource)
                                .background(rowBackground)
                                .pointerInput(request) {
                                    detectTapGestures(
                                        onTap = {
                                            if (request == controller.selectedRequest) {
                                                controller.clear()
                                            } else {
                                                controller.select(request)
                                            }
                                        },
                                        onDoubleTap = {
                                            controller.select(request)
                                            onEdit(request)
                                        },
                                    )
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val textValues = listOf(
                                request.appointment?.toString().orEmpty(),
                                request.baptizingFullName.orEmpty(),
                                request.parentNames.orEmpty(),
                                listOfNotNull(request.book, request.sheet, request.number).joinToString(" / ")
                            )
                            val weights = listOf(1f, 2f, 2f, 1.2f)
                            textValues.forEachIndexed { index, value ->
                                Text(
                                    value,
                                    modifier = Modifier.weight(weights[index]).padding(horizontal = 6.dp),
                                )
                            }
                            Box(
                                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = if (request.isCelebrated) "Celebrado" else "Pendiente",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .background(
                                            color = if (request.isCelebrated) Green else Orange,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = Color(0xFFE5E7E9))
                    }
                }
            }
        }
    }
    controller.error?.let { MessageDialog("Error", it) { controller.dismissMessage() } }
}

@Composable
private fun BaptismFormScreen(controller: BaptismFormController) {
    val selectedPersonRole = remember { mutableStateOf<PersonRole?>(null) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(
                Modifier.fillMaxWidth().padding(15.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("1. Candidato", "2. Padres", "3. Padrinos/Abuelos", "4. Registro")
                    .forEachIndexed { index, text ->
                        Text(
                            text,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(
                                if (controller.currentStep == index + 1) Blue else Gray,
                                RoundedCornerShape(18.dp),
                            ).padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                        if (index != 3) Text("  ─  ", color = Gray)
                    }
            }
        }
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (controller.currentStep) {
                    1 -> CandidateStep(controller)
                    2 -> ParentsStep(controller, selectedPersonRole)
                    3 -> SponsorsStep(controller, selectedPersonRole)
                    4 -> RegistryStep(controller, selectedPersonRole)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = controller::previousStep, enabled = controller.currentStep > 1) {
                Text("Anterior")
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = controller::nextStep,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (controller.currentStep == 4) Orange else Green,
                ),
            ) {
                Text(if (controller.currentStep == 4) "Guardar" else "Siguiente", color = Color.White)
            }
        }
    }

    if (selectedPersonRole.value != null) {
        val role = selectedPersonRole.value!!
        val selector = remember(role) { controller.openPersonPicker(role) }
        PersonSelectorDialog(
            selector,
            onDismiss = { selectedPersonRole.value = null },
            onSelected = {
                controller.choosePerson(role, it)
                selectedPersonRole.value = null
            },
        )
    }
    controller.pendingParent?.let { parent ->
        ParentFormDialog(parent, onDismiss = controller::cancelParentDetails) {
            controller.acceptParentDetails()
        }
    }
    controller.pendingUnification?.let { (source, _) ->
        AlertDialog(
            onDismissRequest = controller::cancelAddressUnification,
            title = { Text("Confirmar Unificación de Domicilio") },
            text = {
                Text(
                    "¿Desea usar la dirección $source para ambos progenitores?\n" +
                        "Esto desvinculará la otra dirección y fijará este domicilio común también para el niño.",
                )
            },
            confirmButton = {
                TextButton(onClick = controller::confirmAddressUnification) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = controller::cancelAddressUnification) { Text("Cancelar") }
            },
        )
    }
    controller.error?.let { MessageDialog("Campos obligatorios", it) { controller.dismissMessage() } }
    controller.notice?.let { MessageDialog("Operación Completada", it) { controller.dismissMessage() } }
}

@Composable
private fun CandidateStep(controller: BaptismFormController) {
    Text("Paso 1: Datos del Candidato al Bautismo", color = Navy, style = MaterialTheme.typography.titleMedium)
    HorizontalDivider()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SECCIÓN CANDIDATO", color = Navy, fontWeight = FontWeight.Bold)
        val date = controller.candidateBirthday.toLocalDateOrNull()
        val adult = Person.isAdultToday(date)
        Text(
            if (adult) "Mayor de edad" else "Menor de edad",
            color = Color.White,
            modifier = Modifier.background(if (adult) Green else Blue, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextInput("Nombre *", controller.candidateName, { controller.candidateName = it }, Modifier.weight(1f))
        TextInput("Primer Apellido *", controller.candidateSurname1, { controller.candidateSurname1 = it }, Modifier.weight(1f))
        TextInput("Segundo Apellido", controller.candidateSurname2, { controller.candidateSurname2 = it }, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        DateInput("Fecha Nacimiento *", controller.candidateBirthday, { controller.candidateBirthday = it }, Modifier.weight(1f))
        TextInput("Lugar de Nacimiento", controller.candidateBirthLocation, { controller.candidateBirthLocation = it }, Modifier.weight(1f))
        GenderChooser("Sexo", controller.candidateGender, Modifier.weight(1f))
    }
    if (Person.isAdultToday(controller.candidateBirthday.toLocalDateOrNull())) {
        AddressShortForm(title = "Dirección del Domicilio Candidato",
            address = controller.candidateAddress,
            onCreateSelector = controller::createController
        ) { controller.setAddress("candidate", it) }
    }
}

@Composable
private fun ParentsStep(controller: BaptismFormController, selectedRole: androidx.compose.runtime.MutableState<PersonRole?>) {
    Text("Paso 2: Datos de los Padres", color = Navy, style = MaterialTheme.typography.titleMedium)
    HorizontalDivider()
    PersonRole.values().filter { it == PersonRole.FATHER || it == PersonRole.MOTHER }.forEach { role ->
        PersonSearcher(
            role,
            controller.selectedPerson(role),
            onOpen = { selectedRole.value = it },
            onPersonSelected = controller::choosePerson,
        )
    }
    TextInput("Filiación / Estado Matrimonial de los Padres", controller.parentsFiliation, { controller.parentsFiliation = it })
    if (controller.commonAddressMode) {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))) {
            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AddressShortForm(title= "Dirección del Domicilio Familiar:",
                    address = controller.commonAddress,
                    onCreateSelector = controller::createController
                ) {
                    controller.setAddress("common", it)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Separar direcciones")
                    OutlinedButton(onClick = controller::separateAddresses) { Text("Padre") }
                    OutlinedButton(onClick = controller::separateAddresses) { Text("Madre") }
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AddressShortForm(title = "Dirección del Padre",
                    address = controller.fatherAddress,
                    onCreateSelector = controller::createController) { controller.setAddress("father", it) }
                OutlinedButton(onClick = {
                    controller.requestAddressUnification("del Padre", controller.fatherAddress)
                }) {
                    Text("Usar esta dirección para todos")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AddressShortForm(title = "Dirección de la Madre",
                    address = controller.motherAddress,
                    onCreateSelector = controller::createController) { controller.setAddress("mother", it) }
                OutlinedButton(onClick = {
                    controller.requestAddressUnification("de la Madre", controller.motherAddress)
                }) {
                    Text("Usar esta dirección para todos")
                }
            }
        }
    }
}

@Composable
private fun SponsorsStep(controller: BaptismFormController, selectedRole: androidx.compose.runtime.MutableState<PersonRole?>) {
    Text("Paso 3: Padrinos y Abuelos", color = Navy, style = MaterialTheme.typography.titleMedium)
    HorizontalDivider()
    Text("Padrinos", color = Navy, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(PersonRole.GODFATHER, PersonRole.GODMOTHER).forEach { role ->
            PersonSearcher(
                role,
                controller.selectedPerson(role),
                Modifier.weight(1f),
                { selectedRole.value = it },
                controller::choosePerson,
            )
        }
    }
    HorizontalDivider()
    Text("Abuelos", color = Navy, fontWeight = FontWeight.Bold)
    listOf(
        PersonRole.FATHER_GRANDFATHER,
        PersonRole.FATHER_GRANDMOTHER,
        PersonRole.MOTHER_GRANDFATHER,
        PersonRole.MOTHER_GRANDMOTHER,
    ).chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { role ->
                PersonSearcher(
                    role,
                    controller.selectedPerson(role),
                    Modifier.weight(1f),
                    { selectedRole.value = it },
                    controller::choosePerson,
                )
            }
        }
    }
}

@Composable
private fun RegistryStep(controller: BaptismFormController, selectedRole: androidx.compose.runtime.MutableState<PersonRole?>) {
    Text("Paso 4: Datos de la Celebración y Registro", color = Navy, style = MaterialTheme.typography.titleMedium)
    HorizontalDivider()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateInput("Fecha de Celebración *", controller.celebrationDate, { controller.celebrationDate = it }, Modifier.weight(1f))
        PersonSearcher(
            PersonRole.CELEBRANT,
            controller.selectedPerson(PersonRole.CELEBRANT),
            Modifier.weight(1f),
            { selectedRole.value = it },
            controller::choosePerson,
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextInput("Libro *", controller.book, { controller.book = it }, Modifier.weight(1f))
        TextInput("Folio *", controller.sheet, { controller.sheet = it }, Modifier.weight(1f))
        TextInput("Número Acta *", controller.number, { controller.number = it }, Modifier.weight(1f))
    }
    TextInput(
        "Observaciones / Notas Marginales Iniciales",
        controller.observations,
        { controller.observations = it },
        minLines = 4,
    )
}

@Composable
private fun CertificateScreen(controller: BaptismCertificateController, onCancel: () -> Unit) {
    val request = controller.request
    Card(
        Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Certificar Certificdo de Bautismo", color = Navy, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider()
            val candidate = request?.candidate
            val person = candidate?.personData
            val birthDate = candidate?.birthday
            val baptismDate = request?.appointment
            val adult = Person.isAdult(birthDate, baptismDate)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("CANDIDATO", color = Navy, fontWeight = FontWeight.Bold)
                Text(
                    if (adult) "Mayor de edad" else "Menor de edad",
                    color = Color.White,
                    modifier = Modifier.background(if (adult) Green else Blue, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 4.dp),
                )
                ReadOnlyValue(
                    "Edad:",
                    if (birthDate != null && !birthDate.isAfter(LocalDate.now())) {
                        Person.calcEdad(birthDate, LocalDate.now()).toString()
                    } else {
                        ""
                    },
                )
                ReadOnlyValue("Edad de Bautismo:", if (birthDate != null && baptismDate != null) Person.calcEdad(birthDate, baptismDate).toString() else "")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReadOnlyValue("Nombre", person?.fullName.orEmpty(), Modifier.weight(1f))
                ReadOnlyValue("Sexo", person?.gender?.description.orEmpty(), Modifier.weight(1f))
            }
            if (!Person.isAdult(birthDate, baptismDate)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyValue("Padre", request?.father?.fullName.orEmpty(), Modifier.weight(1f))
                    ReadOnlyValue("Madre", request?.mother?.fullName.orEmpty(), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyValue("Abuelo (padre)", request?.fatherGrandFather?.fullName.orEmpty(), Modifier.weight(1f))
                    ReadOnlyValue("Abuela (padre)", request?.fatherGrandMother?.fullName.orEmpty(), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadOnlyValue("Abuelo (madre)", request?.motherGrandFather?.fullName.orEmpty(), Modifier.weight(1f))
                    ReadOnlyValue("Abuela (madre)", request?.motherGrandMother?.fullName.orEmpty(), Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReadOnlyValue("Padrino", request?.godFather?.fullName.orEmpty(), Modifier.weight(1f))
                ReadOnlyValue("Madrina", request?.godMother?.fullName.orEmpty(), Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onCancel) { Text("Cancelar") }
                Spacer(Modifier.width(10.dp))
                ActionButton(
                    if (controller.generating) "Generando..." else "Generar",
                    Green,
                    enabled = !controller.generating,
                    onClick = controller::generate,
                )
            }
        }
    }
    controller.error?.let { MessageDialog("Error", it) { controller.dismissMessage() } }
    controller.notice?.let { MessageDialog("Certificado", it) { controller.dismissMessage() } }
}

@Composable
private fun PersonSearcher(
    role: PersonRole,
    selected: Person?,
    modifier: Modifier = Modifier,
    onOpen: (PersonRole) -> Unit,
    onPersonSelected: (PersonRole, Person?) -> Unit,
) {
    val controller = remember(role) {
        PersonSearcherFragmentController(role, onPersonSelected)
    }
    LaunchedEffect(selected) {
        controller.setPerson(selected)
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(role.fieldLabel, fontWeight = FontWeight.Bold, color = Navy)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = controller.selectedPerson?.fullName.orEmpty(),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            FilledTonalIconButton(
                onClick = { onOpen(role) },
                modifier = Modifier.height(38.dp).width(38.dp),
            ) {
                Icon(Icons.Default.Search, contentDescription = "Buscar ${role.fieldLabel}")
            }
            IconButton(
                onClick = controller::clear,
                enabled = selected != null,
                modifier = Modifier.height(38.dp).width(38.dp),
            ) {
                Icon(Icons.Default.Clear, contentDescription = "Limpiar ${role.fieldLabel}")
            }

            /*
            OutlinedButton(onClick = { onOpen(role) }) { Text("Buscar") }
            OutlinedButton(onClick = controller::clear, enabled = selected != null) { Text("Limpiar") }

             */
        }
    }
}

@Composable
private fun PersonSelectorDialog(
    controller: PersonSelectorController,
    onDismiss: () -> Unit,
    onSelected: (Person) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(controller.title) },
        text = {
            Column(Modifier.width(760.dp).height(480.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        controller.filter,
                        { controller.filter = it },
                        label = { Text("Criterio de búsqueda (nombre y apellidos)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    Button(onClick = controller::search) { Text("Buscar") }
                    OutlinedButton(onClick = { controller.createMode = true }) { Text("Nueva persona") }
                }
                if (controller.createMode) {
                    PersonForm(controller.personForm, controller.genderCriteria)
                    TextInput("Lugar de Nacimiento", controller.birthLocation, { controller.birthLocation = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { controller.personForm.clear(); controller.createMode = false }) { Text("Cancelar") }
                        Button(onClick = { onSelected(controller.createPerson()) }) { Text("Crear y seleccionar") }
                    }
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        listOf("Nombre", "Primer Apellido", "Segundo Apellido", "Fecha Nacimiento").forEach {
                            Text(it, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider()
                    LazyColumn(Modifier.weight(1f)) {
                        items(controller.results) { person ->
                            val selected = person == controller.selectedPerson
                            val interactionSource = remember { MutableInteractionSource() }
                            val isHovered by interactionSource.collectIsHoveredAsState()

                            val rowBackground = when {
                                selected -> Color(0XFFD6EAF8)
                                isHovered -> Color(0xFFEBF5FB)
                                else -> Color.Transparent
                            }
                            Row(
                                Modifier.fillMaxWidth()
                                    .hoverable(interactionSource)
                                    .background(rowBackground)
                                    .pointerInput(person) {
                                        detectTapGestures(
                                            onTap = {
                                                if (person == controller.selectedPerson) {
                                                    controller.clear()
                                                } else {
                                                    controller.select(person)
                                                }
                                            },
                                            onDoubleTap = {
                                                controller.select(person)
                                                onSelected(person)
                                            },
                                        )
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(person.name.orEmpty(), Modifier.weight(1f))
                                Text(person.surname1.orEmpty(), Modifier.weight(1f))
                                Text(person.surname2.orEmpty(), Modifier.weight(1f))
                                Text(person.birthday?.toString().orEmpty(), Modifier.weight(1f))
                            }
                            HorizontalDivider(color = Color(0xFFE5E7E9))
                        }
                    }
                    controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { controller.selectedPerson?.let(onSelected) },
                enabled = controller.selectedPerson != null,
            ) { Text("Seleccionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun AddressShortForm(
    title: String,
    address: Address?,
    onCreateSelector: () -> AddressSelectorController,
    onAddressChange: (Address?) -> Unit,
) {
    val controller = remember(title) { AddressShortFragmentController(title, onAddressChange) }
    LaunchedEffect(address) { controller.setAddress(address) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = Navy)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = address?.id?.toString().orEmpty(),
                onValueChange = {},
                label = { Text("ID") },
                readOnly = true,
                modifier = Modifier.width(70.dp),
                singleLine = true,
            )
            OutlinedTextField(
                value = address?.fullAddress1.orEmpty(),
                onValueChange = {},
                label = { Text("Dirección") },
                readOnly = true,
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            OutlinedTextField(
                value = address?.fullAddress2.orEmpty(),
                onValueChange = {},
                label = { Text("Localidad") },
                readOnly = true,
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            FilledTonalIconButton(
                onClick = controller::openPicker,
                modifier = Modifier.height(38.dp).width(38.dp),
            ) {
                Icon(Icons.Default.Search, contentDescription = "Buscar dirección")
            }
            IconButton(
                onClick = controller::clear,
                enabled = address != null,
                modifier = Modifier.height(38.dp).width(38.dp),
            ) {
                Icon(Icons.Default.Clear, contentDescription = "Limpiar dirección")
            }
        }
    }
    if (controller.pickerOpen) {
        val selector = remember { onCreateSelector() }
        /*
        AddressSelectorDialog(controller = selector, onDismiss = { controller.pickerOpen = false }) {
            controller.select(it)
        }

         */
        AddressSelectorDialog(
            controller = selector,
            onDismiss = { controller.pickerOpen = false },
            onSelect = { controller.select(it)})
    }
}

@Composable
private fun AddressSelectorDialog(
    controller: AddressSelectorController,
    onDismiss: () -> Unit,
    onSelect: (Address?) -> Unit,
) {
    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(controller.createMode){
        if (!controller.createMode) {
            searchFocusRequester.requestFocus()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar o Registrar Dirección") },
        text = {
            Column(Modifier.width(780.dp).height(460.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        controller.filter,
                        { controller.filter = it },
                        label = { Text("Filtrar direcciones (calle, número, CP, población...)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(searchFocusRequester)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    (event.key == Key.Enter || event.key == Key.NumPadEnter)
                                ) {
                                    controller.search()
                                    true
                                } else {
                                    false
                                }
                            }
                    )
                    Button(onClick = controller::search) { Text("Buscar") }
                    OutlinedButton(onClick = { controller.createMode = true }) { Text("Nueva dirección") }
                }
                if (controller.createMode) {
                    AddressForm(controller.addressForm)
                    controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        // FMMP -> Aquí
                        TextButton(onClick = {
                            controller.cancelCreate()
                            //controller.error = null
                            //controller.createMode = false
                        }) { Text("Cancelar") }
                        Button(onClick = {
                            controller.createAndSaveAddress()?.let(onSelect)
                        }) { Text("Crear y seleccionar") }
                    }
                } else {
                    val weights = listOf(2f, 0.8f, 0.7f, 0.7f, 1f, 1.4f, 1.2f)
                    Row(Modifier.fillMaxWidth()) {
                        listOf("Calle", "Número", "Piso", "Letra", "Cód. Postal", "Población", "Provincia")
                            .forEachIndexed { index, title ->
                                Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(weights[index]))
                            }
                    }
                    HorizontalDivider()
                    if (controller.results.isEmpty()) {
                        Text("No se encontraron registros.", modifier = Modifier.padding(12.dp), color = Color.Gray)
                    } else {
                        LazyColumn(Modifier.weight(1f)) {
                            items(controller.results) { address ->
                                val selected = address == controller.selectedAddress
                                val interactionSource = remember(address) { MutableInteractionSource() }
                                val isHovered by interactionSource.collectIsHoveredAsState()

                                val rowBackground = when {
                                    selected -> Color(0xFFD6EAF8)
                                    isHovered -> Color(0xFFEBF5FB)
                                    else -> Color.Transparent
                                }

                                Row(
                                    Modifier.fillMaxWidth()
                                        .hoverable(interactionSource)
                                        .background(rowBackground)
                                        .pointerInput(address) {
                                            detectTapGestures(
                                                onTap = {
                                                    if (address == controller.selectedAddress) {
                                                        controller.clearSelection()
                                                    } else {
                                                        controller.select(address)
                                                    }
                                                },
                                                onDoubleTap = {
                                                    controller.select(address)
                                                    onSelect(address)
                                                },
                                            )
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    val values = listOf(
                                        address.streetName.orEmpty(),
                                        address.streetNumber.orEmpty(),
                                        address.floor.orEmpty(),
                                        address.door.orEmpty(),
                                        address.postalCode.orEmpty(),
                                        address.city.orEmpty(),
                                        address.province.orEmpty(),
                                    )
                                    values.forEachIndexed { index, value ->
                                        Text(value, modifier = Modifier.weight(weights[index]))
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFE5E7E9))
                            }
                        }
                    }
                    controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = controller.selectedAddress
                    if (selected != null) onSelect(selected) else controller.requireSelection()
                },
                enabled = !controller.createMode && controller.selectedAddress != null,
            ) { Text("Aceptar selección") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

@Composable
private fun ParentFormDialog(
    controller: ParentFormController,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(controller.title) },
        text = {
            Column(Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Persona vinculada: ${controller.personName}", modifier = Modifier.fillMaxWidth().background(Background).padding(10.dp))
                TextInput("NIF / DNI:", controller.nif, { controller.nif = it })
                TextInput("Lugar Nacimiento:", controller.birthLocation, { controller.birthLocation = it })
            }
        },
        confirmButton = { Button(onClick = onAccept) { Text("Aceptar y Vincular") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun PersonForm(controller: PersonFormFragmentController, genderCriteria: GenderEnum?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextInput("Nombre *", controller.name, { controller.name = it })
        TextInput("Primer Apellido *", controller.surname1, { controller.surname1 = it })
        TextInput("Segundo Apellido", controller.surname2, { controller.surname2 = it })
        DateInput("Fecha Nacimiento *", controller.birthday, { controller.birthday = it })
        GenderChooser("Sexo", controller.gender, enabled = genderCriteria == null)
    }
}

@Composable
private fun AddressForm(controller: AddressFragmentController) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Calle / Avda / Pza *", controller.street, { controller.street = it }, Modifier.weight(2f))
            TextInput("Número *", controller.number, { controller.number = it }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Piso", controller.floor, { controller.floor = it }, Modifier.weight(1f))
            TextInput("Letra / Puerta", controller.door, { controller.door = it }, Modifier.weight(1f))
            TextInput("Cód. Postal *", controller.postalCode, { controller.postalCode = it }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Población *", controller.city, { controller.city = it }, Modifier.weight(1f))
            TextInput("Provincia *", controller.province, { controller.province = it }, Modifier.weight(1f))
            TextInput("País *", controller.country, { controller.country = it }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun GenderChooser(
    label: String,
    controller: GenderFragmentController,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val options: List<Pair<GenderEnum, String>> = listOf(GenderEnum.M to "Varón", GenderEnum.F to "Mujer")

    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = Navy
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().height(38.dp)) {
            options.forEachIndexed { index, (genderOption, text) ->
                SegmentedButton(
                    selected = controller.gender == genderOption,
                    onClick = { controller.select(genderOption) },
                    enabled = enabled,
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    label = { Text(text, fontSize = 13.sp)}
                )
            }
        }
    }
}

@Composable
private fun TextInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        minLines = minLines,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    var showPicker by remember { mutableStateOf(false) }
    val initialDate = value.toLocalDateOrNull()
    val pickerState = key(value) {
        rememberDatePickerState(
            initialSelectedDateMillis = initialDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        )
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text("AAAA-MM-DD") },
            modifier = Modifier.weight(1f),
            singleLine = true,
        )
        OutlinedButton(onClick = { showPicker = true }) { Text("📅") }
    }
    if (showPicker) {
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onValueChange(
                                java.time.Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                    .toString(),
                            )
                        }
                        showPicker = false
                    },
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ReadOnlyValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, fontWeight = FontWeight.Medium)
        OutlinedTextField(value = value, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ActionButton(
    text: String,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = color),
    ) {
        Text(text, color = Color.White)
    }
}

@Composable
private fun MessageDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Aceptar") } },
    )
}

@Composable
internal fun ComposeMasterPasswordScreen(
    firstSetup: Boolean,
    error: String?,
    onSubmit: (CharArray) -> Unit,
    onCancel: () -> Unit,
) {
    var password by remember(firstSetup) { mutableStateOf("") }
    var confirmation by remember(firstSetup) { mutableStateOf("") }
    var validationError by remember(firstSetup) { mutableStateOf<String?>(null) }

    val passwordFocusRequester = remember { FocusRequester() }
    val confirmationFocusRequester = remember { FocusRequester() }

    fun submit() {
        when {
            password.isBlank() -> validationError = "La contraseña no puede estar vacía."
            firstSetup && password != confirmation -> validationError = "Las contraseñas no coinciden"
            else -> {
                val secret = password.toCharArray()
                password = ""
                confirmation = ""
                validationError = null
                onSubmit(secret)
            }
        }
    }

    LaunchedEffect(firstSetup) {
        passwordFocusRequester.requestFocus()
    }
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text(if (firstSetup) "Primera configuración" else "Acceso a la base de datos")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (firstSetup) {
                        "Crea una contraseña maestra para proteger la base de datos."
                    } else {
                        "Introduce la contraseña maestra."
                    },
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        validationError = null
                    },
                    label = { Text("Contraseña maestra") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .focusRequester(passwordFocusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter)
                            ) {
                                if (firstSetup) {
                                    confirmationFocusRequester.requestFocus()
                                } else {
                                    submit()
                                }
                                true
                            } else {
                                false
                            }
                        },
                )
                if (firstSetup) {
                    OutlinedTextField(
                        value = confirmation,
                        onValueChange = {
                            confirmation = it
                            validationError = null
                        },
                        label = { Text("Repite la contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .focusRequester(confirmationFocusRequester)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    (event.key == Key.Enter || event.key == Key.NumPadEnter)
                                ) {
                                    submit()
                                    true
                                } else {
                                    false
                                }
                            }
                    )
                }
                (validationError ?: error)?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        password.isBlank() -> validationError = "La contraseña no puede estar vacía."
                        firstSetup && password != confirmation ->
                            validationError = "Las contraseñas no coinciden."
                        else -> {
                            val secret = password.toCharArray()
                            password = ""
                            confirmation = ""
                            validationError = null
                            onSubmit(secret)
                        }
                    }
                },
            ) {
                Text(if (firstSetup) "Crear" else "Desbloquear")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancelar") }
        },
    )
}

@Composable
internal fun StartupMessage(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun StartupFailure(message: String, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("No se pudo iniciar la aplicación") },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onClose) { Text("Cerrar") } },
    )
}
/**
 * Old Section
 */

@Composable
private fun AddressSelectorDialogOld(
    controller: AddressSelectorController,
    onDismiss: () -> Unit,
    onSelect: (Address?) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar o Registrar Dirección") },
        text = {
            Column(Modifier.width(700.dp).height(430.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        controller.filter,
                        { controller.filter = it },
                        label = { Text("Filtrar direcciones") },
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { controller.createMode = true }) { Text("Nueva dirección") }
                }
                if (controller.createMode) {
                    AddressForm(controller.addressForm)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { controller.createMode = false }) { Text("Cancelar") }
                        Button(onClick = { onSelect(controller.createAndSaveAddress()) }) { Text("Crear y seleccionar") }
                    }
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        listOf("Calle", "Número", "Piso", "Letra", "Cód. Postal", "Población", "Provincia").forEach {
                            Text(it, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider()
                    Text("No se encontraron registros.", modifier = Modifier.padding(12.dp))
                    controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = { TextButton(onClick = controller::requireSelection) { Text("Aceptar selección") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

