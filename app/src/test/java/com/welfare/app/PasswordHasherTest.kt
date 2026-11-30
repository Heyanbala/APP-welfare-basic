package com.welfare.app

// NOTE: PasswordHasher uses android.util.Base64, so this is illustrative.
// In a real run, move PasswordHasher's Base64 calls behind a thin wrapper to allow JVM testing,
// or convert to androidTest where the Android framework is available.
class PasswordHasherTest
