package com.example.lostandfound;

import android.os.Bundle;

/**
 * Found items list. The screen design is in activity_found_items.xml; the cards are copies of
 * card_found.xml, one per found report saved in the database.
 */
public class FoundItemsActivity extends BaseActivity {

    @Override
    protected int currentNavId() {
        return R.id.navFound;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_found_items);
        setUpNavigation();
    }

    /** Runs every time the screen comes into view, so a report made a moment ago shows up. */
    @Override
    protected void onResume() {
        super.onResume();
        showItemList(Report.FOUND);
    }
}
