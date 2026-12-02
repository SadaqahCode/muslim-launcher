use ::hmac::{Hmac, Mac};
use sha2::Sha256;

use crate::key;

type HmacSha256 = Hmac<Sha256>;

pub(crate) fn sign(message: &[u8]) -> Option<String> {
    let key_bytes = key::get_key_bytes()?;

    sign_with_key(&key_bytes, message)
}

fn sign_with_key(key_bytes: &[u8], message: &[u8]) -> Option<String> {
    let mut mac = HmacSha256::new_from_slice(key_bytes).ok()?;

    mac.update(message);

    let signature = mac.finalize().into_bytes();

    Some(hex::encode(signature))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn hmac_sha256_known_vector() {
        let key = [0x0b; 20];
        let message = b"Hi There";

        let signature = sign_with_key(&key, message);

        assert_eq!(
            signature.as_deref(),
            Some(
                "b0344c61d8db38535ca8afceaf0bf12b\
                 881dc200c9833da726e9376c2e32cff7"
            )
        );
    }
}
