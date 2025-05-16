


Implementations og libraries.

Haze:
implementation("dev.chrisbanes.haze:haze-android:0.7.0")
implementation("dev.chrisbanes.haze:haze-jetpack-compose:0.7.0")
implementation("dev.chrisbanes.haze:haze-materials:0.7.0")

Disse tre linjene legger til Haze 0.7.0 i prosjektet: haze-android gir 
blur-funksjoner for Android, haze-jetpack-compose bruker Modifier.hazeSource og Modifier.hazeEffect 
for å bruke blur direkte i Jetpack Compose,


Solarpositioning:
implementation(libs.solarpositioning)

API for å beregne solens posisjon (azimut, elevasjon) basert på dato, tidspunkt og geografiske koordinater.


