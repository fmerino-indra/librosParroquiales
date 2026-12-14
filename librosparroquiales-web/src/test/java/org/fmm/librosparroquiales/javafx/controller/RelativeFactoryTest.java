package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.util.enums.BaptismRelativeEnum;
import org.junit.jupiter.api.Test;

class RelativeFactoryTest {
	@Test
	void createsFatherForFatherRole() {
		assertInstanceOf(Father.class, RelativeFactory.newRelative(BaptismRelativeEnum.FATHER));
	}

	@Test
	void createsMotherForMotherRole() {
		assertInstanceOf(Mother.class, RelativeFactory.newRelative(BaptismRelativeEnum.MOTHER));
	}

	@Test
	void createsGrandfatherForGrandfatherRole() {
		assertInstanceOf(GrandFather.class, RelativeFactory.newRelative(BaptismRelativeEnum.GRANDFATHER));
	}

	@Test
	void createsGrandmotherForGrandmotherRole() {
		assertInstanceOf(GrandMother.class, RelativeFactory.newRelative(BaptismRelativeEnum.GRANDMOTHER));
	}

	@Test
	void returnsDescriptionForRole() {
		assertEquals(BaptismRelativeEnum.FATHER.getDescription(),
				RelativeFactory.getFormTextLabel(BaptismRelativeEnum.FATHER));
	}

	@Test
	void rejectsUnsupportedRole() {
		assertThrows(IllegalArgumentException.class, () -> RelativeFactory.newRelative(null));
	}
}
