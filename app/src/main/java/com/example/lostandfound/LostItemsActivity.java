package com.example.lostandfound;

import android.os.Bundle;

/**
 * Lost items list. The screen design is in activity_lost_items.xml; the cards are copies of
 * card_lost.xml, one per lost report saved in the database.
 */
public class LostItemsActivity extends BaseActivity {

    @Override
    protected int currentNavId() {
        return R.id.navLost;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lost_items);
        setUpNavigation();
    }

    /** Runs every time the screen comes into view, so a report made a moment ago shows up. */
    @Override
    protected void onResume() {
        super.onResume();
        showItemList(Report.LOST);
    }
}
