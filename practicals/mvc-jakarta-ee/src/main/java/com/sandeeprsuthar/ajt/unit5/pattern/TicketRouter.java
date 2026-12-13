package com.sandeeprsuthar.ajt.unit5.pattern;

import com.sandeeprsuthar.ajt.unit5.model.Ticket;

/**
 * P08 - CHAIN OF RESPONSIBILITY: route a new help-desk ticket to the right team.
 *
 *   Escalation -> Security -> Billing -> L2Engineering -> L1Support -> GeneralQueue
 *
 * The first handler that accepts the ticket assigns a team and an SLA (hours to
 * resolve) and the chain stops. Real help desks (Freshdesk, Zendesk, ServiceNow)
 * use rule chains exactly like this.
 *
 * @author sandeeprsuthar
 */
public abstract class TicketRouter {

    private TicketRouter next;
    private final String team;
    private final int slaHours;

    protected TicketRouter(String team, int slaHours) {
        this.team = team;
        this.slaHours = slaHours;
    }

    public TicketRouter then(TicketRouter next) {
        this.next = next;
        return next;
    }

    public final void route(Ticket t) {
        if (accepts(t)) {
            t.setAssignedTo(team);
            t.setSlaHours(slaHours);
        } else if (next != null) {
            next.route(t);
        }
    }

    protected abstract boolean accepts(Ticket t);

    public static TicketRouter defaultChain() {
        TicketRouter head = new Escalation();
        head.then(new Security()).then(new Billing()).then(new L2Engineering()).then(new L1Support()).then(new GeneralQueue());
        return head;
    }

    static class Escalation extends TicketRouter {
        Escalation() { super("Support Manager (escalated)", 4); }
        protected boolean accepts(Ticket t) { return "CRITICAL".equals(t.getPriority()) && !"ACCOUNT".equals(t.getCategory()); }
    }

    static class Security extends TicketRouter {
        Security() { super("Security Team", 2); }
        protected boolean accepts(Ticket t) {
            String text = (t.getTitle() + " " + t.getDescription()).toLowerCase();
            return "ACCOUNT".equals(t.getCategory())
                    && ("CRITICAL".equals(t.getPriority()) || text.contains("hack") || text.contains("unauthor"));
        }
    }

    static class Billing extends TicketRouter {
        Billing() { super("Billing Team", 24); }
        protected boolean accepts(Ticket t) { return "BILLING".equals(t.getCategory()); }
    }

    static class L2Engineering extends TicketRouter {
        L2Engineering() { super("L2 Engineering", 8); }
        protected boolean accepts(Ticket t) { return "TECHNICAL".equals(t.getCategory()) && "HIGH".equals(t.getPriority()); }
    }

    static class L1Support extends TicketRouter {
        L1Support() { super("L1 Support", 24); }
        protected boolean accepts(Ticket t) { return "TECHNICAL".equals(t.getCategory()) || "ACCOUNT".equals(t.getCategory()); }
    }

    static class GeneralQueue extends TicketRouter {
        GeneralQueue() { super("General Queue", 72); }
        protected boolean accepts(Ticket t) { return true; }                // end of the chain: accepts everything
    }
}
