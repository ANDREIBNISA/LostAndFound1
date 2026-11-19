package com.example.lostandfound;

import android.app.Activity;
import android.widget.Toast;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * All the saving and loading of reports goes through this one class, so the screens never
 * talk to the database directly (the same idea as AuthService for accounts).
 *
 * With Firebase set up, reports live in Firestore, in a collection called "reports".
 * Think of the collection as a drawer and each report as one card in it.
 *
 * Without Firebase (prototype mode) the reports are kept in a list in memory instead,
 * so the app still works, but they are gone when the app closes.
 *
 * Loading takes a moment because it goes over the internet. That is why the screens hand
 * in a "callback": a small piece of code this class runs once the answer has arrived.
 */
final class ReportStore {

    /** What a screen wants to hear back after saving, changing or deleting. */
    interface Result {
        void onSuccess();

        void onError(String message);
    }

    /** What a screen wants to hear back after loading a list of reports. */
    interface ListResult {
        void onLoaded(List<Report> reports);
    }

    /** What a screen wants to hear back after loading one report. */
    interface OneResult {
        void onLoaded(Report report);
    }

    private static final String COLLECTION = "reports";

    /** Prototype mode only: the reports made while the app is open. */
    private static final List<Report> memory = new ArrayList<>();

    private ReportStore() {
    }

    // ---------- Loading ----------

    /** Every report from everyone, newest first. If loading fails, a message is shown and the list is empty. */
    static void loadAll(Activity screen, ListResult result) {
        if (!AuthService.isReal(screen)) {
            result.onLoaded(newestFirst(new ArrayList<>(memory)));
            return;
        }
        if (!AuthService.isLoggedIn(screen)) {
            showMessage(screen, "Log in with your email to see reports");
            result.onLoaded(new ArrayList<>());
            return;
        }
        reports().get()
                .addOnSuccessListener(snapshot -> {
                    List<Report> list = new ArrayList<>();
                    for (QueryDocumentSnapshot document : snapshot) {
                        list.add(toReport(document));
                    }
                    if (!screen.isDestroyed()) {
                        result.onLoaded(newestFirst(list));
                    }
                })
                .addOnFailureListener(error -> {
                    showMessage(screen, friendly(error));
                    if (!screen.isDestroyed()) {
                        result.onLoaded(new ArrayList<>());
                    }
                });
    }

    /** One report by its id. Gives back null if it was not found (for example, it was deleted). */
    static void load(Activity screen, String reportId, OneResult result) {
        if (!AuthService.isReal(screen)) {
            result.onLoaded(findInMemory(reportId));
            return;
        }
        reports().document(reportId).get()
                .addOnSuccessListener(document -> {
                    if (!screen.isDestroyed()) {
                        result.onLoaded(document.exists() ? toReport(document) : null);
                    }
                })
                .addOnFailureListener(error -> {
                    showMessage(screen, friendly(error));
                    if (!screen.isDestroyed()) {
                        result.onLoaded(null);
                    }
                });
    }

    // ---------- Saving and changing ----------

    /** Save a new report under the account that is logged in. */
    static void submit(Activity screen, Report report, Result result) {
        report.userId = AuthService.currentUserId(screen);
        report.username = AuthService.currentUsername(screen);
        report.status = report.lost() ? Report.NOT_FOUND : Report.STATUS_FOUND;

        if (!AuthService.isReal(screen)) {
            report.id = UUID.randomUUID().toString().replace("-", "");
            report.createdAt = new java.util.Date();
            memory.add(report);
            result.onSuccess();
            return;
        }
        if (!AuthService.isLoggedIn(screen)) {
            result.onError("Please log in with your email to save a report");
            return;
        }
        reports().add(report)
                .addOnSuccessListener(saved -> result.onSuccess())
                .addOnFailureListener(error -> result.onError(friendly(error)));
    }

    /** Change a report's status, for example to "Found" or "Returned". */
    static void setStatus(Activity screen, String reportId, String status, Result result) {
        if (!AuthService.isReal(screen)) {
            Report report = findInMemory(reportId);
            if (report != null) {
                report.status = status;
            }
            result.onSuccess();
            return;
        }
        reports().document(reportId).update("status", status)
                .addOnSuccessListener(done -> result.onSuccess())
                .addOnFailureListener(error -> result.onError(friendly(error)));
    }

    static void delete(Activity screen, String reportId, Result result) {
        if (!AuthService.isReal(screen)) {
            memory.remove(findInMemory(reportId));
            result.onSuccess();
            return;
        }
        reports().document(reportId).delete()
                .addOnSuccessListener(done -> result.onSuccess())
                .addOnFailureListener(error -> result.onError(friendly(error)));
    }

    // ---------- Sorting through a loaded list ----------

    /** Only the reports the logged-in account made. */
    static List<Report> mine(Activity screen, List<Report> all) {
        String me = AuthService.currentUserId(screen);
        List<Report> list = new ArrayList<>();
        for (Report report : all) {
            if (me.equals(report.userId)) {
                list.add(report);
            }
        }
        return list;
    }

    /** Only the reports a certain person made, found by the name shown on the cards. */
    static List<Report> byUsername(List<Report> all, String username) {
        List<Report> list = new ArrayList<>();
        for (Report report : all) {
            if (username.equals(report.username)) {
                list.add(report);
            }
        }
        return list;
    }

    /** Only "Lost" or only "Found" reports that are still open. */
    static List<Report> openOfKind(List<Report> all, String kind) {
        List<Report> list = new ArrayList<>();
        for (Report report : all) {
            if (kind.equals(report.kind) && !report.finished()) {
                list.add(report);
            }
        }
        return list;
    }

    // ---------- Inside workings ----------

    private static CollectionReference reports() {
        return FirebaseFirestore.getInstance().collection(COLLECTION);
    }

    /** Turn a saved Firestore document back into a Report, and remember its id. */
    private static Report toReport(DocumentSnapshot document) {
        Report report = document.toObject(Report.class);
        if (report == null) {
            report = new Report();
        }
        report.id = document.getId();
        return report;
    }

    private static Report findInMemory(String reportId) {
        for (Report report : memory) {
            if (report.id.equals(reportId)) {
                return report;
            }
        }
        return null;
    }

    private static List<Report> newestFirst(List<Report> list) {
        Collections.sort(list, (a, b) -> Long.compare(b.createdMillis(), a.createdMillis()));
        return list;
    }

    private static void showMessage(Activity screen, String message) {
        if (!screen.isDestroyed()) {
            Toast.makeText(screen, message, Toast.LENGTH_LONG).show();
        }
    }

    /** Turn Firestore's technical errors into a short sentence a person can act on. */
    private static String friendly(Exception error) {
        if (error instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) error).getCode()) {
                case PERMISSION_DENIED:
                    return "The database said no. Check the Firestore rules (see FIREBASE_SETUP.md)";
                case NOT_FOUND:
                case FAILED_PRECONDITION:
                    return "The database is not set up yet (see FIREBASE_SETUP.md)";
                case UNAVAILABLE:
                    return "No internet connection. Please try again";
                default:
                    break;
            }
        }
        return "Something went wrong with the database. Please try again";
    }
}
