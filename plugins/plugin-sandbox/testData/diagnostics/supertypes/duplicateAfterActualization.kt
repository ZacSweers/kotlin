// RUN_PIPELINE_TILL: FRONTEND
// LANGUAGE: +MultiPlatformProjects

// MODULE: common
// FILE: common.kt
package foo

import org.jetbrains.kotlin.plugin.sandbox.MyInterfaceSupertype

interface MyInterface {
    fun foo() {}
}

expect interface CommonMyInterface

typealias MyInterfaceAlias = MyInterface

// The generated `MyInterface` supertype equals `CommonMyInterface` only after actualization.
<!SUPERTYPE_APPEARS_TWICE!>@MyInterfaceSupertype
class WithActualizedExpectSupertype : CommonMyInterface<!>

// The generated `MyInterface` supertype equals a declared supertype without actualization, so it is still reported.
<!SUPERTYPE_APPEARS_TWICE, SUPERTYPE_APPEARS_TWICE{METADATA}!>@MyInterfaceSupertype
class WithTypealiasSupertype : MyInterfaceAlias<!>

// MODULE: platform()()(common)
// FILE: platform.kt
package foo

actual typealias CommonMyInterface = MyInterface

/* GENERATED_FIR_TAGS: actual, classDeclaration, expect, functionDeclaration, interfaceDeclaration, typeAliasDeclaration */
