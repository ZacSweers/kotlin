// DUMP_KT_IR
// LANGUAGE: +MultiPlatformProjects
// MODULE: common
// FILE: myInterface.kt
package foo

interface MyInterface

// FILE: common.kt
package test

import org.jetbrains.kotlin.plugin.sandbox.MyInterfaceSupertype

expect interface CommonMyInterface

// The loaded class must have `foo.MyInterface` as its only supertype.
@MyInterfaceSupertype
class WithActualizedExpectSupertype : CommonMyInterface

// MODULE: main()()(common)
// FILE: main.kt
package test

actual typealias CommonMyInterface = foo.MyInterface
