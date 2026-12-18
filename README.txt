Astra by OMA - phone app (Android + iPhone page)
Follow the Astra-App-Guide.pdf. Upload everything in this folder to a new GitHub repository called astra-app.
www            the app page (works in a browser, on iPhone, and inside the Android app)
android-extra  text-by-SIM plugin, icon and signing key used when GitHub builds the Android app
.github        the two GitHub jobs (build Android app, publish iPhone page)
workflows-to-paste  the same two job files, in case the hidden .github folder does not upload

Version 2.0: the Android app now refreshes its own screens from the published page while the main system has a valid license. Install the new Astra.apk once by hand; after that screen updates arrive by themselves. To release a new page version: change the number in <meta name="astra-page"> (top of www/index.html) and upload.

Version 2.1 (page 2.1.0): tapping a day in the calendar opens that day's appointments; the app returns to the same screen after Android restarts it; Endoscopy tick and tag on appointments. To publish: upload www/index.html to the astra-app repository (replace the old one) and commit. No new APK is needed.

Version 2.2 (page 2.2.0): notifications page (bell icon), patient file (read only), faster screens, iPhone/web push in sw.js. For Android notifications: put google-services.json (from Firebase) in the repository root, then run "Build Android app" and install the new Astra.apk. Without google-services.json the app is built exactly as before (no notifications). Full steps: Astra-Notifications-Guide.pdf. To publish only the new page: upload www/index.html and www/sw.js.
