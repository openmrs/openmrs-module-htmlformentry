package org.openmrs.module.htmlformentry;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.Test;
import org.openmrs.Concept;
import org.openmrs.Obs;
import org.w3c.dom.Document;

public class ObsGroupComponentTest {

	private static final Set<String> FORM_CONTROL_IDS = new HashSet<String>(
	        Arrays.asList("row-value-1", "row-value-2", "row-value-3"));

	private final Concept valueQuestion = new Concept(80000);

	private final Concept rowNumberQuestion = new Concept(50000);

	@Test
	public void supportingRank_shouldMatchGroupThatSharesAControlIdWithTheTag() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-3"), savedRow("row-value-3-0"), FORM_CONTROL_IDS);
		assertEquals(1000, rank);
	}

	@Test
	public void supportingRank_shouldRuleOutGroupWhoseControlIdsBelongToAnotherTagInTheForm() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("row-value-3-0"), FORM_CONTROL_IDS);
		assertEquals(-1000, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenSavedControlIdIsUnknownToTheForm() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("removed-field-0"), FORM_CONTROL_IDS);
		assertEquals(1, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenGroupHasNoControlIds() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow(null), FORM_CONTROL_IDS);
		assertEquals(1, rank);
	}

	@Test
	public void supportingRank_shouldFallBackToConceptsWhenFormControlIdsAreNotKnown() {
		int rank = ObsGroupComponent.supportingRank(row("row-value-1"), savedRow("row-value-3-0"));
		assertEquals(1, rank);
	}

	@Test
	public void findControlIdsInForm_shouldReturnTheControlIdsOfAllTagsInTheForm() throws Exception {
		String xml = "<htmlform><obs conceptId=\"1\" controlId=\"a\"/>"
		        + "<obsgroup groupingConceptId=\"2\"><obs conceptId=\"3\" controlId=\"b\"/><obs conceptId=\"4\"/></obsgroup>"
		        + "</htmlform>";
		Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
		        .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

		Set<String> controlIds = ObsGroupComponent.findControlIdsInForm(doc.getElementsByTagName("obsgroup").item(0));

		assertThat(controlIds, containsInAnyOrder("a", "b"));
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
