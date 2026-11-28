# Privacy

This tool stores your session token, masked SkyMiles number, display name, and optional API base URL in the tool's private DataStore on your phone. It does not include analytics or third-party trackers.

With an empty API base, trip data is simulated locally and does not leave the device. If you configure an API base URL, requests go only to that host over HTTPS (HTTP is allowed only for localhost / 127.0.0.1). Sign-out clears the session token and in-memory boarding pass / check-in draft.

Passwords are used only at sign-in and are not saved.