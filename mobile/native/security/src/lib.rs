mod hmac;
mod key;

use std::ptr;

use jni::JNIEnv;
use jni::objects::{JByteArray, JObject};
use jni::sys::{JNI_FALSE, JNI_TRUE, jboolean, jstring};

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_sadaqahcode_muslimlauncher_service_HmacKeyManager_isKeyValid(
    _env: JNIEnv<'_>,
    _object: JObject<'_>,
) -> jboolean {
    if key::is_valid() { JNI_TRUE } else { JNI_FALSE }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_sadaqahcode_muslimlauncher_service_HmacKeyManager_nativeSign(
    env: JNIEnv<'_>,
    _object: JObject<'_>,
    message: JByteArray<'_>,
) -> jstring {
    let message_bytes = match env.convert_byte_array(&message) {
        Ok(bytes) => bytes,
        Err(_) => return ptr::null_mut(),
    };

    let signature = match hmac::sign(&message_bytes) {
        Some(signature) => signature,
        None => return ptr::null_mut(),
    };

    match env.new_string(signature) {
        Ok(value) => value.into_raw(),
        Err(_) => ptr::null_mut(),
    }
}
