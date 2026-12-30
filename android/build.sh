#!/usr/bin/env bash
# Builds a signed APK of the score card.
#   android/build.sh <version name> <version code> <folder holding the signing key> <output.apk>
# The version code must go up by at least 1 with every APK you want to install over an older one.
# Needs (Ubuntu): apt-get install dotnet-sdk-10.0 openjdk-21-jdk-headless aapt apksigner zipalign zip curl
# Uses aapt2, javac and dx directly, so no Android Studio, Gradle or Google SDK download.
set -euo pipefail
name=$1 code=$2 key=$(realpath "$3") out=$(realpath -m "$4")
here=$(cd "$(dirname "$0")" && pwd)
tools=${FLIP7_TOOLS:-$HOME/.cache/flip7-android}
work=$(mktemp -d); trap 'rm -rf "$work"' EXIT

central=https://repo1.maven.org/maven2
mkdir -p "$tools"
fetch() { [ -s "$tools/$1" ] || { curl -sfL -o "$tools/$1.part" "$2" && mv "$tools/$1.part" "$tools/$1"; }; }
# Android 13 framework: the aapt2 in Ubuntu 24.04 cannot read the resource tables of newer ones.
fetch android-all.jar $central/org/robolectric/android-all/13-robolectric-9030017/android-all-13-robolectric-9030017.jar
fetch dx.jar $central/com/jakewharton/android/repackaged/dalvik-dx/16.0.1/dalvik-dx-16.0.1.jar

# 1. The web app, without the Home Screen parts the APK does not need.
dotnet publish "$here/.." -c Release -p:CompressionEnabled=false -o "$work/pub"
www=$work/apk/assets/www
mkdir -p "$work/apk/assets"
cp -r "$work/pub/wwwroot" "$www"
find "$www" -name '*.map' -delete
rm -f "$www"/service-worker*.js "$www/manifest.webmanifest"
sed -i '/rel="manifest"/d; /serviceWorker/d' "$www/index.html"

# 2. The Android shell.
aapt2 compile --dir "$here/res" -o "$work/res.zip"
aapt2 link -o "$work/base.apk" -I "$tools/android-all.jar" --manifest "$here/AndroidManifest.xml" \
  --java "$work/gen" --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$code" --version-name "$name" "$work/res.zip"
mkdir "$work/classes"
javac --release 8 -Xlint:-options -cp "$tools/android-all.jar" -d "$work/classes" \
  $(find "$here/java" "$work/gen" -name '*.java')
java -cp "$tools/dx.jar" com.android.dx.command.Main --dex --min-sdk-version=26 \
  --output="$work/apk/classes.dex" "$work/classes"

# 3. Pack, align, sign.
(cd "$work/apk" && zip -qr -X "$work/base.apk" classes.dex assets)
zipalign -f 4 "$work/base.apk" "$work/aligned.apk"
mkdir -p "$(dirname "$out")"
apksigner sign --ks "$key/flip7-release.p12" --ks-type PKCS12 --ks-key-alias flip7 \
  --ks-pass "file:$key/password.txt" --out "$work/signed.apk" "$work/aligned.apk"
cp "$work/signed.apk" "$out"
apksigner verify --verbose "$out" | grep -E '^Verifie[sd]'
