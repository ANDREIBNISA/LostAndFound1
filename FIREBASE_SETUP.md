# Firebase setup for FoundIt

The app code is ready for Firebase sign-in (email and password). One part only you can do: make a
Firebase project with your Google account and put one file into the project. It takes about 10 minutes.

**Until you do, the app still runs in prototype mode.** Any filled-in login opens Home and no account
is saved, exactly like before. Nothing breaks.

## What you do

1. **Make the project.** Go to <https://console.firebase.google.com>, sign in with your Google account,
   and press **Create a project**. Name it `FoundIt`. Google Analytics is not needed, so you can turn it off.

2. **Add the Android app to it.** On the project page press the Android icon (the green robot).
   - **Android package name:** `com.example.lostandfound` (type it exactly)
   - **App nickname:** `FoundIt` (optional)
   - **SHA-1:** leave empty for now. It is only needed later for "Log in with Google".

3. **Download the file.** Press **Download google-services.json**.
   Put it in the `app` folder of the project, so the path is
   `LostAndFound1\app\google-services.json`, next to `build.gradle.kts`.
   You can skip the other steps Firebase shows you (the Gradle ones are already done).

4. **Turn on email sign-in.** In the Firebase console open **Build, then Authentication**, press
   **Get started**, choose **Email/Password**, switch on the first switch (Email/Password), and press **Save**.

5. **Run the app** (Android Studio, then Sync Project with Gradle Files, then Run).
   - Press **Click here to Sign up!**, fill every required box with a real-looking email and a password of at
     least 6 characters, and press **Create Account**.
   - Log in with that email and password. You should land on Home.
   - In the Firebase console, **Authentication, then Users** should list your new account.

## What works with Firebase on

| Screen | What it does |
| --- | --- |
| Log in | Checks the email and password. Wrong ones show a message. |
| Sign up | Makes a real account (email and password). The username is kept as the account's display name. |
| Forgot password | Type your email in the first box, then tap it: Firebase emails a reset link. |
| Log out | Ends the real login. Opening the app again while logged in goes straight to Home. |

## Turn on the database (Firestore) for reports

Reports are saved in Firestore, Firebase's database. It is free on the Spark plan. Do this once:

1. In the Firebase console open **Build, then Firestore Database**, and press **Create database**.
2. Pick a location near you (for example `asia-southeast1`, Singapore) and press **Next**.
   The location cannot be changed later.
3. Choose **Start in production mode** and press **Create**.
4. Open the **Rules** tab. Delete what is there, paste everything from the file `firestore.rules`
   (in the project folder, next to this file), and press **Publish**.
5. Run the app, **log in with your email**, and make a report (Make a report, steps 1 to 3, Submit report).
   - It shows up under Reports, on Home, in Lost items or Found items, and on your Profile.
   - In the Firebase console, **Firestore Database, then Data** shows it in the `reports` collection.

| Screen | What it does with the database |
| --- | --- |
| Make a report, step 3 | "Submit report" saves the report under your account. |
| Home | "High priority searches": the newest lost items. "Recent report": your own newest reports. |
| Lost items, Found items | Every open lost or found report from everyone. |
| Item details | Everything typed in the report: place, date, description and contact details. |
| Reports | Your reports. The three dots: Mark as found, Mark as returned (moves it to Previous reports), Delete. |
| Profile | Your reports in the tabs, and your Reports / Found / Returned numbers. |
| Someone else's profile | Their reports and numbers. |

Reports can only be seen by people who are logged in with an email. "Log in with Google" and
"Log in with MCS" do not make a real login yet, so after those the lists stay empty and show a message.

## What does not work yet

- **Log in with Google and Log in with MCS Email account** still just open Home. Real Google sign-in needs
  your app's SHA-1 added in Firebase and a few more steps. Say when you want it.
- **Only emails can sign in.** A mobile number or a username in the login box shows "Please log in with your
  email address".
- **Photos are not saved** with a report. Real photo uploads need Firebase Storage, which may need the paid
  Blaze plan. The item name still picks a placeholder photo.
- **Edit report** and the **Saved** tab on Profile are not built yet.
- Date of birth, Settings, the profile name lines and messages are still placeholders. Messages
  (replacing `ChatStore`) can move to Firestore next.

## Good to know

- `google-services.json` **is** committed to git, so another PC (like the school lab) gets it with a normal
  `git pull`. The repo is public, so anyone can read it. It is a client config, not a password, but if you
  ever want a fresh one, download a new file in the Firebase console (Project settings, Your apps).
- Never paste the contents of that file, or any key, into a chat. If one is shared by mistake, make a new
  one in the Firebase console (Project settings, then Your apps).
- If sign-in says "Something went wrong", check the phone has internet and that step 4 was saved.
- If a list says "The database said no", the rules from step 4 of the database part were not published.
  If it says "The database is not set up yet", the Firestore database was not created.
- The code is in `AuthService.java` (accounts) and `ReportStore.java` (reports). The screens only call
  those two classes, so changes stay in one place.
