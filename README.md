# Breach Swap Indicator (Fabric 1.21.11, client-side)

## Build
Needs JDK 25 and internet. In this folder:
    Windows:      gradlew.bat build
    macOS/Linux:  chmod +x gradlew && ./gradlew build
Jar: build/libs/breach-swap-indicator-1.0.0.jar

## Install
Install Fabric Loader for 1.21.11, then put the jar and Fabric API
(0.141.7+1.21.11) into .minecraft/mods. Press B in game for settings.

## Limits
The notification means: you swapped from a sword/axe to a Breach mace in the
attack's tick, the old weapon was charged enough, and the server reported your
melee damage on that player. It cannot see the server's damage calculation.
Blocked hits and hits absorbed by invulnerability frames show nothing.

