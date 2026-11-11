/*
 * Copyright 2010-2026 JetBrains s.r.o. and Kotlin Programming Language contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package org.jetbrains.kotlin.parcelize.fir

import org.jetbrains.kotlin.descriptors.ClassKind
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirClassLikeDeclaration
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.utils.isSealed
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirSupertypeGenerationExtension
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.isMetadataCompilation
import org.jetbrains.kotlin.fir.resolve.fullyExpandedType
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.FirResolvedTypeRef
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.constructClassLikeType
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.parcelize.ParcelizeNames.PARCELABLE_ID

/**
 * Adds `android.os.Parcelable` as a supertype of classes annotated with a Parcelize annotation. Classes in common source sets
 * can then use `@Parcelize` without an `expect`/`actual` stand-in for `Parcelable`.
 *
 * The supertype is skipped when a declared supertype is `Parcelable` or a typealias to it. A declared `expect` supertype cannot
 * be checked here, because expect/actual matching happens later. If it actualizes to `Parcelable`, the compiler drops the
 * generated duplicate. See [FirSupertypeGenerationExtension.computeAdditionalSupertypes].
 */
class FirParcelizeSupertypesExtension(
    session: FirSession,
    parcelizeAnnotationFqNames: List<FqName>,
) : FirSupertypeGenerationExtension(session) {
    private val predicate = DeclarationPredicate.create { annotated(parcelizeAnnotationFqNames) }

    override fun needTransformSupertypes(declaration: FirClassLikeDeclaration): Boolean {
        if (session.isMetadataCompilation || declaration !is FirRegularClass) return false
        when (declaration.classKind) {
            ClassKind.CLASS,
            ClassKind.OBJECT,
            ClassKind.ENUM_CLASS -> Unit

            ClassKind.INTERFACE -> if (!declaration.isSealed) return false

            ClassKind.ENUM_ENTRY,
            ClassKind.ANNOTATION_CLASS -> return false
        }
        return session.predicateBasedProvider.matches(predicate, declaration)
    }

    override fun computeAdditionalSupertypes(
        classLikeDeclaration: FirClassLikeDeclaration,
        resolvedSupertypes: List<FirResolvedTypeRef>,
        typeResolver: TypeResolveService,
    ): List<ConeKotlinType> {
        // A generated `Parcelable` next to a declared one is reported as SUPERTYPE_APPEARS_TWICE.
        val declaresParcelable = resolvedSupertypes.any { supertype ->
            supertype.coneType.fullyExpandedType(session).classId == PARCELABLE_ID
        }
        if (declaresParcelable) return emptyList()
        return listOf(PARCELABLE_ID.constructClassLikeType(emptyArray(), isMarkedNullable = false))
    }

    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(predicate)
    }
}
