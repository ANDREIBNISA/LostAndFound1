package com.example.lostandfound;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Item details: opens when you tap an item card. It loads that one report from the
 * database (ReportStore) and shows everything the person typed when they made it.
 */
public class ItemDetailsActivity extends BaseActivity {

    public static final String EXTRA_REPORT_ID = "reportId";
    public static final String EXTRA_KIND = "kind";

    /** Open the details page for one report. Any screen can call this. */
    static void open(Context from, Report report) {
        Intent intent = new Intent(from, ItemDetailsActivity.class);
        intent.putExtra(EXTRA_REPORT_ID, report.id);
        intent.putExtra(EXTRA_KIND, report.kind);   // so the right tab lights up straight away
        from.startActivity(intent);
    }

    private boolean isFound() {
        return Report.FOUND.equals(getIntent().getStringExtra(EXTRA_KIND));
    }

    @Override
    protected int currentNavId() {
        // The Items tab stays lit, on the Lost or the Found side.
        return isFound() ? R.id.navFound : R.id.navLost;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);
        setUpNavigation();

        findViewById(R.id.messageOwnerButton).setOnClickListener(v -> openScreen(R.id.navMessages));
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        String reportId = getIntent().getStringExtra(EXTRA_REPORT_ID);
        if (reportId == null) {
            finish();
            return;
        }
        ReportStore.load(this, reportId, report -> {
            if (report == null) {
                toast("This report is no longer there");
                finish();
            } else {
                show(report);
            }
        });
    }

    private void show(Report report) {
        String kind = report.lost() ? Report.LOST : Report.FOUND;
        ((TextView) findViewById(R.id.detailsKind)).setText(kind);
        ((TextView) findViewById(R.id.detailsName)).setText(report.itemName);
        ((ImageView) findViewById(R.id.detailsPicture)).setImageResource(ItemPictures.forName(report.itemName));

        ((TextView) findViewById(R.id.detailsWhere)).setText(report.location + "  •  " + report.itemDate);
        ((TextView) findViewById(R.id.detailsDescription)).setText(report.description);
        ((TextView) findViewById(R.id.detailsEmail)).setText("Email: " + report.email);
        ((TextView) findViewById(R.id.detailsMobile)).setText("Mobile number: " + report.mobile);
        ((TextView) findViewById(R.id.detailsAlternate)).setText("Alternative contact: " + report.alternateContact);

        // "Lost by:" then the person's name, underlined. Tapping it opens their profile.
        String username = report.username == null ? "" : report.username;
        ((TextView) findViewById(R.id.detailsByLabel)).setText(kind + " by:");
        TextView byUser = findViewById(R.id.detailsByUser);
        byUser.setPaintFlags(byUser.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        byUser.setText(ChatStore.displayNameOf(username));
        byUser.setOnClickListener(v -> {
            Intent open = new Intent(this, UserProfileActivity.class);
            open.putExtra(UserProfileActivity.EXTRA_USERNAME, username);
            startActivity(open);
        });
    }
}
