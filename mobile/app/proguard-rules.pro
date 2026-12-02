# Rust JNI security
-keep class com.sadaqahcode.muslimlauncher.service.HmacKeyManager {
    public native boolean isKeyValid();
    private native java.lang.String nativeSign(byte[]);
}