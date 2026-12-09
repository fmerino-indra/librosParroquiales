package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.*;
import org.fmm.librosparroquiales.common.model.Relative;
import org.fmm.librosparroquiales.common.model.baptism.*;
import org.fmm.librosparroquiales.common.util.enums.BaptismRelativeEnum;
import org.junit.jupiter.api.Test;

class RelativeFactoryTest {
    @Test void createsFatherForFatherRole() { assertInstanceOf(Father.class, RelativeFactory.newRelative(BaptismRelativeEnum.FATHER)); }
    @Test void createsMotherForMotherRole() { assertInstanceOf(Mother.class, RelativeFactory.newRelative(BaptismRelativeEnum.MOTHER)); }
    @Test void createsGrandfatherForGrandfatherRole() { assertInstanceOf(GrandFather.class, RelativeFactory.newRelative(BaptismRelativeEnum.GRANDFATHER)); }
    @Test void createsGrandmotherForGrandmotherRole() { assertInstanceOf(GrandMother.class, RelativeFactory.newRelative(BaptismRelativeEnum.GRANDMOTHER)); }
    @Test void returnsDescriptionForRole() { assertEquals(BaptismRelativeEnum.FATHER.getDescription(), RelativeFactory.getFormTextLabel(BaptismRelativeEnum.FATHER)); }
    @Test void rejectsUnsupportedRole() { assertThrows(IllegalArgumentException.class, () -> RelativeFactory.newRelative(null)); }
}
