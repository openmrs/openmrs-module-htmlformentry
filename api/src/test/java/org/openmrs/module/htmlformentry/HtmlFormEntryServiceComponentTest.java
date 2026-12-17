package org.openmrs.module.htmlformentry;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

import java.util.Collections;
import java.util.Date;

import org.hibernate.SessionFactory;
import org.junit.Test;
import org.openmrs.Encounter;
import org.openmrs.Form;
import org.openmrs.Patient;
import org.openmrs.api.context.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.support.ResourceHolderSupport;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class HtmlFormEntryServiceComponentTest extends BaseHtmlFormEntryTest {

	@Autowired
	@Qualifier("sessionFactory")
	private SessionFactory sessionFactory;

	/**
	 * HTML-899: applyActions must roll back when the save fails with a checked exception too, such as
	 * the BadFormDesignException that FormEntrySession.applyActions throws, so that no part of the
	 * submission is kept. This test runs inside the test's own transaction, so it checks that the
	 * failure marks that transaction for rollback.
	 */
	@Test
	public void applyActions_shouldRollBackWhenTheSaveFailsWithACheckedException() throws Exception {
		Patient patient = Context.getPatientService().getPatient(2);
		HtmlForm htmlForm = new HtmlForm();
		htmlForm.setXmlData("<htmlform></htmlform>");
		htmlForm.setForm(new Form(1));
		htmlForm.setDateCreated(new Date());
		FormEntrySession session = new FormEntrySession(patient, htmlForm, new MockHttpSession());
		session.prepareForSubmit();
		// an encounter without a date makes FormEntrySession.applyActions throw a BadFormDesignException
		Encounter encounter = new Encounter();
		encounter.setPatient(patient);
		session.getSubmissionActions().setEncountersToCreate(Collections.singletonList(encounter));

		try {
			Context.getService(HtmlFormEntryService.class).applyActions(session);
			fail("expected a BadFormDesignException");
		}
		catch (BadFormDesignException e) {
			// expected
		}

		// the Hibernate transaction manager records a participating transaction's rollback on the session holder
		ResourceHolderSupport sessionHolder = (ResourceHolderSupport) TransactionSynchronizationManager
		        .getResource(sessionFactory);
		assertThat("the failed save is rolled back", sessionHolder.isRollbackOnly(), is(true));
	}

	/**
	 * HTML-900: calling FormEntrySession.applyActions() directly must run inside a transaction too,
	 * so a failure in a post-submission action (after the encounter has been saved) marks the
	 * transaction for rollback.
	 */
	@Test
	public void formEntrySessionApplyActions_shouldRollBackWhenPostSubmissionActionThrows() throws Exception {
		Patient patient = Context.getPatientService().getPatient(2);
		HtmlForm htmlForm = new HtmlForm();
		htmlForm.setXmlData("<htmlform></htmlform>");
		htmlForm.setForm(new Form(1));
		htmlForm.setDateCreated(new Date());
		FormEntrySession session = new FormEntrySession(patient, htmlForm, new MockHttpSession());
		session.prepareForSubmit();
		Encounter encounter = session.getEncounter();
		encounter.setPatient(patient);
		encounter.setEncounterDatetime(new Date());
		encounter.setLocation(Context.getLocationService().getLocation(1));
		encounter.setEncounterType(Context.getEncounterService().getEncounterType(1));
		session.getSubmissionActions().addCustomFormSubmissionAction(s -> {
			if (s.getEncounter().getEncounterId() == null) {
				throw new AssertionError("expected encounter to be saved before post-submission actions run");
			}
			throw new IllegalStateException("post-submission failure");
		});
		
		try {
			session.applyActions();
			fail("expected an IllegalStateException");
		}
		catch (IllegalStateException e) {
			// expected
		}
		
		ResourceHolderSupport sessionHolder = (ResourceHolderSupport) TransactionSynchronizationManager
		        .getResource(sessionFactory);
		assertThat("the failed save is rolled back", sessionHolder.isRollbackOnly(), is(true));
	}
}
