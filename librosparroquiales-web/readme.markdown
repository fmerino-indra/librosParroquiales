A continuación incluyo **todos los métodos `@Test` que se han generado** en esta conversación: **95 métodos en 14 clases**. “Integración” indica que el test carga el FXML y prueba el controlador con controles JavaFX reales; los servicios, cuando se usan, son dobles. “Unitario” corresponde a pruebas de lógica aislada.

## Clase: `RelativeFactoryTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `createsFatherForFatherRole` | Unitario | `RelativeFactory.newRelative` | Comprueba que el rol `FATHER` crea un `Father`. |
| `createsMotherForMotherRole` | Unitario | `RelativeFactory.newRelative` | Comprueba que el rol `MOTHER` crea una `Mother`. |
| `createsGrandfatherForGrandfatherRole` | Unitario | `RelativeFactory.newRelative` | Comprueba que el rol `GRANDFATHER` crea un `GrandFather`. |
| `createsGrandmotherForGrandmotherRole` | Unitario | `RelativeFactory.newRelative` | Comprueba que el rol `GRANDMOTHER` crea una `GrandMother`. |
| `returnsDescriptionForRole` | Unitario | `RelativeFactory.getFormTextLabel` | Comprueba que devuelve la descripción asociada al rol. |
| `rejectsUnsupportedRole` | Unitario | `RelativeFactory.newRelative` | Comprueba que rechaza un rol nulo. |

## Clase: `GenderFragmentControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `returnsMaleWhenMaleOptionIsSelected` | Integración (FXML + controlador) | Control de selección de sexo | Comprueba que seleccionar masculino devuelve `M`. |
| `returnsFemaleWhenFemaleOptionIsSelected` | Integración (FXML + controlador) | Control de selección de sexo | Comprueba que seleccionar femenino devuelve `F`. |
| `returnsNoGenderWhenNoOptionIsSelected` | Integración (FXML + controlador) | Control de selección de sexo | Comprueba que sin selección devuelve `N`. |
| `setsAndClearsSelectedSex` | Integración (FXML + controlador) | Selección y limpieza del sexo | Comprueba que se puede seleccionar y limpiar la opción elegida. |

## Clase: `PersonFormFragmentControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `clearsPersonFieldsAndSex` | Integración (FXML + controlador) | Formulario de persona | Comprueba que limpiar el formulario elimina los campos y el sexo. |
| `loadsSelectedPersonIntoFields` | Integración (FXML + controlador) | Formulario de persona | Comprueba que una persona seleccionada se refleja en los controles. |
| `createsPersonWhenNameSurnameBirthDateAndSexAreProvided` | Integración (FXML + controlador) | Alta rápida de persona | Comprueba la creación con los cuatro datos requeridos acordados. |
| `doesNotCreatePersonWhenNameIsMissing` | Integración (FXML + controlador) | Validación del alta rápida | Pretende comprobar que no se crea la persona sin nombre; está `@Disabled`. |
| `doesNotCreatePersonWhenFirstSurnameIsMissing` | Integración (FXML + controlador) | Validación del alta rápida | Pretende comprobar que no se crea sin primer apellido; está `@Disabled`. |
| `doesNotCreatePersonWhenBirthDateIsMissing` | Integración (FXML + controlador) | Validación del alta rápida | Pretende comprobar que no se crea sin fecha de nacimiento; está `@Disabled`. |
| `doesNotCreatePersonWhenSexIsMissing` | Integración (FXML + controlador) | Validación del alta rápida | Pretende comprobar que no se crea sin sexo; está `@Disabled`. |
| `returnsTrimmedNameAndSurname` | Integración (FXML + controlador) | Normalización de campos de persona | Pretende verificar que nombre y apellido se recortan; está `@Disabled`. |
| `doesNotRejectPersonOnlyBecauseAnExistingPersonHasTheSameName` | Integración (FXML + controlador) | Alta rápida de persona | Comprueba que el alta rápida no rechaza únicamente por coincidencia de nombre. |

## Clase: `PersonSelectorControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `searchesUsingTheConfiguredTextAndSex` | Integración (FXML + controlador + servicio simulado) | Selector de personas | Comprueba que la búsqueda utiliza el texto y sexo configurados. |
| `showsNoResultsPlaceholderWhenSearchReturnsNoPeople` | Integración (FXML + controlador + servicio simulado) | Tabla del selector | Comprueba el mensaje mostrado cuando no hay resultados. |
| `disablesSelectActionWhenNoPersonIsSelected` | Integración (FXML + controlador) | Botón de selección | Comprueba que el botón está deshabilitado sin selección. |
| `enablesSelectActionWhenAPersonIsSelected` | Integración (FXML + controlador) | Botón de selección y tabla | Comprueba que seleccionar una fila habilita el botón. |
| `returnsSelectedPersonWhenSelectionIsConfirmed` | Integración (FXML + controlador) | Confirmación del selector | Pretende comprobar que se devuelve la persona seleccionada; está `@Disabled`. |
| `returnsNoPersonWhenSelectionIsCancelled` | Integración (FXML + controlador) | Cancelación del selector | Pretende comprobar que cancelar no devuelve una persona. |
| `passesConfiguredSexToQuickCreateForm` | Integración (FXML + controlador) | Configuración del alta rápida | Pretende comprobar que se conserva el sexo configurado; requiere revisión porque usa un método auxiliar no presente en el controlador compartido. |
| `returnsQuickCreatedPersonWithoutPersistingIt` | Integración (FXML + controlador) | Alta rápida desde el selector | Pretende comprobar que se devuelve la persona sin persistirla; está `@Disabled`. |
| `doesNotReturnQuickCreatedPersonWhenRequiredDataIsMissing` | Integración (FXML + controlador) | Validación del alta rápida | Pretende comprobar que no se devuelve una persona incompleta; está `@Disabled`. |

## Clase: `PersonSearcherFragmentControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `displaysSelectedPersonAndDisablesSearch` | Integración (FXML + controlador) | Fragmento buscador de personas | Comprueba que la persona se muestra y que se bloquea la búsqueda. |
| `clearsPersonAndEnablesSearch` | Integración (FXML + controlador) | Fragmento buscador de personas | Comprueba que limpiar restaura el estado inicial del buscador. |
| `publishesSelectedPersonEvent` | Integración (FXML + controlador) | Publicación de eventos de persona | Comprueba que el evento contiene la persona elegida y su identificador. |
| `publishesClearEvent` | Integración (FXML + controlador) | Publicación de eventos de persona | Comprueba que el evento de limpieza contiene la persona anterior y ninguna actual. |
| `passesRoleSexAndSearchTextToPersonSelector` | Integración (FXML + controlador) | Configuración del buscador | Comprueba que el rol y el sexo configurados se mantienen. No invoca realmente el modal ni verifica el texto transmitido a este. |
| `doesNotChangeSelectionWhenSelectorIsCancelled` | Integración (FXML + controlador) | Estado del buscador | Comprueba el estado de selección antes y después de restaurarlo; no abre ni cancela realmente el modal. |

## Clase: `AddressFragmentControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `mapsAddressFieldsToAddress` | Integración (FXML + controlador) | Formulario de dirección | Comprueba que los campos se mapean al modelo `Address`. |
| `trimsAddressTextFields` | Integración (FXML + controlador) | Formulario de dirección | Comprueba que el texto de calle se recorta al obtener la dirección. |
| `displaysExistingAddress` | Integración (FXML + controlador) | Formulario de dirección | Comprueba que una dirección existente se refleja en el formulario. |
| `clearsFieldsWhenAddressIsCleared` | Integración (FXML + controlador) | Formulario de dirección | Comprueba que limpiar la dirección vacía los campos. |
| `requiresStreetNumberPostalCodeCityProvinceAndCountryWhenCreatingAddress` | Integración (FXML + controlador) | Validación del formulario de dirección | Pretende verificar los campos obligatorios; está `@Disabled`. |

## Clase: `AddressShortFragmentControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `displaysSelectedAddressAndDisablesSearch` | Integración (FXML + controlador) | Fragmento de dirección corta | Comprueba que se muestra la dirección y se desactiva la búsqueda. |
| `clearsSelectedAddressAndEnablesSearch` | Integración (FXML + controlador) | Fragmento de dirección corta | Comprueba que limpiar restablece los campos y habilita la búsqueda. |
| `publishesAddressSelectedEvent` | Integración (FXML + controlador) | Publicación de eventos de dirección | Comprueba el contenido del evento de selección. |
| `publishesAddressClearedEvent` | Integración (FXML + controlador) | Publicación de eventos de dirección | Comprueba que el evento de limpieza contiene la dirección previa y ninguna actual. |

## Clase: `AddressSelectorControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `returnsSelectedAddressWhenSelectionIsConfirmed` | Integración (FXML + controlador) | Selección en tabla de direcciones | Comprueba que confirmar una fila seleccionada la devuelve. |
| `doesNotConfirmWhenNoAddressIsSelected` | Integración (FXML + controlador) | Confirmación del selector | Pretende comprobar que no se confirma sin selección; está `@Disabled`. |
| `returnsNoAddressWhenSelectionIsCancelled` | Integración (FXML + controlador) | Cancelación del selector | Comprueba que cancelar deja la dirección devuelta en `null`. |
| `createsAddressFromAddressFormFields` | Integración (FXML + controlador) | Alta rápida de dirección | Pretende comprobar la creación a partir del formulario; está `@Disabled`. |

## Clase: `AddressSelectorControllerTestExtended`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `addressFilteringIsNotPartOfThisSuite` | Integración (FXML + controlador) | Filtrado de direcciones | No prueba comportamiento: es un método deshabilitado que documenta que el filtrado queda fuera. Es una clase adicional, no parte de la propuesta funcional. |

## Clase: `BaptismFormControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `startsOnCandidateStep` | Integración (FXML + controlador) | Navegación del formulario | Comprueba que el formulario empieza en el paso de candidato. |
| `doesNotGoBackBeforeFirstStep` | Integración (FXML + controlador) | Navegación del formulario | Comprueba que no se retrocede antes del primer paso. |
| `blocksProgressWhenCandidateNameIsMissing` | Integración (FXML + controlador) | Validación del candidato | Pretende comprobar que el nombre es obligatorio y bloquea el avance. |
| `blocksProgressWhenFirstSurnameIsMissing` | Integración (FXML + controlador) | Validación del candidato | Pretende comprobar que el primer apellido es obligatorio y bloquea el avance. |
| `blocksProgressWhenBirthDateIsMissing` | Integración (FXML + controlador) | Validación del candidato | Pretende comprobar que la fecha de nacimiento es obligatoria y bloquea el avance. |
| `allowsProgressWhenOnlyRequiredCandidateDataIsProvided` | Integración (FXML + controlador) | Validación y navegación del candidato | Comprueba que nombre, primer apellido y fecha permiten avanzar sin otros datos. |
| `doesNotRequireSexOrBirthLocationToSave` | Integración (FXML + controlador) | Mapeo del candidato | Comprueba que sexo y lugar de nacimiento no son obligatorios al validar/mapear. |
| `allowsParentsGodparentsAndGrandparentsToBeOmitted` | Integración (FXML + controlador) | Mapeo del expediente | Comprueba que los familiares pueden omitirse en el modelo mapeado. |
| `advancesAndReturnsBetweenSteps` | Integración (FXML + controlador) | Navegación del formulario | Comprueba avanzar y retroceder entre pasos. |
| `showsSaveActionOnFinalStep` | Integración (FXML + controlador) | Navegación del formulario | Comprueba que el último paso muestra la acción «Guardar Alta». |
| `allowsContinuingWhenCandidateIsAdultAccordingToCurrentDate` | Integración (FXML + controlador) | Edad y navegación del candidato | Comprueba que ser adulto no bloquea la continuación. |
| `treatsCandidateAsAdultOnEighteenthBirthday` | Integración (FXML + controlador) | Cálculo de mayoría de edad | Comprueba el límite exacto del decimoctavo cumpleaños. |
| `usesFatherAddressWhenCommonAddressIsSelectedFromFather` | Integración (FXML + controlador) | Selección de dirección común | Pretende comprobar el uso de la dirección del padre; está `@Disabled` porque el controlador altera el estado individual. |
| `usesMotherAddressWhenCommonAddressIsSelectedFromMother` | Integración (FXML + controlador) | Selección de dirección común | Pretende comprobar el uso de la dirección de la madre; está `@Disabled` por el mismo problema. |
| `preservesIndividualAddressesWhileEditingCommonAddress` | Integración (FXML + controlador) | Estado de direcciones del expediente | Pretende comprobar que el modo común no destruye las direcciones individuales; está `@Disabled`. |
| `restoresIndividualAddressesWhenSwitchingBackToSeparateAddresses` | Integración (FXML + controlador) | Cambio entre modos de dirección | Pretende comprobar que se recuperan las direcciones individuales; está `@Disabled`. |
| `persistsFinalAddressChoiceAndModeWhenSaving` | Integración (FXML + controlador) | Mapeo de direcciones al guardar | Comprueba que el modelo refleja modo común/separado y direcciones finales. |
| `mapsSelectedOrClearedFamilyMembersToBaptismRequest` | Integración (FXML + controlador) | Eventos de familiares y expediente | Comprueba el mapeo de selección y limpieza de padrino y madrina. |
| `loadsExistingRequestForModification` | Integración (FXML + controlador) | Carga de expediente existente | Comprueba que los datos del candidato y la fecha se cargan en los controles. |
| `savesRequestWithOnlyRequiredCandidateData` | Integración (FXML + controlador + servicio simulado) | Guardado del expediente | Comprueba que el servicio recibe un expediente con los datos mínimos del candidato. |
| `doesNotCallSaveWhenRequiredCandidateDataIsMissing` | Integración (FXML + controlador + servicio simulado) | Validación antes de guardar | Pretende comprobar que no se llama al servicio con datos obligatorios ausentes; está `@Disabled`. |

## Clase: `DashboardControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `loadsRequestsWhenDashboardIsInitialized` | Integración (FXML + controlador + servicio simulado) | Carga inicial del dashboard | Comprueba que la tabla se llena con los resultados iniciales del servicio. |
| `searchesUsingEnteredText` | Integración (FXML + controlador + servicio simulado) | Búsqueda del dashboard | Comprueba que el texto introducido se envía al servicio. |
| `replacesTableContentsWithSearchResults` | Integración (FXML + controlador + servicio simulado) | Tabla del dashboard | Comprueba que los resultados nuevos reemplazan los anteriores. |
| `disablesModifyAndCertificateActionsWithoutSelection` | Integración (FXML + controlador) | Botones del dashboard | Comprueba que modificar y certificado están deshabilitados sin selección. |
| `enablesActionsWhenARequestIsSelected` | Integración (FXML + controlador) | Selección y botones del dashboard | Comprueba que seleccionar una solicitud habilita las acciones. |
| `doesNothingWhenModificationIsRequestedWithoutSelection` | Integración (FXML + controlador) | Acción de modificación | Comprueba que no se reemplaza la vista si no hay fila seleccionada. |
| `opensSelectedRequestForModification` | Integración (FXML + controlador) | Modificación y navegación | Comprueba que se abre el formulario con la solicitud seleccionada. |
| `opensModificationWhenSelectedRowIsDoubleClicked` | Integración (FXML + controlador) | Doble clic en la tabla | Comprueba que el doble clic abre el formulario de modificación. |
| `showsNAWhenFatherOrMotherIsMissing` | Integración (FXML + controlador) | Presentación de nombres de familiares | Pretende comprobar `N/A`; está `@Disabled` porque el modelo actual dereferencia padres nulos. El cuerpo solo contempla padre ausente, no los dos casos por separado. |

## Clase: `MainLayoutControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `showsDashboardOnInitialization` | Integración (FXML + controlador) | Vista central inicial | Comprueba que el dashboard se carga al iniciar el layout. |
| `navigatesToDashboard` | Integración (FXML + controlador) | Navegación al dashboard | Comprueba que la navegación reemplaza la vista central por el dashboard. |
| `navigatesToBaptismForm` | Integración (FXML + controlador) | Navegación al formulario de bautismo | Comprueba que se carga el formulario en el área central. |
| `replacesCentralContentWhenViewChanges` | Integración (FXML + controlador) | Contenedor `contentArea` | Comprueba que establecer una vista reemplaza el contenido anterior. |
| `doesNotReplaceCurrentViewWhenTargetResourceIsMissing` | Integración (FXML + controlador) | Navegación a recurso ausente | Comprueba que la vista actual se conserva si el FXML de certificados no existe. |

## Clase: `ParentFormControllerTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `loadsPersonAndFatherRole` | Integración (FXML + controlador) | Formulario de pariente | Comprueba subtipo `Father`, persona asociada y etiquetas del rol. |
| `loadsPersonAndMotherRole` | Integración (FXML + controlador) | Formulario de pariente | Comprueba subtipo `Mother`, persona asociada y etiquetas del rol. |
| `loadsPersonAndGrandfatherRole` | Integración (FXML + controlador) | Formulario de pariente | Comprueba subtipo `GrandFather`, persona asociada y título actual. |
| `loadsPersonAndGrandmotherRole` | Integración (FXML + controlador) | Formulario de pariente | Comprueba subtipo `GrandMother`, persona asociada y título actual. |
| `mapsNifAndBirthLocationOnSave` | Integración (FXML + controlador) | Guardado del formulario de pariente | Comprueba el recorte y mapeo del NIF y lugar de nacimiento. |
| `cancelsAndReturnsNoRelative` | Integración (FXML + controlador) | Cancelación del formulario | Comprueba que cancelar marca el estado como no guardado y devuelve `null`. |

## Clase: `FxmlViewsIntegrationTest`

| Test (nombre del método) | Tipo | Objeto de prueba | Justificación |
|---|---|---|---|
| `loadsMainLayoutAndInjectsController` | Integración FXML | `main-layout.fxml` | Comprueba que se carga el layout y se instancia su controlador. |
| `loadsDashboardAndInjectsController` | Integración FXML | `dashboard.fxml` | Comprueba que se carga el dashboard y se instancia su controlador. |
| `loadsBaptismFormAndItsFragments` | Integración FXML | `baptism-form.fxml` y fragmentos | Comprueba que se carga el formulario y sus inclusiones FXML. |
| `loadsPersonSelectorAndItsQuickCreateForm` | Integración FXML | Selector y formulario de persona | Comprueba la carga e inyección de controladores del selector. |
| `loadsAddressSelectorAndItsAddressForm` | Integración FXML | Selector y formulario de dirección | Comprueba la carga e inyección de controladores del selector. |
| `loadsParentForm` | Integración FXML | `parent-form.fxml` | Comprueba que se carga el formulario de pariente y se instancia el controlador. |

**Nota sobre el estado:** 18 de los 95 métodos están `@Disabled`. Además, hay casos que merecen revisión antes de considerar fiable la suite: por ejemplo, `PersonSelectorControllerTest.passesConfiguredSexToQuickCreateForm` referencia un método auxiliar que no aparece en el controlador compartido. Tampoco se ha confirmado aquí una ejecución completa de Maven; por tanto, esta tabla describe los tests generados y su intención, no certifica que todos compilen o pasen.

