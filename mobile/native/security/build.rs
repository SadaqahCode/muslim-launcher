use std::env;
use std::fs::{self, File};
use std::io::Read;
use std::path::PathBuf;

const KEY_LENGTH: usize = 64;

fn main() {
    println!("cargo:rerun-if-env-changed=HMACK");
    println!("cargo:rerun-if-changed=build.rs");

    let key = env::var("HMACK").unwrap_or_default();
    let key_bytes = key.as_bytes();

    let is_valid = key_bytes.len() == KEY_LENGTH;

    let mut mask = [0u8; KEY_LENGTH];
    let mut encoded = [0u8; KEY_LENGTH];

    if is_valid {
        File::open("/dev/urandom")
            .and_then(|mut file| file.read_exact(&mut mask))
            .expect("Failed to generate key mask");

        for i in 0..KEY_LENGTH {
            encoded[i] = key_bytes[i] ^ mask[i];
        }
    }

    let generated = format!(
        "const KEY_VALID: bool = {is_valid};\n\
         const KEY_ENCODED: [u8; {KEY_LENGTH}] = {encoded:?};\n\
         const KEY_MASK: [u8; {KEY_LENGTH}] = {mask:?};\n"
    );

    let out_dir = PathBuf::from(env::var_os("OUT_DIR").expect("OUT_DIR missing"));

    fs::write(out_dir.join("generated_key.rs"), generated)
        .expect("Failed to generate key material");
}
