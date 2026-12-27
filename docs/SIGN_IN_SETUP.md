# Sign-in setup (Google + email) — free Spark plan, no card needed

The app's sign-in uses **Firebase Authentication** and stores profiles/roles in **Cloud Firestore**.
The code is ready; these one-time steps connect it to your own Firebase project.

Package name of the test builds: `com.hamidiqbal.quransalah`

Signing-key fingerprints (permanent preview key, see `PREVIEW_KEYSTORE_B64`):

- SHA-1: `4B:11:20:90:6A:2E:45:E5:2A:2D:94:7B:8C:E4:86:A9:28:FA:C2:BA`
- SHA-256: `D1:C5:0E:4C:05:FD:B8:58:66:91:B2:D0:57:FE:CF:C4:0D:37:8D:2C:40:7F:5A:02:66:30:BC:70:82:95:59:06`

## 1. GitHub secret: permanent signing key
Settings → Secrets and variables → Actions → New repository secret
- Name: `PREVIEW_KEYSTORE_B64`
- Value: the contents of `PREVIEW_KEYSTORE_B64.txt`

(Firebase only trusts apps signed with the key whose fingerprints you register below.)

## 2. Firebase project
1. Go to https://console.firebase.google.com → **Add project** (e.g. "Quran Salah"). Analytics optional.
2. **Add app → Android**
   - Package name: `com.hamidiqbal.quransalah`
   - Add **both** SHA-1 and SHA-256 above (Project settings → Your apps → Add fingerprint).
3. **Build → Authentication → Get started → Sign-in method**
   - Enable **Google** (choose a support email).
   - Enable **Email/Password** (leave "Email link" off).
   - Do **not** enable Phone — SMS costs money and the app no longer uses it.
4. **Build → Firestore Database → Create database** (production mode, nearest region, e.g. `asia-south1`).
   Then open the **Rules** tab, paste the contents of [`firestore.rules`](../firestore.rules) and **Publish**.
5. Project settings → Your apps → download **google-services.json** (download it *after* enabling Google
   sign-in so it contains the web client ID).

## 3. GitHub secret: Firebase config
- Name: `GOOGLE_SERVICES_JSON`
- Value: the full contents of `google-services.json`

The next build will have working sign-in.

## 4. Make yourself the first Admin
1. Install the new build and sign in once (Google or email).
2. Firebase console → Firestore → `users` → your document → **Add field** `role` (string) = `ADMIN`.
3. Re-open the app. From now on, make other Admins in the app: **Profile → Manage roles**
   (enter the person's email or phone; they must have signed in once). Admins review user-added mosques under **Profile → Mosques to review**.

## Notes
- **Cost:** Google and email sign-in are free on the Spark plan (up to 50,000 monthly active users).
  The app no longer offers SMS or WhatsApp sign-in, so there is nothing to pay for sign-in.
- **Email accounts:** new email users get a free "verify your email" message; "Forgot password?" emails a reset link.
- **After the first sign-in** users are asked once for name, mobile number and city ("Later" is allowed;
  they can edit it from Profile). The number can be picked from the phone's SIM in one tap. Only the city
  and an approximate area (2 decimal places, about 1 km) are saved — never the exact GPS position.
- **Customers:** Admins see everyone who signed up under **Profile → Customers**.
- Reading Quran, prayer times, Qibla and Hadith never require an account.

## What an Admin account can do

Nothing in the app mentions Admin to ordinary users. After you sign in with an account whose
`role` is `ADMIN` in Firestore, these appear automatically:

- **Shop tab** → **Add product** button; tap any product → **Edit** (price, offer price, description,
  sizes, photos from the phone or links, video link, store link, in stock, hide, delete).
- **Profile** → **Admin tools**: shop products, mosques to review (approve / reject), manage roles.

Publish the updated `firestore.rules` (it now covers `shop_products` and `shop_media`), otherwise
saving products will be refused.

## Google Drive backup (users' own Drive)

Personal data (Quran Last Seen, bookmarks, favourites, prayer tracker, Hadith progress, reminder
settings, cart) is backed up to each user's **own Google Drive**, in the hidden app-data folder that only
this app can see (scope `drive.appdata`). It is not stored in the app's Firebase. Orders are the only
shopping data stored in Firebase (`orders` collection).

One-time setup (free):
1. Open https://console.cloud.google.com/apis/library/drive.googleapis.com and select the project
   **quran-salah-a73bd** → **Enable**.
2. Open https://console.cloud.google.com/auth/audience (Google Auth Platform → Audience) for the same project.
   If **Publishing status** is "Testing", tap **Publish app** → Confirm, so every user (not only test users)
   can allow Drive backup. The drive.appdata permission does not need Google verification.
3. Publish the updated `firestore.rules` (adds `orders`).

