package org.openmrs.module.htmlformentry.test;

import org.openmrs.module.htmlformentry.BadFormDesignException;
import org.openmrs.module.htmlformentry.CustomFormSubmissionAction;
import org.openmrs.module.htmlformentry.FormEntrySession;

/**
 * A post submission action that throws a checked {@link BadFormDesignException}. Post submission actions
 * run at the end of FormEntrySession.applyActions, after the encounter is saved, so tests can use it to
 * check that the save is rolled back when a checked exception is thrown.
 */
public class BadFormDesignSubmissionAction implements CustomFormSubmissionAction {

	@Override
	public void applyAction(FormEntrySession session) {
		// CustomFormSubmissionAction.applyAction doesn't declare checked exceptions, so throw it unchecked
		BadFormDesignSubmissionAction.<RuntimeException> sneakyThrow(
		    new BadFormDesignException("thrown after the encounter was saved"));
	}

	@SuppressWarnings("unchecked")
	private static <E extends Throwable> void sneakyThrow(Throwable e) throws E {
		throw (E) e;
	}
}
