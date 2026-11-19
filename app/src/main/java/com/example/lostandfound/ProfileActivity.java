package com.example.lostandfound;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Profile screen. The layout (content_profile.xml) and the card design (item_profile_card.xml)
 * are in XML. This class switches between the four icon tabs and makes one copy of the card
 * design per report you made, loaded from the database (ReportStore).
 */
public class ProfileActivity extends BaseActivity {

    private static final String[] TAB_TITLES = {"My reports", "Found items", "Returned items", "Saved"};

    private static final String[] EMPTY_MESSAGES = {
            "You have no reports yet.",
            "You have not found anything yet.",
            "Nothing has been returned yet.",
            "No saved items yet.",
    };

    private ViewGroup list;
    private TextView emptyMessage;
    private TextView tabTitle;
    private View[] tabs;
    private int chosenTab = 0;

    /** Your reports, split into the four tabs. Saved stays empty: saving items is not built yet. */
    private final List<List<Report>> tabReports = new ArrayList<>();

    @Override
    protected int currentNavId() {
        return R.id.navProfile;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setUpNavigation();

        list = findViewById(R.id.profileList);
        emptyMessage = findViewById(R.id.profileEmpty);
        tabTitle = findViewById(R.id.profileTabTitle);
        tabs = new View[]{
                findViewById(R.id.profileTab1), findViewById(R.id.profileTab2),
                findViewById(R.id.profileTab3), findViewById(R.id.profileTab4)
        };
        for (int i = 0; i < tabs.length; i++) {
            tabReports.add(new ArrayList<>());
            final int chosen = i;
            tabs[i].setOnClickListener(v -> showTab(chosen));
        }
        showTab(0);
        showAccount();

        onClickOpen(R.id.editProfileButton, R.id.navSettings);
        findViewById(R.id.closedReportsButton).setOnClickListener(v -> {
            toast("Closed reports are in the Previous reports list");
            openScreen(R.id.navStatus);
        });
    }

    /** Runs every time the screen comes into view, so the lists and numbers stay up to date. */
    @Override
    protected void onResume() {
        super.onResume();
        ReportStore.loadAll(this, all -> {
            for (List<Report> tab : tabReports) {
                tab.clear();
            }
            List<Report> mine = ReportStore.mine(this, all);
            for (Report report : mine) {
                if (!report.finished()) {
                    tabReports.get(0).add(report);          // My reports
                }
                if (!report.lost()) {
                    tabReports.get(1).add(report);          // Found items
                }
                if (Report.RETURNED.equals(report.status)) {
                    tabReports.get(2).add(report);          // Returned items
                }
            }

            ((TextView) findViewById(R.id.profileReportsCount)).setText(mine.size() + " Reports");
            ((TextView) findViewById(R.id.profileFoundCount)).setText(tabReports.get(1).size() + " Found");
            ((TextView) findViewById(R.id.profileReturnedCount)).setText(tabReports.get(2).size() + " Returned");
            showTab(chosenTab);
        });
    }

    /**
     * The logged-in account: the username in big letters, and the email as the contact.
     * There is only one name for now (the username from sign up), so the small username line
     * under it is hidden instead of showing the same word twice.
     */
    private void showAccount() {
        String me = AuthService.currentUsername(this);
        if (me.isEmpty()) {
            return;   // prototype mode or nobody logged in: keep the placeholder text
        }
        ((TextView) findViewById(R.id.profileDisplayName)).setText(me);
        findViewById(R.id.profileUsername).setVisibility(View.GONE);

        String email = AuthService.currentEmail(this);
        TextView contact = findViewById(R.id.profileContact);
        if (email.isEmpty()) {
            contact.setVisibility(View.GONE);
        } else {
            contact.setText("Contact: " + email);
        }

        String since = AuthService.memberSince(this);
        TextView sinceText = findViewById(R.id.profileMemberSince);
        if (since.isEmpty()) {
            sinceText.setVisibility(View.GONE);
        } else {
            sinceText.setText(since);
        }
    }

    private void showTab(int chosen) {
        chosenTab = chosen;
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setSelected(i == chosen);
        }
        tabTitle.setText(TAB_TITLES[chosen]);

        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<Report> reports = tabReports.get(chosen);
        for (Report report : reports) {
            View card = inflater.inflate(R.layout.item_profile_card, list, false);
            ((TextView) card.findViewById(R.id.profileCardName)).setText(report.itemName);
            String label = Report.RETURNED.equals(report.status) ? Report.RETURNED : report.kind;
            ((TextView) card.findViewById(R.id.profileCardMeta)).setText(label + "  •  " + report.reportDate());
            ((ImageView) card.findViewById(R.id.cardPicture)).setImageResource(ItemPictures.forName(report.itemName));
            card.setTag(report);   // onItemCardClick opens this report's details
            list.addView(card);
        }

        emptyMessage.setText(EMPTY_MESSAGES[chosen]);
        emptyMessage.setVisibility(reports.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
