# Sign-in setup (Google + phone number)

The app's sign-in uses **Firebase Authentication** and stores profiles/roles in **Cloud Firestore**.
The code is ready; these one-time steps connect it to your own Firebase project.

Package name of the test builds: `com.aistudio.quransalah.hknp.preview`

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
   - Package name: `com.aistudio.quransalah.hknp.preview`
   - Add **both** SHA-1 and SHA-256 above (Project settings → Your apps → Add fingerprint).
3. **Build → Authentication → Get started → Sign-in method**
   - Enable **Google** (choose a support email).
   - Enable **Phone**.
4. **Build → Firestore Database → Create database** (production mode, nearest region, e.g. `asia-south1`).
   Then open the **Rules** tab, paste the contents of [`firestore.rules`](../firestore.rules) and **Publish**.
5. Project settings → Your apps → download **google-services.json** (download it *after* enabling Google
   sign-in so it contains the web client ID).

## 3. GitHub secret: Firebase config
- Name: `GOOGLE_SERVICES_JSON`
- Value: the full contents of `google-services.json`

The next build will have working sign-in.

## 4. Make yourself the first Admin
1. Install the new build and sign in once (Google or phone).
2. Firebase console → Firestore → `users` → your document → **Add field** `role` (string) = `ADMIN`.
3. Re-open the app. From now on, make other Admins in the app: **Profile → Manage roles**
   (enter the person's email or phone; they must have signed in once). Admins review user-added mosques under **Profile → Mosques to review**.

## Notes
- **Phone sign-in (SMS):** Firebase's free Spark plan includes a small daily SMS quota; larger volumes need
  the Blaze (pay-as-you-go) plan. For testing without real SMS, add test numbers under
  Authentication → Sign-in method → Phone → *Phone numbers for testing*.
- **WhatsApp OTP** isn't supported by Firebase. It needs Meta WhatsApp Business API approval, paid
  per-message templates and a backend server; SMS OTP is the standard equivalent.
- Reading Quran, prayer times, Qibla and Hadith never require an account.

## What an Admin account can do

Nothing in the app mentions Admin to ordinary users. After you sign in with an account whose
`role` is `ADMIN` in Firestore, these appear automatically:

- **Shop tab** → **Add product** button; tap any product → **Edit** (price, offer price, description,
  sizes, photos from the phone or links, video link, store link, in stock, hide, delete).
- **Profile** → **Admin tools**: shop products, mosques to review (approve / reject), manage roles.

Publish the updated `firestore.rules` (it now covers `shop_products` and `shop_media`), otherwise
saving products will be refused.

