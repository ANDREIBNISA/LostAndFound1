package com.example.lostandfound;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.util.List;

/**
 * Reports screen: the reports YOU made, loaded from the database (ReportStore).
 *
 * Portrait: a "Make a report" button, the current reports, and a "Previous reports" section
 * (Returned or Closed reports). Each report is a copy of the XML design item_report.xml.
 *
 * Landscape: the table from the worksheet. Each row is a copy of row_report_table.xml.
 */
public class ReportStatusActivity extends BaseActivity {

    private ViewGroup currentList;

    @Override
    protected int currentNavId() {
        return R.id.navStatus;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_status);
        setUpNavigation();

        currentList = findViewById(R.id.currentReportsList);
        if (currentList != null) {
            setUpPortraitButtons();
        } else {
            setUpTickAllBox();
        }
    }

    /** Runs every time the screen comes into view, and again after a report is changed. */
    @Override
    protected void onResume() {
        super.onResume();
        loadMyReports();
    }

    private void loadMyReports() {
        ReportStore.loadAll(this, all -> {
            List<Report> mine = ReportStore.mine(this, all);
            if (currentList != null) {
                showPortraitReports(mine);
            } else {
                showLandscapeTable(mine);
            }
        });
    }

    // ---------- Portrait ----------

    private void setUpPortraitButtons() {
        onClickOpen(R.id.makeReportButton, R.id.navReport);
        onClickOpen(R.id.createReportButton, R.id.navReport);

        // "Previous reports" starts closed; tapping the row opens and closes it.
        ViewGroup previousList = findViewById(R.id.previousReportsList);
        View chevron = findViewById(R.id.previousChevron);
        findViewById(R.id.previousHeader).setOnClickListener(v -> {
            boolean opening = previousList.getVisibility() != View.VISIBLE;
            previousList.setVisibility(opening ? View.VISIBLE : View.GONE);
            chevron.setRotation(opening ? 180f : 0f);
        });
    }

    private void showPortraitReports(List<Report> mine) {
        LayoutInflater inflater = LayoutInflater.from(this);
        ViewGroup previousList = findViewById(R.id.previousReportsList);
        currentList.removeAllViews();
        previousList.removeAllViews();

        for (Report report : mine) {
            if (report.finished()) {
                previousList.addView(makeReportCard(inflater, previousList, report, false));
            } else {
                currentList.addView(makeReportCard(inflater, currentList, report, true));
            }
        }

        // With no current reports, the empty message and "Create a report" button replace the list.
        boolean empty = currentList.getChildCount() == 0;
        findViewById(R.id.reportsEmpty).setVisibility(empty ? View.VISIBLE : View.GONE);
        findViewById(R.id.currentReportsGroup).setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    /** One copy of item_report.xml filled with one report's words. */
    private View makeReportCard(LayoutInflater inflater, ViewGroup parent, Report report, boolean hasMenu) {
        View card = inflater.inflate(R.layout.item_report, parent, false);
        ((TextView) card.findViewById(R.id.reportName)).setText(report.itemName);
        ((TextView) card.findViewById(R.id.reportMeta)).setText(report.shortId() + "  •  " + report.reportDate());
        showStatus(card.findViewById(R.id.reportStatus), report.status);
        // Previous reports are finished, so they have no options menu.
        card.findViewById(R.id.reportMenu).setVisibility(hasMenu ? View.VISIBLE : View.GONE);
        card.setTag(report);   // the card remembers its report, for the three-dots menu
        return card;
    }

    private void showStatus(View statusView, String status) {
        TextView text = (TextView) statusView;
        String shown = status == null ? Report.NOT_FOUND : status;
        text.setText(shown);
        boolean good = shown.equals(Report.STATUS_FOUND) || shown.equals(Report.RETURNED);
        text.setTextColor(getColor(good ? R.color.fi_found_green : R.color.white));
    }

    /** Called by the three dots on a report (android:onClick in item_report.xml). */
    public void onReportMenuClick(View dots) {
        // Walk up from the dots to the card that sits directly inside the current reports list.
        View card = dots;
        while (card.getParent() != currentList) {
            card = (View) card.getParent();
        }
        Report report = (Report) card.getTag();

        PopupMenu popup = new PopupMenu(this, dots);
        popup.getMenuInflater().inflate(R.menu.report_row_menu, popup.getMenu());
        // "Mark as found" only makes sense for a lost item that is still missing.
        Menu menu = popup.getMenu();
        menu.findItem(R.id.reportMarkFound).setVisible(report.lost() && !Report.STATUS_FOUND.equals(report.status));

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.reportMarkFound) {
                changeStatus(report, Report.STATUS_FOUND, "Marked as found");
            } else if (id == R.id.reportMarkReturned) {
                changeStatus(report, Report.RETURNED, "Marked as returned. It is now under Previous reports");
            } else if (id == R.id.reportEdit) {
                toast("Editing a saved report is not ready yet");
            } else if (id == R.id.reportDelete) {
                askBeforeDeleting(report);
            }
            return true;
        });
        popup.show();
    }

    private void changeStatus(Report report, String status, String doneMessage) {
        ReportStore.setStatus(this, report.id, status, new ReportStore.Result() {
            @Override
            public void onSuccess() {
                toast(doneMessage);
                loadMyReports();
            }

            @Override
            public void onError(String message) {
                toast(message);
            }
        });
    }

    /** Deleting cannot be undone, so ask first. */
    private void askBeforeDeleting(Report report) {
        new AlertDialog.Builder(this)
                .setTitle("Delete this report?")
                .setMessage("\"" + report.itemName + "\" will be removed for good.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) ->
                        ReportStore.delete(this, report.id, new ReportStore.Result() {
                            @Override
                            public void onSuccess() {
                                toast("Report deleted");
                                loadMyReports();
                            }

                            @Override
                            public void onError(String message) {
                                toast(message);
                            }
                        }))
                .show();
    }

    // ---------- Landscape ----------

    private void showLandscapeTable(List<Report> mine) {
        ViewGroup table = findViewById(R.id.reportTable);
        if (table == null) {
            return;
        }
        table.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Report report : mine) {
            View row = inflater.inflate(R.layout.row_report_table, table, false);
            ((TextView) row.findViewById(R.id.tableReportId)).setText(report.shortId());
            ((TextView) row.findViewById(R.id.tableItemName)).setText(report.itemName);
            showStatus(row.findViewById(R.id.tableStatus), report.status);
            ((TextView) row.findViewById(R.id.tableDate)).setText(report.reportDate());
            table.addView(row);
        }
        findViewById(R.id.reportTableEmpty).setVisibility(mine.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setUpTickAllBox() {
        ViewGroup table = findViewById(R.id.reportTable);
        CheckBox selectAll = findViewById(R.id.selectAllCheck);
        if (table == null || selectAll == null) {
            return;
        }

        // The box in the header ticks or un-ticks the box at the end of every row.
        selectAll.setOnCheckedChangeListener((button, checked) -> {
            for (int i = 0; i < table.getChildCount(); i++) {
                ViewGroup row = (ViewGroup) table.getChildAt(i);
                View lastCell = row.getChildAt(row.getChildCount() - 1);
                if (lastCell instanceof CheckBox) {
                    ((CheckBox) lastCell).setChecked(checked);
                }
            }
        });
    }
}
