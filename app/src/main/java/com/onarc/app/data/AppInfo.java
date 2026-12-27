package com.onarc.app.data;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;

public final class AppInfo {

     // #PENDING: all 4 of these are placeholders until Matthew has the real ones
     public static final String ABOUT_ME = "About Me text goes here.";
     public static final String CONTACT_EMAIL = "contact@example.com";
     public static final String FEEDBACK_EMAIL = "feedback@example.com";
     public static final String PRIVACY_POLICY_URL = "https://example.com/privacy";

     private AppInfo() {
     }

     // Reads versionName from the installed app, so it's only ever typed in the Gradle file.
     public static String getVersionName(Context context) {
          try {
               return context.getPackageManager()
                         .getPackageInfo(context.getPackageName(), 0)
                         .versionName;
          } catch (PackageManager.NameNotFoundException e) {
               return "";
          }
     }

     // --- "Open this" actions: the screen starts these with startActivity() ---

     public static Intent contactIntent() {
          return emailIntent(CONTACT_EMAIL, "OnArc");
     }

     // Puts the app version in the subject, so you know which version the feedback is about.
     public static Intent feedbackIntent(Context context) {
          return emailIntent(FEEDBACK_EMAIL, "OnArc feedback (version " + getVersionName(context) + ")");
     }

     public static Intent privacyPolicyIntent() {
          return new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL));
     }

     // "mailto:" makes sure only email apps answer.
     private static Intent emailIntent(String address, String subject) {
          Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
          intent.putExtra(Intent.EXTRA_EMAIL, new String[]{address});
          intent.putExtra(Intent.EXTRA_SUBJECT, subject);
          return intent;
     }
}
