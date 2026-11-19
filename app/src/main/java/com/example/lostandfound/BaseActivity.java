package com.example.lostandfound;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;


import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * The parts every screen after Login shares.
 *
 * Every screen has its own XML layout, and each layout comes in two versions:
 *  - res/layout       : portrait (phone held upright): header on top, bottom bar at the bottom
 *  - res/layout-land  : landscape (phone on its side): top bar and a left sidebar
 * Android picks the right one by itself when the phone is turned.
 *
 * The buttons that open other screens have the same ids in both versions
 * (navHome, navLost, ...), so the code here works for both.
 *
 * The item cards show the reports saved through ReportStore (Firestore). Each card is a copy
 * of one XML card design, filled in by showCards() below.
 */
public abstract class BaseActivity extends NoSlideActivity {

    /** Which button belongs to the screen you are on, for example R.id.navHome. */
    protected abstract int currentNavId();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /** Call this right after setContentView(...). */
    protected void setUpNavigation() {
        setUpScreenButtons();

        // Portrait: the avatar and name open your Profile. Landscape keeps opening Settings.
        boolean portrait = findViewById(R.id.bottomNav) != null;
        onClickOpen(R.id.profileRow, portrait ? R.id.navProfile : R.id.navSettings);
        showMyName();
        setUpItemsTabs();

        setUpMoreMenu();
        setUpSearch();
    }

    // ---------- Screen buttons: bottom bar (portrait) or sidebar (landscape) ----------

    private void setUpScreenButtons() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (bottomNav != null) {
            // Portrait: the bottom bar.
            Menu menu = bottomNav.getMenu();
            int tabId = portraitTabId();
            if (menu.findItem(tabId) != null) {
                bottomNav.setSelectedItemId(tabId);
            } else {
                // This screen has no tab of its own, so show all five as gray.
                ColorStateList gray = ColorStateList.valueOf(getColor(R.color.fi_nav_gray));
                bottomNav.setItemIconTintList(gray);
                bottomNav.setItemTextColor(gray);
            }
            bottomNav.setOnItemSelectedListener(item -> {
                openScreen(item.getItemId());
                return false;
            });
        } else {
            // Landscape: the sidebar. The current screen's button is turned the darker blue.
            int[] sidebarButtons = {
                    R.id.navHome, R.id.navLost, R.id.navFound, R.id.navReport,
                    R.id.navStatus, R.id.navMessages, R.id.navSettings
            };
            for (int id : sidebarButtons) {
                View button = findViewById(id);
                if (button != null) {
                    button.setSelected(id == currentNavId());
                    button.setOnClickListener(v -> openScreen(id));
                }
            }
        }
    }

    /**
     * Which of the five portrait tabs lights up on this screen. Lost items and Found items
     * are both the "Items" tab, Make a report belongs to "Reports", Settings to "Profile".
     */
    private int portraitTabId() {
        int id = currentNavId();
        if (id == R.id.navLost || id == R.id.navFound) {
            return R.id.navItems;
        }
        if (id == R.id.navReport) {
            return R.id.navStatus;
        }
        if (id == R.id.navSettings) {
            return R.id.navProfile;
        }
        return id;
    }

    /** The name next to the avatar (portrait header, landscape sidebar) is the logged-in username. */
    private void showMyName() {
        TextView name = findViewById(R.id.headerUsername);
        String me = AuthService.currentUsername(this);
        if (name != null && !me.isEmpty()) {
            name.setText(me);
        }
    }

    /** The Lost / Found tabs at the top of the portrait Items screens (the XML has them only in portrait). */
    private void setUpItemsTabs() {
        View lostTab = findViewById(R.id.itemsTabLost);
        View foundTab = findViewById(R.id.itemsTabFound);
        if (lostTab == null || foundTab == null) {
            return;
        }
        lostTab.setSelected(currentNavId() == R.id.navLost);
        foundTab.setSelected(currentNavId() == R.id.navFound);
        lostTab.setOnClickListener(v -> openScreen(R.id.navLost));
        foundTab.setOnClickListener(v -> openScreen(R.id.navFound));
    }

    /** The three dots in the portrait header: Settings and Log out. */
    private void setUpMoreMenu() {
        View moreButton = findViewById(R.id.moreButton);
        if (moreButton == null) {
            return;
        }
        moreButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenuInflater().inflate(R.menu.more_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                openScreen(item.getItemId());
                return true;
            });
            popup.show();
        });
    }

    // ---------- Search box (no real search yet: it opens the Lost items list) ----------

    private void setUpSearch() {
        EditText searchInput = findViewById(R.id.searchInput);
        View searchIcon = findViewById(R.id.searchIcon);
        if (searchInput == null) {
            return;
        }
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch(searchInput);
                return true;
            }
            return false;
        });
        if (searchIcon != null) {
            searchIcon.setOnClickListener(v -> runSearch(searchInput));
        }
    }

    private void runSearch(EditText searchInput) {
        String words = searchInput.getText().toString().trim();
        if (!words.isEmpty()) {
            toast("Searching for \"" + words + "\" (prototype: showing all lost items)");
        }
        hideKeyboard();
        openScreen(R.id.navLost);
    }

    // ---------- Opening screens ----------

    /** Open the screen that belongs to a button id such as R.id.navHome. */
    protected void openScreen(int navId) {
        Class<?> target = null;
        if (navId == R.id.navHome) {
            target = HomeActivity.class;
        } else if (navId == R.id.navProfile) {
            target = ProfileActivity.class;
        } else if (navId == R.id.navLost || navId == R.id.navItems) {
            target = LostItemsActivity.class;
        } else if (navId == R.id.navFound) {
            target = FoundItemsActivity.class;
        } else if (navId == R.id.navReport) {
            target = MakeReportActivity.class;
        } else if (navId == R.id.navStatus) {
            target = ReportStatusActivity.class;
        } else if (navId == R.id.navMessages) {
            target = MessagesActivity.class;
        } else if (navId == R.id.navSettings) {
            target = SettingsActivity.class;
        } else if (navId == R.id.navLogout) {
            logout();
            return;
        }

        if (target == null || target == getClass()) {
            return;
        }
        Intent intent = new Intent(this, target);
        // If that screen is already open further back, go back to it instead of stacking another copy.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
    }

    /** Back to the Login screen and forget every screen that was open. */
    protected void logout() {
        AuthService.logOut(this);   // ends the real login too, when Firebase is set up
        ChatStore.clear();          // the next person to log in starts with no chats
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /** Make the view with this id open a screen when tapped (does nothing if this layout has no such view). */
    protected void onClickOpen(int viewId, int navId) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> openScreen(navId));
        }
    }

    /**
     * Called by the item cards in the XML (android:onClick="onItemCardClick").
     * Every card carries the report it shows (see bindCard), so the details page opens that report.
     */
    public void onItemCardClick(View card) {
        Object tag = card.getTag();
        if (tag instanceof Report) {
            ItemDetailsActivity.open(this, (Report) tag);
        }
    }

    // ---------- Item cards filled from saved reports ----------

    /** True on the portrait layouts (they have the bottom bar), false on landscape. */
    protected boolean isPortrait() {
        return findViewById(R.id.bottomNav) != null;
    }

    /**
     * Fill a list with item cards, one copy of the XML card design per report.
     * It shows the reports from position "from", at most "count" of them, and gives back
     * how many it showed. In a row that is not full, invisible cards keep the shown ones
     * the same width as in a full row.
     *
     * @param tiles true for the small "Recent report" tiles on the portrait Home screen
     */
    protected int showCards(ViewGroup list, List<Report> reports, int from, int count, boolean tiles) {
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int shown = 0;
        for (int i = from; i < reports.size() && shown < count; i++) {
            Report report = reports.get(i);
            View card = inflater.inflate(cardDesign(report, tiles), list, false);
            bindCard(card, report);
            list.addView(card);
            shown++;
        }

        boolean isRow = list instanceof LinearLayout
                && ((LinearLayout) list).getOrientation() == LinearLayout.HORIZONTAL;
        if (isRow && shown > 0) {
            for (int i = shown; i < count; i++) {
                View spacer = inflater.inflate(tiles ? R.layout.tile_lost : R.layout.card_lost, list, false);
                spacer.setVisibility(View.INVISIBLE);
                list.addView(spacer);
            }
        }
        return shown;
    }

    /**
     * The Lost items and Found items lists. Portrait: one wide card under the other.
     * Landscape: rows of five small cards, each row a copy of row_cards.xml.
     */
    protected void showCardGrid(ViewGroup grid, List<Report> reports) {
        if (isPortrait()) {
            showCards(grid, reports, 0, reports.size(), false);
            return;
        }
        grid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int start = 0; start < reports.size(); start += 5) {
            ViewGroup row = (ViewGroup) inflater.inflate(R.layout.row_cards, grid, false);
            showCards(row, reports, start, 5, false);
            grid.addView(row);
        }
    }

    /**
     * The whole Lost items or Found items screen: load the saved reports, keep the open ones
     * of this kind, and show them (or the empty message when there are none).
     */
    protected void showItemList(String kind) {
        ReportStore.loadAll(this, all -> {
            List<Report> items = ReportStore.openOfKind(all, kind);
            showCardGrid(findViewById(R.id.itemsList), items);
            findViewById(R.id.itemsEmpty).setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    /** card_lost or card_found (Android picks the portrait or landscape version by itself). */
    private int cardDesign(Report report, boolean tiles) {
        if (tiles) {
            return R.layout.tile_lost;
        }
        return report.lost() ? R.layout.card_lost : R.layout.card_found;
    }

    /** Write one report's words and picture onto a copy of the card design. */
    protected void bindCard(View card, Report report) {
        TextView name = card.findViewById(R.id.cardItemName);
        TextView by = card.findViewById(R.id.cardItemBy);
        ImageView picture = card.findViewById(R.id.cardPicture);
        if (name != null) {
            name.setText("Item: " + report.itemName);
        }
        if (by != null) {
            by.setText((report.lost() ? "Lost by: " : "Found by: ") + report.username);
        }
        if (picture != null) {
            picture.setImageResource(ItemPictures.forName(report.itemName));
        }
        // The card remembers its report, so onItemCardClick knows what was tapped.
        card.setTag(report);
    }

    // ---------- Small helpers ----------

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
            }
            focused.clearFocus();
        }
    }
}
