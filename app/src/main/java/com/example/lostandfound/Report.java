package com.example.lostandfound;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * One lost or found report, like one row in a notebook.
 *
 * Firestore saves every public field below as one "document" in the "reports" collection,
 * and turns a saved document back into a Report when the app reads it. That is why the
 * fields are public and there is an empty constructor: Firestore needs both.
 *
 * The small helper methods at the bottom do not start with "get" or "is" on purpose,
 * so Firestore does not mistake them for fields and save them too.
 */
public class Report {

    public static final String LOST = "Lost";
    public static final String FOUND = "Found";

    // The status words shown on the Reports screen.
    public static final String NOT_FOUND = "Not Found";
    public static final String STATUS_FOUND = "Found";
    public static final String RETURNED = "Returned";
    public static final String CLOSED = "Closed";

    /** Firestore's own name for this document. It is not saved inside the document. */
    @Exclude
    public String id;

    public String kind;              // "Lost" or "Found"
    public String itemName;
    public String owner;             // the owner (lost) or the finder (found)
    public String location;
    public String email;
    public String mobile;
    public String alternateContact;
    public String description;
    public String category;
    public String itemDate;          // the date typed in step 2, as the person wrote it
    public String status;            // "Not Found", "Found", "Returned" or "Closed"

    public String userId;            // which account made the report
    public String username;          // the name shown after "Lost by:" or "Found by:"

    /** Filled in by Firebase's own clock when the report is saved. */
    @ServerTimestamp
    public Date createdAt;

    /** Firestore needs an empty constructor to build a Report from a saved document. */
    public Report() {
    }

    // ---------- Helpers for the screens ----------

    boolean lost() {
        return LOST.equals(kind);
    }

    /** A short id like "L3F9A2C": L or F, then the start of Firestore's id. */
    String shortId() {
        String start = id == null ? "000000" : id;
        if (start.length() > 6) {
            start = start.substring(0, 6);
        }
        return (lost() ? "L" : "F") + start.toUpperCase(Locale.US);
    }

    /** The day the report was made, like "November 19, 2026". */
    String reportDate() {
        // Just after saving, Firebase may not have stamped the time yet, so use today.
        Date when = createdAt == null ? new Date() : createdAt;
        return new SimpleDateFormat("MMMM d, yyyy", Locale.US).format(when);
    }

    /** Returned and Closed reports are finished, so they move to "Previous reports". */
    boolean finished() {
        return RETURNED.equals(status) || CLOSED.equals(status);
    }

    /** Used to put the newest reports first. */
    long createdMillis() {
        return createdAt == null ? Long.MAX_VALUE : createdAt.getTime();
    }
}
