package com.example.lostandfound;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

/**
 * Screen 02: Home.
 * "High priority searches" shows the newest lost items from everyone, and "Recent report"
 * shows your own newest reports. Both come from the database (ReportStore).
 */
public class HomeActivity extends BaseActivity {

    @Override
    protected int currentNavId() {
        return R.id.navHome;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        setUpNavigation();

        // "High priority searches" rows lead to Lost items, "Recent report" rows to Reports.
        onClickOpen(R.id.moreItems1, R.id.navLost);
        onClickOpen(R.id.moreItems2, R.id.navStatus);
        onClickOpen(R.id.moreItems3, R.id.navLost);
        onClickOpen(R.id.moreItems4, R.id.navStatus);
    }

    /** Runs every time Home comes into view, so new reports show up. */
    @Override
    protected void onResume() {
        super.onResume();
        ReportStore.loadAll(this, all -> {
            List<Report> lost = ReportStore.openOfKind(all, Report.LOST);
            List<Report> mine = ReportStore.mine(this, all);
            if (isPortrait()) {
                showPortrait(lost, mine);
            } else {
                showLandscape(lost, mine);
            }
        });
    }

    /** Portrait: two wide cards, then two small tiles side by side. */
    private void showPortrait(List<Report> lost, List<Report> mine) {
        int lostShown = showCards(findViewById(R.id.homeLostList), lost, 0, 2, false);
        findViewById(R.id.homeLostEmpty).setVisibility(lostShown == 0 ? View.VISIBLE : View.GONE);

        int mineShown = showCards(findViewById(R.id.homeRecentRow), mine, 0, 2, true);
        findViewById(R.id.homeRecentEmpty).setVisibility(mineShown == 0 ? View.VISIBLE : View.GONE);
    }

    /** Landscape: rows of five cards. Rows 3 and 4 hold the next five, and hide when empty. */
    private void showLandscape(List<Report> lost, List<Report> mine) {
        fillRowOrShowEmpty(R.id.homeRow1, R.id.homeEmpty1, lost);
        fillRowOrShowEmpty(R.id.homeRow2, R.id.homeEmpty2, mine);

        int moreLost = showCards(findViewById(R.id.homeRow3), lost, 5, 5, false);
        findViewById(R.id.homeSection3).setVisibility(moreLost > 0 ? View.VISIBLE : View.GONE);

        int moreMine = showCards(findViewById(R.id.homeRow4), mine, 5, 5, false);
        findViewById(R.id.homeSection4).setVisibility(moreMine > 0 ? View.VISIBLE : View.GONE);
    }

    private void fillRowOrShowEmpty(int rowId, int emptyId, List<Report> reports) {
        ViewGroup row = findViewById(rowId);
        boolean empty = showCards(row, reports, 0, 5, false) == 0;
        row.setVisibility(empty ? View.GONE : View.VISIBLE);
        findViewById(emptyId).setVisibility(empty ? View.VISIBLE : View.GONE);
    }
}
