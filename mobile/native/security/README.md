# Native Security

Rust-based HMAC-SHA256 signing module for Muslim Launcher, accessed from Android through JNI.

## Project Structure

```text
native/security/
├── .gitignore
├── Cargo.toml
├── Cargo.lock
├── README.md
├── build.rs
└── src/
    ├── lib.rs
    ├── hmac.rs
    └── key.rs
```

- `build.rs`: compile-time key masking and generated key material.
- `src/key.rs`: key validation and runtime reconstruction.
- `src/hmac.rs`: HMAC-SHA256 signing.
- `src/lib.rs`: JNI interface for Android.

## Requirements

- Rust 1.85 or later and Cargo
- Android SDK and NDK `28.2.13676358`
- `cargo-ndk` (tested with `3.2.1`)
- OpenSSL, for generating dummy test keys
- Linux build host (Debian tested; `build.rs` reads `/dev/urandom`)

## Toolchain Setup

Install the Android NDK through Android Studio SDK Manager if it is not already installed.

Install the Rust Android targets and the tested cargo-ndk version if needed:

```bash
rustup target add \
    aarch64-linux-android \
    armv7-linux-androideabi \
    i686-linux-android \
    x86_64-linux-android

cargo install cargo-ndk --version 3.2.1 --locked
```

For manual Android builds, select the NDK installed on the build host:

```bash
export ANDROID_NDK_HOME="$HOME/Android/Sdk/ndk/28.2.13676358"
```

Adjust the SDK path if necessary. The export applies to the current shell session only. Gradle resolves the configured NDK independently, so this export is not required for normal Android Studio builds.

Verify the toolchain:

```bash
rustup target list --installed
cargo ndk --version
ls "$ANDROID_NDK_HOME"
```

## Key Configuration

The production key is defined in `mobile/local.properties`:

```properties
HMACK=<64-byte UTF-8 key>
```

Do not commit the actual key or `local.properties`.

Gradle passes `HMACK` to Cargo as an environment variable. The Rust build script masks the key before generating Rust source in Cargo's `OUT_DIR`.

For standalone Cargo commands, use a temporary dummy key instead. No additional `.env` file is required.

Missing or invalid keys cause signing to fail closed at runtime.

## Local Testing

Run the following commands from `mobile/native/security`.

```bash
export HMACK="$(openssl rand -hex 32)"

cargo fmt --check
cargo test --locked
cargo build --release --locked
```

The host build produces `target/release/libmuslim_security.so`. This is a Linux library and must not be packaged into an Android APK.

The tests cover the HMAC-SHA256 known vector and key reconstruction. Test missing and invalid keys separately:

```bash
env -u HMACK cargo test --locked
HMACK=invalid cargo test --locked
```

## Manual Android Build

From `mobile/native/security`, with `ANDROID_NDK_HOME` and a dummy `HMACK` exported as described above:

```bash
cargo ndk \
    --platform 24 \
    -t arm64-v8a \
    -t armeabi-v7a \
    -t x86_64 \
    -t x86 \
    -o target/android/jniLibs \
    build --release --locked
```

API level 24 matches the application's minimum SDK.

Generated libraries:

```text
target/android/jniLibs/
├── arm64-v8a/libmuslim_security.so
├── armeabi-v7a/libmuslim_security.so
├── x86_64/libmuslim_security.so
└── x86/libmuslim_security.so
```

## Raw Key Exposure Check

Run this check in the same shell used for the manual Android build, using the same dummy key:

```bash
(
    if [ "${#HMACK}" -ne 64 ]; then
        echo "ERROR: Expected a 64-character dummy HMACK"
        exit 1
    fi

    result=0
    for abi in arm64-v8a armeabi-v7a x86_64 x86; do
        so="target/android/jniLibs/$abi/libmuslim_security.so"
        if [ ! -r "$so" ]; then
            echo "ERROR: Missing or unreadable $so"
            result=1
            continue
        fi

        LC_ALL=C grep -aqF -- "$HMACK" "$so"
        case $? in
            0) echo "FAILED: Raw key found in $so"; result=1 ;;
            1) echo "PASSED: Raw key not found in $so" ;;
            *) echo "ERROR: Could not scan $so"; result=1 ;;
        esac
    done
    exit "$result"
)
```

Expected: four `PASSED` results. This checks for the exact raw key byte sequence, not resistance to decompilation or runtime extraction.

Clean up the temporary test key:

```bash
unset HMACK
```

## Gradle Integration

Run the following commands from `mobile`, the Android project root.

```bash
# Build only the native library for a variant
./gradlew :app:buildDebugRustSecurity
./gradlew :app:buildReleaseRustSecurity

# Build Android packages
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

Android Studio Run and regular Gradle builds automatically invoke the native build task when needed by packaging. Cargo handles incremental compilation. Both Android build types use the Cargo release profile.

Gradle manages its own output directories:

```text
app/build/generated/jniLibs/security/<variant>/
app/build/rust/security/<variant>/target/
```

Do not manually copy libraries into `app/src/main/jniLibs`. Manual Cargo output is for local testing only.

## Security Contract

| Property | Value |
| --- | --- |
| Algorithm | HMAC-SHA256 |
| Key length | 64 bytes |
| Key encoding | UTF-8 |
| Message encoding | UTF-8 |
| Signature format | Lowercase hexadecimal |
| Signature length | 64 characters |

The existing backend signing contract is unchanged. JNI exposes key validation and signing, not raw key retrieval. Keep the corresponding JNI names in `app/proguard-rules.pro` for minified release builds.

## Security Limitations

Compile-time XOR masking removes the direct raw key representation targeted by the exposure check. The encoded key and mask are both embedded in the native library. This is obfuscation, not secure storage or cryptographic protection of the embedded key.

The key can still potentially be reconstructed through reverse engineering or runtime analysis. The native signing function may also be reused without extracting the key. Runtime key memory zeroization is not implemented.

Do not log keys, signing payloads, or signatures. Treat generated key material and Cargo/Gradle build artifacts as sensitive, and keep them out of version control.

Raw key exposure checks passed for the tested Android binaries and extracted release APK. Release runtime signing, backend verification, and runtime log exposure must be verified separately.