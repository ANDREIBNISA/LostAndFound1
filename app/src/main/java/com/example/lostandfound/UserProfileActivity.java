package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;


/**
 * Another person's profile. It opens when you tap the "Lost by / Found by" name on Item details,
 * or "Visit profile" in a chat. Below their details is a Message button that opens a chat with them.
 * Their reports and numbers come from the database (ReportStore), matched by their username.
 */
public class UserProfileActivity extends NoSlideActivity {

    public static final String EXTRA_USERNAME = "profileUsername";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        String username = getIntent().getStringExtra(EXTRA_USERNAME);
        if (username == null) {
            finish();
            return;
        }

        String displayName = ChatStore.displayNameOf(username);
        ((TextView) findViewById(R.id.userDisplayName)).setText(displayName);

        // When we only know the username, it is also the display name: show it once.
        TextView usernameText = findViewById(R.id.userUsername);
        if (displayName.equals(username)) {
            usernameText.setVisibility(View.GONE);
        } else {
            usernameText.setText(username);
        }

        // Their reports and numbers come from the database.
        ReportStore.loadAll(this, all -> showReports(ReportStore.byUsername(all, username)));

        findViewById(R.id.backArrow).setOnClickListener(v -> finish());
        findViewById(R.id.messageUserButton).setOnClickListener(v -> {
            ChatStore.Chat chat = ChatStore.findOrCreate(username);
            Intent open = new Intent(this, ChatActivity.class);
            open.putExtra(ChatActivity.EXTRA_USERNAME, chat.username);
            startActivity(open);
        });
    }

    /** Their numbers, then one copy of item_profile_card.xml per report (the newest first). */
    private void showReports(List<Report> theirs) {
        int found = 0;
        int returned = 0;
        for (Report report : theirs) {
            if (!report.lost()) {
                found++;
            }
            if (Report.RETURNED.equals(report.status)) {
                returned++;
            }
        }
        ((TextView) findViewById(R.id.userStats)).setText(
                theirs.size() + " Reports   " + found + " Found   " + returned + " Returned");

        ViewGroup list = findViewById(R.id.userReportsList);
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Report report : theirs) {
            View card = inflater.inflate(R.layout.item_profile_card, list, false);
            ((TextView) card.findViewById(R.id.profileCardName)).setText(report.itemName);
            ((TextView) card.findViewById(R.id.profileCardMeta)).setText(report.kind + "  •  " + report.reportDate());
            ((ImageView) card.findViewById(R.id.cardPicture)).setImageResource(ItemPictures.forName(report.itemName));
            // Their report cards open item details too.
            card.setOnClickListener(v -> ItemDetailsActivity.open(this, report));
            list.addView(card);
        }
        findViewById(R.id.userReportsEmpty).setVisibility(theirs.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
