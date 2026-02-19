package com.itsm.itsmbeleg.model;

/**
 * Represents the standard ServiceNow Incident states.
 * <p>
 * This enum provides a mapping between human-readable state names and their corresponding ServiceNow state IDs.
 * <p>
 * It enables the user to work with names while the application translates them into the numeric values required
 * by ServiceNow API queries.
 *
 * @see <a href="https://www.servicenow.com/docs/de-DE/bundle/zurich-it-service-management/page/product/incident-management/concept/c_IncidentManagementStateModel.html">
 *     Lebenszyklus eines Incident
 * </a>
 * @see <a href="https://www.servicenow.com/community/itsm-forum/where-can-i-see-the-state-values-numeric-for-incident/m-p/2541918">
 *     Where can I see the state values (numeric) for Incident?
 * </a>
 */
public enum IncidentState {

    /**
     * State 1 - New: The incident has been created but not yet processed.
     */
    NEW(1, "new"),

    /**
     * State 2 - In Progress: The incident is currently being worked on.
     */
    IN_PROGRESS(2, "in_progress"),

    /**
     * State 3 - On Hold: Work on the incident is paused.
     */
    ON_HOLD(3, "on_hold"),

    /**
     * State 6 - Resolved: The incident has been solved but not closed.
     */
    RESOLVED(6, "resolved"),

    /**
     * State 7 - Closed: The incident has been completed and fully closed.
     */
    CLOSED(7, "closed"),

    /**
     * State 8 - Canceled: The incident has been canceled and will not be worked on.
     */
    CANCELED(8, "canceled");

    private final int id;
    private final String name;

    IncidentState(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public static int toId(String stateName) {
        for (IncidentState state : values()) {
            if (state.name().equalsIgnoreCase(stateName)) {
                return state.getId();
            }
        }
        throw new IllegalArgumentException("Unknown incident state: " + stateName);
    }

    public static boolean isValid(String stateName) {
        for (IncidentState state : values()) {
            if (state.name().equalsIgnoreCase(stateName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a string of all valid state names, separated by commas.
     *
     * @return a comma-separated list of all valid state names.
     */
    public static String getValidStatesAsString() {
        StringBuilder validStates = new StringBuilder();
        for (IncidentState state : IncidentState.values()) {
            validStates.append(state.getName()).append(", ");
        }
        // remove last command and space
        if (validStates.length() > 0) {
            validStates.setLength(validStates.length() - 2);
        }
        return validStates.toString();
    }




    // ===== Getters and Setters =====

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
