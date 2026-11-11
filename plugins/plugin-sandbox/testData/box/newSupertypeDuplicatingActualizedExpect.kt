// LANGUAGE: +MultiPlatformProjects
// IGNORE_HMPP: JVM, JS_IR

// MODULE: lib-common
// FILE: common.kt
package foo

import org.jetbrains.kotlin.plugin.sandbox.MyInterfaceSupertype

interface MyInterface {
    fun foo(): String = "Fail: MyInterface.foo"
}

expect interface CommonMyInterface

// The generated `MyInterface` supertype equals `CommonMyInterface` after actualization, so the compiler drops it.
@MyInterfaceSupertype
open class WithActualizedExpectSupertype : CommonMyInterface {
    override fun foo(): String = "O"
}

// MODULE: lib-platform()()(lib-common)
// FILE: platform.kt
package foo

actual typealias CommonMyInterface = MyInterface

// MODULE: main(lib-platform)
// FILE: main.kt
package foo

// Reads `WithActualizedExpectSupertype` from the compiled metadata of `lib-platform`.
class Subclass : WithActualizedExpectSupertype() {
    override fun foo(): String = super.foo() + "K"
}

fun test(x: MyInterface): String = x.foo()

fun box(): String = test(Subclass())
