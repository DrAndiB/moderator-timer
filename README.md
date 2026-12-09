# Moderator Timer

A full-screen speaking-time timer for moderators: very large digits that a speaker can read from a distance, colour warnings, and discreet controls. Free, offline, no ads, no internet permission.

## Features

- **Countdown with overtime**: counts down to `0:00`, then keeps counting as `+0:42` in red with an "OVER TIME" label.
- **Colour phases**: normal → amber (default from 2:00) → red (default from 0:30) → over time. Both thresholds adjustable or switched off.
- **Signals**: the screen flashes for 5 s at zero, the phone vibrates and a gong sounds (one strike at amber, two at red, three at zero). Each one can be switched off.
- **Four colour sets**: Traffic light (whole screen changes colour), Dark, Light, and Colour-blind safe (Okabe–Ito palette).
- **Three digit styles**: Classic, Condensed (largest digits for the width) and Mono. Digits always fill the screen in portrait and landscape.
- **Messages for the speaker**: four editable messages ("Please wrap up", "Last question", …) shown large above the time.
- **Clock**: the current time, full screen.
- While showing: system bars hidden, screen stays on, brightness at maximum (optional).

## Controls

| Action | How |
| --- | --- |
| Show / hide controls | Tap |
| Start / pause | Double-tap, the play button, or a clicker's Next / Space |
| ±1 minute | Buttons; a clicker's Previous adds a minute |
| Volume keys | Optional: Up = start/pause, Down = +1 minute |
| Back | First shows the controls, a second Back closes the timer |

Reset is only available while paused, so it can't be hit by accident during a talk.

## Build

GitHub Actions builds a signed release APK on every push to `main` and publishes it under **Releases** (the five newest builds are kept). Install the APK from the latest release on the phone.

Local build: `./gradlew assembleRelease` (Android SDK required).

The signing setup is the same as in the Guitar Tuner: optional repository secrets `SIGNING_KEYSTORE_B64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`; without them the committed CI key is used so updates install over each other.
