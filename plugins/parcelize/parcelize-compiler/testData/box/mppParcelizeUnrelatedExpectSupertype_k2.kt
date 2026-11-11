// IGNORE_BACKEND_K1: ANY
// LANGUAGE: +MultiPlatformProjects
// WITH_STDLIB

// MODULE: m1-common
// FILE: common.kt

package test

import kotlinx.parcelize.Parcelize

expect interface Named {
    val name: String
}

// `Named` does not actualize to `Parcelable`, so the generated `Parcelable` supertype is kept.
@Parcelize
data class User(override val name: String, val age: Int) : Named

// MODULE: m2-jvm()()(m1-common)
// FILE: android.kt

package test

actual interface Named {
    actual val name: String
}

// MODULE: m3-jvm(m2-jvm)
// FILE: main.kt

@file:JvmName("TestKt")

package test

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.parcelableCreator

fun box(): String {
    val user = User("John", 20)
    // Reads `User` from the compiled metadata of `m2-jvm`.
    val parcelable: Parcelable = user
    val parcel = Parcel.obtain()
    try {
        parcelable.writeToParcel(parcel, 0)
        val bytes = parcel.marshall()
        parcel.unmarshall(bytes, 0, bytes.size)
        parcel.setDataPosition(0)
        val restored = parcelableCreator<User>().createFromParcel(parcel)
        if (restored != user) return "Fail: $restored"
    } finally {
        parcel.recycle()
    }
    return "OK"
}
