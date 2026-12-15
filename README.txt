Astra by OMA - phone app (Android + iPhone page)
Follow the Astra-App-Guide.pdf. Upload everything in this folder to a new GitHub repository called astra-app.
www            the app page (works in a browser, on iPhone, and inside the Android app)
android-extra  text-by-SIM plugin, icon and signing key used when GitHub builds the Android app
.github        the two GitHub jobs (build Android app, publish iPhone page)
workflows-to-paste  the same two job files, in case the hidden .github folder does not upload

Version 2.0: the Android app now refreshes its own screens from the published page while the main system has a valid license. Install the new Astra.apk once by hand; after that screen updates arrive by themselves. To release a new page version: change the number in <meta name="astra-page"> (top of www/index.html) and upload.
