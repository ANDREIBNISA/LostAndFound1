# Lost and Found App (class prototype)

Android Studio project, Java. A lost and found prototype. There are two parts: a console version that uses simulated data (no database for now), and the Android app called "FoundIt", whose screens are all designed in XML. The student is new to Java, so explain with simple analogies, give complete files rather than snippets, and write explanations in English.

## Working rules

- Do not add Claude as a co-author, contributor, or "generated with" line to commits or pull requests.
- The student does their own commits and pushes. Only commit or push if they ask.
- The teacher requires the UI to be built in XML. Put everything you can see on screen in XML layouts (cards, table rows, chat rows, settings pages). Java only handles taps and opening the next screen. A repeated row or card may be copied by Java, but its design stays in XML (see the agreed UI plan).
- Do not run `git init` in a folder that already has a `.git`. A fresh `git init` earlier caused "unrelated histories" errors.
- Never put real credentials in the repo. A `config.properties` (git-ignored) with a committed `config.properties.example` is the plan for when a database is added later. The one exception is the Firebase client file `app/google-services.json`, committed on purpose (see "Firebase").
- Never paste or repeat tokens or passwords from the terminal in chat. Tell the student to revoke a token on GitHub if one was exposed.
- Look before deleting anything. Earlier, a text file was wrongly called a folder.
- Ask before fixing typos copied from the student's designs (see "Open decisions").

## Claude plugin: Matt Pocock's skills

Claude Code uses the plugin "Skills For Real Engineers" by Matt Pocock (source: `github.com/mattpocock/skills`, version 1.2.3). Its skills are named `mattpocock-skills:<skill>`. The ones that fit this project are `diagnosing-bugs`, `tdd`, `code-review` and `resolving-merge-conflicts`. Load `mattpocock-skills:writing-for-agents` before editing this file.

- The working rules above win over any skill. The skills are written for professional teams, so where a skill and a rule disagree, follow the rule: the student commits and pushes, explanations stay simple, and the UI stays in XML.
- The plugin is installed per PC for the Windows user, outside the repo, so each PC needs its own install. It was installed on the school PC (Windows user `SHS PC`) on 2026-11-12.
- Install it with `claude plugin install skills-for-real-engineers@anthropic-plugin-directory`. The Anthropic Directory lists it under that name, and `mattpocock-skills` is not found as an install name. The desktop app has no `claude` terminal command, so run the app's own `claude.exe`: in PowerShell, `Get-Process claude | Select-Object Path` shows it under `AppData\Local\Claude-Data`.

## Where things live

- Console Java classes and the JUnit test: `app/src/test/java/com/example/quarter2/minipeta3/` (package `com.example.quarter2.minipeta3`). Do not put these in `src/main`.
- Android screens: Java in `app/src/main/java/com/example/lostandfound/`, layouts in `app/src/main/res/layout/` (portrait) and `app/src/main/res/layout-land/` (landscape). Android only runs Activities from `src/main`, so these are the exception to the rule above.
- `app/src/test/java/com/example/quarter2/TestRunInstruction` is a plain text file with the terminal steps for running the console version. Keep it.

Note: the assignment slide says `com/example/systemname/quarter2/minipeta3`. The student chose `com.example.quarter2.minipeta3` for now. Do not rename the package unless asked.

## Assignment technical requirements for the console code (must keep)

1. **Test directory only.** All console class files and test scripts go in the minipeta3 test folder above.
2. **Scanner Golden Rule.** Feature classes must never write `new Scanner(System.in)`. Every feature method takes a `Scanner` parameter (for example `runFeature(Scanner scanner, SimulatedData data)`). Only `ConsoleLauncher.main` creates a Scanner on `System.in`.
3. **Echo all inputs.** Print each value right after reading it (`int choice = ...; System.out.println(choice);`).
4. **Automated integration test.** One central JUnit `@Test` file (`LostAndFoundFlowTest`) runs the whole program flow start to finish.
5. **Dynamic test generation.** The test builds the keystroke sequence with a `StringBuilder`, `while` loops and `if / else` statements.
6. **Stream conversion.** The generated string goes into a `ByteArrayInputStream`, which feeds the `Scanner` that launches the main menu class (`MainMenu`).

## Current console code

- `Item` : one report (postID, itemName, itemStatus lost/found/claim, itemHolder, itemOwner, itemCategory, itemDescription, itemLocation, reportDate, contactInfo, matchScore).
- `SimulatedData` : in-memory list of items with 3 sample posts, `add`, `getAll`, `findById`. This is the stand-in for a database.
- `MainMenu` : main loop (1 Reported items, 2 Search items, 3 Exit).
- `ViewItemsFeature` : prints the list, then a sub-menu to add or claim an item.
- `ReportItemFeature`, `ClaimItemFeature`, `SearchItemFeature` : the individual features.
- `ConsoleLauncher` : `main` that starts `MainMenu` on the real keyboard.
- `LostAndFoundFlowTest` : the integration test.

Data is in memory only and resets every run. The Android screens do not use any of this code. Keep the console code and the test working.

## Running the console version

Android Studio's run arrow cannot run `main` from the test folder (error: `SourceSet with name 'unitTest' not found`). Run from a terminal in `app/src/test/java` instead. On Windows PowerShell, borrow Android Studio's JDK first:

```
$env:Path += ";C:\Program Files\Android\Android Studio\jbr\bin"
javac -d ..\..\..\..\lf-out com\example\quarter2\minipeta3\ConsoleLauncher.java
java -cp ..\..\..\..\lf-out com.example.quarter2.minipeta3.ConsoleLauncher
```

Recompile with `javac` after any code change. `lf-out/` is build output, git-ignored in the root `.gitignore`. Run the integration test by right-clicking `LostAndFoundFlowTest` in Android Studio, or `gradlew :app:testDebugUnitTest`.

## FoundIt app: Worksheet 5 UI prototype (current task)

Source: the student's PDFs "uhh yeah worksheet number 5.pdf" (7 pages) and "app icons.pdf", both in their Downloads folder (not in the repo). The goal is a complete UI in XML where every button works and changes screens. There is no backend, database or real login: all names, items and reports are placeholder text. This replaced the earlier Mini PETA 1 sample screens (login, home, lost/found list).

Design pages: 1 Login (landscape), 2 Home (landscape), 3 Home as a portrait phone mock (header with avatar and search, bottom bar), 4 Make a report, 5 Report status, 6 Messages, 7 Settings (all landscape).

### Agreed UI plan before Firebase (settled with the student 2026-11-18)

The UI was finished before Firebase. Real accounts go through Firebase, with email and password as the main sign-in. It was built in three steps; the student ran the app after each step and said what to change.

Rules for all steps:

- Landscape keeps its sidebar layout (it is for tablets and desktops). The changes below are portrait only, except Profile and Settings, which work in both.
- A repeated row or card is one small XML design (`item_*.xml`) that Java copies once per placeholder item. The student approved this because a database will need it. Teacher check pending: ask whether this counts as "XML for everything".
- Items, reports, chats and the header name come from the real account and database (see "Firestore reports" and "Account, chats and header"). Settings values other than Account info, and the profile information lines, are still placeholders.
- The student will send new sample screens later. Settings contact values stay as they are until then. For each screen Claude designs, ask the student how it should look.

All three steps are built and `assembleDebug` passes (2026-11-19). Claude has never seen the app running. The student ran an earlier build on a real phone (USB debugging) and sent the feedback that is now built in (photos, more examples, new-user messages, other people's profiles, display name first, no slide animation). Newer changes may still need small layout fixes, so ask the student what they see.

Handoff, where things stand (2026-11-19, end of day):

- `sample-screens` on GitHub (`a6ea047`) holds all the UI work, the Firebase email sign-in and the real `google-services.json`. The student's Firebase project (Spark free plan) has Email/Password switched on and the Android app `com.example.lostandfound` registered. The student has not tested sign up and log in yet and said they will test later, so ask what they see.
- Done since the plan: placeholder photos and example items, Messages rework (`ChatStore`, `+` new message, full-screen chat, profile-picture drop-down with Block), other people's profiles, no slide animation. See "What the buttons do".
- Reports and items are saved in Firestore (built 2026-11-19, see "Firestore reports" under Firebase). The placeholder example items are gone: the student chose real data only, so lists start empty. The student still has to create the Firestore database and publish `firestore.rules` in the console (steps in `FIREBASE_SETUP.md`); ask whether they did and what they see.
- Next, in the order the student is likely to ask: fix whatever they see on the phone, in sign-in or in saving reports; replace the umbrella photo if its license is bad (`PHOTO_CREDITS.md`); the student's new sample screens (Settings contact values); teacher check on Java copying XML designs; then Firestore for messages (replacing `ChatStore`); then Google sign-in. The phone example photo is a dated Samsung; swap it only if the student asks.
- The student wants short, plain answers and at most five questions at a time. Tell them when heavy work starts so they can raise the effort level.

Step 1, portrait navigation (built):

- Bottom bar: Home | Items | Messages | Reports | Profile. Settings and Log out are in the three-dots menu. Ids: `navHome`, `navItems`, `navMessages`, `navStatus` (Reports), `navProfile`.
- Items: Lost and Found screens with a Lost / Found tab strip (`include_items_tabs.xml`).
- Reports (`content_report_status.xml`, portrait): "Make a report" button on top, current reports as cards with a three-dots menu (Mark as found, Edit report, Delete), a "Previous reports" row that starts closed, and the empty message "You currently don't have reports right now." with a "Create a report" button when no current report is left (delete them all to see it). Design: `item_report.xml`.
- Profile (`ProfileActivity`, both orientations): avatar, username, name, Reports / Found / Returned numbers, plain information lines, Edit profile (opens Settings) and Closed reports buttons, four icon tabs (My reports, Found items, Returned items, Saved) over cards from `item_profile_card.xml`. Saved is empty on purpose to show the empty message.

Step 2, Settings rewrite (built, both orientations), following the student's sample pictures in our colors. The contact boxes have only hint text, because the student said the sample values were wrong and will send new samples:

- Keep the five tabs. The Account page scrolls: Account info (Display name, Username, Email with a Verified tag, each with a pencil icon), Login Methods (Passkey with a Manage button, Password), Personal (Birthday, Gender, Language; no Age Group), Contact information, then Social networks as alternative contacts (Facebook, X, Instagram, Messenger, label above a white box). One "Save changes" button at the bottom that only shows a message.
- Login Methods stays plain information lines.

Step 3, the rest (built; what was done is listed in "What the buttons do"):

- Sign up: every box is required except Contact details (it can be set later in Settings). Login: "Log in to FoundIt" shows a message when a box is empty, otherwise opens Home. Google and MCS buttons show "not ready yet" (see "Account, chats and header"). Making a report step 1: every box must be filled.
- New screens designed by Claude: Making a report steps 2 and 3, item details, and Forgot password (stays a message for now).
- Messages: portrait chat opens full screen with a Back arrow; add a typing box and Send button (Send adds a bubble); add example sentences to the bubbles.
- Grammar fixes approved: "Don't have an account?", "Log in to FoundIt", "Log in with Google", "Log in with MCS Email account", "Click here to log in!", "Alternative contacts", "Two-step verification", "Ex." everywhere. Joke item names stay. Rename the app to "FoundIt" (`app_name` in `strings.xml`).
- `UI_QUESTIONS.md` was deleted: its questions are settled in this plan.

Firebase sign-in (set up 2026-11-19):

- `AuthService` is the one class that talks to Firebase Auth: `logIn`, `signUp` (keeps the username as the display name, then signs out so the person logs in on purpose), `sendPasswordReset`, `logOut`, `isLoggedIn`. Screens call only it. `isReal()` is false when Firebase is not configured, and then every method just succeeds, which is the old prototype behaviour.
- Gradle: the Firebase BoM, `firebase-auth` and `firebase-firestore` are dependencies (`gradle/libs.versions.toml`). The `com.google.gms.google-services` plugin is applied in `app/build.gradle.kts` only if `app/google-services.json` exists, so the project builds without it. Checked: it builds with a dummy file on AGP 9.2.1, and without one.
- `app/google-services.json` (the real Firebase file) is committed on purpose. The student decided this on 2026-11-19 so the school lab PC gets it through git; the repo is public, they were told, and they said they do not mind. It is a client config, not a password. Do not untrack it or put it back in `.gitignore` unless the student asks. Never paste its contents or any key into chat. If the key ever needs to be replaced, make a new one in the Firebase console (Project settings, Your apps) and download a new file.
- The Firebase app is registered under the package name `com.example.lostandfound`, which is the `applicationId` in `app/build.gradle.kts`. Renaming the `applicationId` later means registering a new Android app in Firebase and downloading a new `google-services.json`. The project is on the free Spark plan; Cloud Storage (real photo uploads) may need the paid Blaze plan, so check before promising photo uploads.
- Only emails can sign in (the login and sign-up boxes show a message for a username or mobile number when Firebase is on). Google and MCS login only show "not ready yet" when Firebase is on (prototype mode still opens Home).
- Next, when the student asks: Firestore for messages (replacing `ChatStore`), then Google sign-in (needs the SHA-1 in Firebase).

Firestore reports (built 2026-11-19, the student chose: reports and items first, no photos, no example items):

- `ReportStore` is the one class that talks to Firestore, the same idea as `AuthService`: `loadAll`, `load(id)`, `submit`, `setStatus`, `delete`, plus list filters `mine`, `byUsername`, `openOfKind`. `Report` is one document in the `reports` collection (public fields for Firestore; helper methods avoid `get`/`is` names so Firestore does not save them). In prototype mode (`AuthService.isReal()` false) reports live in a list in memory.
- Reports need a real email login: `ReportStore` shows "Log in with your email..." when nobody is logged in. The username on cards is the Firebase display name from sign up (`AuthService.currentUsername`).
- All loading is done once per screen in `onResume`, with the filtering in Java, so no Firestore index is needed. Screens refresh when they come back into view.
- `firestore.rules` (repo root) is the security rules the student pastes into the console: logged-in people read, only the owner changes or deletes. Changing who may read or write means changing that file and asking the student to publish it again.
- Status words: a lost report starts "Not Found", a found report starts "Found". The Reports three-dots menu has Mark as found (lost reports only), Mark as returned (moves it to Previous reports), Edit report (not built yet, shows a message) and Delete (asks first).
- Not saved yet: photos (Storage may need Blaze), date of birth and Settings values, the Saved tab, messages.

Account, chats and header (2026-11-19, after the student tested log in):

- The header name (`headerUsername` in `include_header.xml` and the landscape `include_sidebar.xml`) shows the logged-in username, set in `BaseActivity.showMyName()`. Profile shows the username, the email as Contact and "Member since" from the account; Settings Account info fills Display name, Username and Email. There is one name only (the sign-up username), so Display name and Username are the same.
- With Firebase on, the Google and MCS buttons show "not ready yet, log in with your email", because letting someone in without an account left every list empty.
- `ChatStore` has no example chats or people any more. Messages starts with "No messages yet. Tap + to message someone." (`chatsEmpty`); landscape hides `conversationPanel` while there is no chat. Chats live only in memory on one phone and are cleared on log out, so the other person never receives them until messages move to Firestore.

The sections below describe the app as it was before this plan; where they disagree with the plan, follow the plan.

### How the app is built

- One Activity per screen. `LoginActivity` is the launcher. The others extend `BaseActivity`: `HomeActivity`, `LostItemsActivity`, `FoundItemsActivity`, `MakeReportActivity`, `ReportStatusActivity`, `MessagesActivity`, `ProfileActivity`, `SettingsActivity`, `ReportStep2Activity`, `ReportStep3Activity`, `ItemDetailsActivity`. `SignUpActivity`, `ChatActivity` (a full-screen conversation) and `NewMessageActivity` extend `AppCompatActivity` because they have no bottom bar. `ChatStore` is the in-memory stand-in for the chat database (starts empty, forgotten on log out; Firestore replaces it later) and `ChatHelper` draws the bubbles and makes Send work. All are registered in `AndroidManifest.xml`. There is no `MainActivity` any more.
- `BaseActivity` holds what every screen shares: the sidebar (landscape) or bottom bar (portrait), the three-dots menu, the search box, `openScreen(int navId)` (uses `CLEAR_TOP | SINGLE_TOP | NO_ANIMATION` so screens are not stacked twice), `logout()`, and `onItemCardClick` (called from XML with `android:onClick`).
- Every screen has two layouts with the same file name: `res/layout/` is portrait, `res/layout-land/` is landscape. Android picks the right one when the phone turns, so the app is not locked to one orientation. `activity_login.xml` exists only in `layout/` and works for both.
- Naming: `activity_X.xml` is the screen frame (header or top bar and sidebar, plus an `<include>` of the content), `content_X.xml` is the screen body, `card_lost.xml` / `card_found.xml` are item cards (wide in portrait, small squares in landscape), `tile_lost.xml` is the portrait "Recent report" tile, `include_header.xml` is the portrait header, `include_top_bar.xml` and `include_sidebar.xml` are landscape only, and `settings_pages.xml` holds the five Settings pages for both orientations.
- Buttons that open screens: `navHome`, `navLost`, `navFound`, `navReport`, `navStatus`, `navMessages`, `navSettings` are the landscape sidebar buttons. The portrait bottom bar (`menu/bottom_nav_menu.xml`) has `navHome`, `navItems`, `navMessages`, `navStatus` (Reports) and `navProfile`; `BaseActivity.portraitTabId()` decides which tab lights up (Lost and Found light Items, Make a report and its steps light Reports, Settings lights Profile). `navSettings` and `navLogout` are in `menu/more_menu.xml` (portrait three dots). Other important ids: `bottomNav`, `moreButton`, `profileRow`, `searchInput`, `searchIcon`, `loginButton`, `googleLoginButton`, `mcsLoginButton`, `forgotPasswordText`, `signUpText`, `moreItems1` to `moreItems4`, `itemNameInput`, `lostItemCheck`, `foundItemCheck`, `importDetailsButton`, `nextStepButton`, `reportTable`, `selectAllCheck`, `chatList`, `newMessageButton`, `chatTitle`, `chatUsername`, `chatAvatar`, `chatMessages`, `chatInput`, `sendButton`, `cardPicture`, `cardItemName`, `cardItemBy`, `tabAccount` to `tabOther`, `pageAccount` to `pageOther`, `logoutButton`. Java does null checks because some ids exist in only one orientation.
- Colors are in `values/colors.xml` (`fi_*` names, sampled from the design). Shared styles are `FoundIt.*` in `values/themes.xml`. Portrait uses the same palette as landscape, not the brighter blue of the page-3 mock.
- Buttons are `androidx.appcompat.widget.AppCompatButton` with the `FoundIt.Button` style (it sets `backgroundTint` to `@null`). With the MaterialComponents theme a plain `<Button>` with its own `android:background` gets painted over by the theme color.
- Icons: vector drawables for the magnifier, arrows, avatar, bottom bar icons, Google G, three dots and checkbox. `drawable-nodpi/` holds `login_building.jpg` (extracted from the worksheet PDF), `school_logo.png` and the four icon PNGs from the student (`icon_menu_bars.png`, `icon_more_three_dots.png`, `icon_search_png.png`, `icon_settings_gear.png`). The PNGs have white backgrounds and are not used yet.
- `targetSdk` is 36, so the app draws behind the status bar. The screen roots use `android:fitsSystemWindows="true"`.

### What the buttons do

- Login: "Log in to FoundIt" needs both boxes filled. With Firebase set up (`app/google-services.json` present) it checks the email and password for real through `AuthService`; without it (prototype mode) it opens Home. The Google and MCS buttons show "not ready yet" when Firebase is on, and open Home in prototype mode. "Forgot password" emails a reset link when Firebase is on, otherwise shows a message. "Sign up" opens the Sign up screen. Logging out signs out of Firebase. See "Firebase" below.
- Sign up: date of birth, username, email or mobile number and password are required; Contact details are optional. "Create Account" returns to Login with a message.
- Sidebar (landscape) and bottom bar (portrait) open the matching screens. The avatar opens Profile in portrait and Settings in landscape.
- Search (Enter or the magnifier) shows a message and opens Lost items.
- Home: "High priority searches" shows the newest open lost items, "Recent report" your own newest reports (portrait 2 cards and 2 tiles, landscape rows of 5; rows 3 and 4 hide when empty). "More items" opens Lost items or Reports.
- Lost items and Found items: one card per open report of that kind, from Firestore. Landscape groups them in rows of five (`row_cards.xml`, half-empty rows padded with invisible cards). Empty lists show `itemsEmpty`.
- Item cards (Home, Items, Profile) carry their `Report` as the view tag; `onItemCardClick` opens Item details with the report id, which loads it and shows the name, picture, Lost/Found by, place and date, description, email, mobile, alternative contact, "Send a message" (opens Messages) and Back.
- Make a report: every box must be filled and Lost or Found ticked, then "Next Step" opens step 2 (description, category, date, photo; the photo box only pretends) and step 3 (review lines with Back and "Submit report"). The typed words travel inside the Intent. Submit saves the report through `ReportStore`, then returns to Home and opens Reports.
- Reports: your own reports; current ones as `item_report.xml` cards, Returned or Closed ones under Previous reports. Landscape shows them in the table, one `row_report_table.xml` per report, with the "tick all" box.
- Messages: the list rows are copies of `item_chat_row.xml`, one per chat in `ChatStore`: display name first, then the username, then the latest message as the preview ("You: ..." or "Maria: ..."). The chat with the newest message is on top. The round + button on the right of the title opens `NewMessageActivity` (type a username and a first message) so you can message a new user; a new user shows their username as the display name until they reply. Landscape shows the conversation on the right of the list; portrait opens a tapped chat full screen with a Back arrow (`ChatActivity`). Sent messages live in `ChatStore` only while the app is open.
- Item cards: `BaseActivity.showCards()` / `showCardGrid()` copy `card_lost.xml`, `card_found.xml` or `tile_lost.xml` once per report and `bindCard()` writes the name, "Lost by:" / "Found by:" user and picture into `cardItemName`, `cardItemBy` and `cardPicture`.
- Item photos: 26 small placeholder photos from Wikimedia Commons are in `drawable-nodpi/` as `photo_*.jpg` (credits and licenses in `PHOTO_CREDITS.md`). `ItemPictures.forName(itemName)` picks the photo that matches a name, and cards, Item details and Profile lists use it; names with no photo get the gray frame, and ID or library cards get the small drawn `pic_card.xml`. The student allowed downloading from the web for this prototype. Wikimedia rate-limits fast downloads (HTTP 429), so pause a few seconds between requests.
- Profile: the tabs show your reports from Firestore (My reports = open ones, Found items = found reports, Returned items = status Returned, Saved = always empty), and the Reports / Found / Returned numbers are counted from them. The name and username lines are still placeholders.
- Other people's profiles: on Item details, the underlined name after "Lost by:" opens `UserProfileActivity` (display name, username, Message button below, and their reports and numbers from Firestore, matched by username). `ChatStore.displayNameOf()` just returns the username for now (there is no list of people). In a conversation, tapping the other person's picture (`chatAvatar`) opens a drop-down with Visit profile, Block (or Unblock) and Cancel (`menu/chat_avatar_menu.xml`, `ChatHelper`). A blocked chat keeps its row, shows "You blocked this user" and has its typing box turned off. A chat with no messages stays out of the list.
- Screen changes have no slide animation, so tapping a tab does not look like pressing Back. Every screen extends `NoSlideActivity`, which switches the transitions off in code (`overrideActivityTransition` on Android 14 and newer, `overridePendingTransition` before that); the theme also uses the empty `FoundIt.NoAnimation` window style. The theme alone was not enough on newer Android. New screens must extend `NoSlideActivity` (or `BaseActivity`).
- Profile and chat headers show the display name first (bold), then the username. The header bar shows the logged-in username.
- Settings: the five tabs switch pages. The Account page has pencils that turn a line into an editable box, a Gender pick, a Language drop-down and a "Save changes" button that only shows a message. "Log out" is under "Other settings" and returns to Login.

### Open decisions

- Grammar fixes from the worksheet typos were approved and applied. The joke item names stay.
- Claude designed these screens in the style of the samples, because the PDF does not have them: Lost items, Found items, all portrait screens except Home, Reports, Profile, report steps 2 and 3, Item details. For each one, ask the student how it should look.
- The student will send new samples; the contact values in Settings wait for them.
- Teacher check pending: whether Java copying an XML row design counts as "XML for everything".

### Tools

- Read cannot open PDFs on these PCs (no `pdftoppm`) and Python is only the Microsoft Store stub. Render PDF pages to PNG with Windows' built-in `Windows.Data.Pdf` API from PowerShell. Pictures embedded in a PDF can be pulled out by decoding their image streams with .NET.
- Gradle works from Claude's shell on the home PC, but only with a smaller heap because of low RAM: `./gradlew :app:assembleDebug --no-daemon "-Dorg.gradle.jvmargs=-Xmx1024m -XX:MaxMetaspaceSize=384m"` with `JAVA_HOME` set to `C:\Program Files\Android\Android Studio\jbr`. A git worktree needs its own git-ignored `local.properties` (copy it from the main folder).

## Picking this up on another PC

1. In the project folder run `git fetch`, `git switch sample-screens`, `git pull`. The real `app/google-services.json` comes with the pull, so Firebase works without extra setup. If the pull complains about untracked `lf-out/` files, move the `lf-out/` folder aside and pull again (see Git notes).
2. Check `git config user.name` and `git config user.email` before committing (see Git notes).
3. In Android Studio let Gradle sync, then run `LostAndFoundFlowTest` (or `gradlew :app:testDebugUnitTest`) and confirm both tests pass: `fullProgramFlow` and `badMenuInputDoesNotCrash`.
4. Run the app (a real phone is lighter than the emulator, see the emulator notes) and check the screens in portrait and landscape.
5. Install the Claude plugin if this PC does not have it yet (see "Claude plugin: Matt Pocock's skills").

The emulator and `.android/avd` folder do not travel with the repo.

## Progress so far

Done:

- All eight FoundIt screens built in XML for portrait and landscape, with working navigation (commit `19fdad0` on `sample-screens`). The student ran it and said it works.
- Icons renamed to valid names and moved to `drawable-nodpi/`. The login building photo was extracted from the worksheet PDF.
- Earlier work: `AndroidManifest.xml` repaired, the purple app-name banner removed (theme parent `Theme.MaterialComponents.DayNight.NoActionBar` in both `values/themes.xml` and `values-night/themes.xml`), stale `androidTest/.../myapplication/ExampleInstrumentedTest.java` deleted (the `lostandfound` one stays), `lf-out/` class files removed from git tracking.
- Console version: `MainMenu` and `ViewItemsFeature` catch `NumberFormatException` for non-numeric menu input, print "Please type a number." and show the menu again, with a second test `badMenuInputDoesNotCrash`. Checked by hand with `javac`/`java`; the Gradle run of the new test is not confirmed yet.
- `./gradlew :app:assembleDebug` passes on the home PC.

Not done yet:

- `config.properties.example` still has what looks like a real Supabase host and username. Replace them with placeholders.
- Run the new screens on a phone or emulator and fix what looks wrong. `gradlew :app:testDebugUnitTest` passes (both console tests, 2026-11-18).
- Firebase: the sign-in code is written and builds (see "Firebase" in the UI plan section). The student made the Firebase project, switched on Email/Password and added the Android app (`com.example.lostandfound`, the Spark free plan); the real `app/google-services.json` is committed. The student said they will test later; ask whether sign up and log in work. Reports and items are saved in Firestore (see "Firestore reports"). Firestore for messages and Google sign-in are not started. Do not add them unless the student asks.
- Optional, only if asked: using the school logo, moving text to `strings.xml`.

## XML explanation (given in chat, not saved to a file)

The student asked for a detailed explanation of how XML works and what it did for the project, and it was given in chat. If they want it again or saved as a file (for example `XML_EXPLANATION.md`), cover: tags and nesting, ViewGroups (like `LinearLayout`) versus Views (like `Button`), `layout_width`/`layout_height`, `android:id` and `findViewById`, how the manifest registers the Activities, how `layout` and `layout-land` give two versions of one screen, and how XML describes what is on screen while Java decides what happens on a tap. Use simple analogies.

## Git notes

- Remote: `https://github.com/ANDREIBNISA/LostAndFound1.git`.
- Work is on the branch `sample-screens`. On another PC: clone the repo (if it is not there yet), then `git fetch` and `git switch sample-screens`.
- `config.properties` and `local.properties` are git-ignored and will not come along; Android Studio creates `local.properties` on each machine.
- Pushing over HTTPS needs a valid GitHub login. If git says "Invalid username or token", run `gh auth setup-git` once so git uses the GitHub CLI login.
- Identity: commits are authored as `Andrei`. On the home PC the repo config says `Andrei <andreisalew2010@gmail.com>`. Older notes said `peejaysale001@gmail.com`; confirm which the student wants. The global `~/.gitconfig` on the second PC says `clyde` with a school email, so check `git config user.name` and `git config user.email` before committing on a new machine. GitHub only shows the student's profile on a commit if the commit email is added and verified under GitHub Settings, Emails.
- Never force-push without the student's yes. `git push --force-with-lease` was used once, with their approval, to fix the author of a commit.
- If `git rebase` or `git pull` stops with "untracked working tree files would be overwritten" for `lf-out/`, move the `lf-out/` folder aside (it is regenerated by `javac`) and retry.
- Claude writes its work in a worktree under `.claude/worktrees/` on its own branch, then moves it into `sample-screens` in the main folder with `git merge --ff-only <branch>`. A Claude session cannot Write files into the main folder (a hook blocks it) but can run git there. Commit and push only when the student asks.
- The branches `sample-screens-ui` and `firebase-setup` are merged into `sample-screens`, and the old `sample-screens-work` is not needed. Check each one, then they can be deleted.

## Emulator notes

- The home PC has about 7 GB of RAM. The Pixel 6 emulator has crashed Android Studio on it, and games or Discord running at the same time make it worse. The AVD's `hw.ramSize` was lowered from 2048 to 1536 (backup: `config.ini.bak`). A real phone with USB debugging is the lighter option. Close other heavy programs before running the emulator.
- If the emulator says "already running" or sits at `offline` in `adb devices`, a leftover `qemu-system-x86_64` / `emulator` process is still alive. End it in Task Manager, run `adb kill-server`, or use Device Manager, then Cold Boot Now.
- The second PC has about 15 GB of RAM. Its first emulator ran as `qemu-system-i386` (a 32-bit image) and sat at `offline` for about 30 minutes. It was replaced. Use an x86_64 system image from the Recommended tab (API 34 or 35).
- Emulators (AVDs) live in `C:\Users\<user>\.android\avd\`, outside the repo, so each PC needs its own.
- To see the screens: pick the emulator in Android Studio's device dropdown with `app` selected, then press the green Run arrow. The app opens on Login. Rotate the emulator to see the other layout.
