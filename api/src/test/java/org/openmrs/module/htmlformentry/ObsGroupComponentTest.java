package org.openmrs.module.htmlformentry;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.openmrs.Concept;
import org.openmrs.Obs;

public class ObsGroupComponentTest {

	private static final Set<String> GROUP_CONTROL_IDS = new HashSet<String>(
	        Arrays.asList("row-value-1", "row-value-2", "row-value-3"));

	private final Concept valueQuestion = new Concept(80000);

	private final Concept rowNumberQuestion = new Concept(50000);

	@Test
	public void supportingRank_shouldMatchGroupThatSharesAControlIdWithTheTag() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-3"), savedRow("row-value-3-0"), GROUP_CONTROL_IDS);
		assertEquals(1000, rank);
	}

	@Test
	public void supportingRank_shouldRuleOutGroupWhoseControlIdsBelongToAnotherObsGroupTag() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("row-value-3-0"), GROUP_CONTROL_IDS);
		assertEquals(-1000, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenSavedControlIdIsNotInAnObsGroupTag() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("removed-field-0"), GROUP_CONTROL_IDS);
		assertEquals(1, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenGroupHasNoControlIds() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow(null), GROUP_CONTROL_IDS);
		assertEquals(1, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenObsGroupControlIdsAreNotKnown() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("row-value-3-0"));
		assertEquals(1, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenGroupWasSavedByAnotherFormEngine() {
		Set<Obs> savedRow = savedRow(null);
		for (Obs obs : savedRow) {
			obs.setFormField("rfe-forms", "fieldId");
		}
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow, GROUP_CONTROL_IDS);
		assertEquals(1, rank);
	}
	
	/**
	 * The components of one row of the repeat: a value obs with the given control id
	 */
	private List<ObsGroupComponent> row(String controlId) {
		return Collections.singletonList(new ObsGroupComponent(valueQuestion, null, controlId));
	}

	/**
	 * A saved group with a value obs (with the given control path, if any) and a numeric hidden row number
	 */
	private Set<Obs> savedRow(String valueControlPath) {
		Obs value = new Obs();
		value.setConcept(valueQuestion);
		value.setValueText("Cat");
		if (valueControlPath != null) {
			value.setFormField("HtmlFormEntry", "Some Form.1.0/" + valueControlPath);
		}
		Obs rowNumber = new Obs();
		rowNumber.setConcept(rowNumberQuestion);
		rowNumber.setValueNumeric(3.0);
		return new HashSet<Obs>(Arrays.asList(value, rowNumber));
	}
}
