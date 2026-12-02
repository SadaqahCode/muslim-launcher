use std::hint::black_box;

const EXPECTED_KEY_LENGTH: usize = 64;

include!(concat!(env!("OUT_DIR"), "/generated_key.rs"));

pub(crate) fn get_key_bytes() -> Option<[u8; EXPECTED_KEY_LENGTH]> {
    if !is_valid() {
        return None;
    }

    let encoded = black_box(&KEY_ENCODED);
    let mask = black_box(&KEY_MASK);

    let mut key = [0u8; EXPECTED_KEY_LENGTH];

    for i in 0..EXPECTED_KEY_LENGTH {
        key[i] = encoded[i] ^ mask[i];
    }

    Some(key)
}

pub(crate) fn is_valid() -> bool {
    KEY_VALID
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn key_reconstruction() {
        let expected = std::env::var("HMACK").unwrap_or_default();

        let expected_bytes = expected.as_bytes();

        if expected_bytes.len() == EXPECTED_KEY_LENGTH {
            assert!(is_valid());

            let actual = get_key_bytes().expect("Expected valid key");

            assert!(
                actual.as_slice() == expected_bytes,
                "Reconstructed key does not match"
            );
        } else {
            assert!(!is_valid());
            assert!(get_key_bytes().is_none());
        }
    }
}
