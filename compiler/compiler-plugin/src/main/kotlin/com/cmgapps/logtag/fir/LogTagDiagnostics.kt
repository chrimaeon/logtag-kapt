/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.logtag.fir

import com.cmgapps.logtag.fir.LogTagDiagnostics.LOG_TAG_OUTSIDE_ANNOTATED_SCOPE
import org.jetbrains.kotlin.AbstractKtSourceElement
import org.jetbrains.kotlin.diagnostics.DiagnosticContext
import org.jetbrains.kotlin.diagnostics.DiagnosticFactory0DelegateProvider
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory0
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactoryToRendererMap
import org.jetbrains.kotlin.diagnostics.KtDiagnosticsContainer
import org.jetbrains.kotlin.diagnostics.SourceElementPositioningStrategies
import org.jetbrains.kotlin.diagnostics.error0
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.psi.KtElement

internal object LogTagDiagnostics : KtDiagnosticsContainer() {
    override fun getRendererFactory(): BaseDiagnosticRendererFactory = LogTagRenderFactory

    // Kotlin 2.5.20 replaced the positioning strategy parameter in both error0 and reportOn.
    // TODO: Remove reflection once Kotlin 2.5.20 is stable.
    private val positioningKind =
        try {
            Class.forName("org.jetbrains.kotlin.diagnostics.PositioningStrategyKind")
        } catch (_: ClassNotFoundException) {
            null
        }

    val LOG_TAG_OUTSIDE_ANNOTATED_SCOPE by nameIdentifierError()

    private fun nameIdentifierError(): DiagnosticFactory0DelegateProvider {
        val kind = positioningKind ?: return error0<KtElement>(SourceElementPositioningStrategies.NAME_IDENTIFIER)
        val strategy =
            Class
                .forName("org.jetbrains.kotlin.diagnostics.PositioningStrategyKinds\$NAME_IDENTIFIER")
                .getField("INSTANCE")
                .get(null)
        return Class
            .forName("org.jetbrains.kotlin.diagnostics.KtDiagnosticFactoryDslKt")
            .getMethod("error0", KtDiagnosticsContainer::class.java, kind)
            .invoke(null, this, strategy) as DiagnosticFactory0DelegateProvider
    }

    fun reportOutsideScope(
        reporter: DiagnosticReporter,
        source: AbstractKtSourceElement,
        context: DiagnosticContext,
    ) {
        val kind = positioningKind
        if (kind == null) {
            reporter.reportOn(source, LOG_TAG_OUTSIDE_ANNOTATED_SCOPE, context)
            return
        }
        Class
            .forName("org.jetbrains.kotlin.diagnostics.KtDiagnosticReportHelpersKt")
            .getMethod(
                "reportOn",
                DiagnosticReporter::class.java,
                AbstractKtSourceElement::class.java,
                KtDiagnosticFactory0::class.java,
                DiagnosticContext::class.java,
                kind,
            ).invoke(null, reporter, source, LOG_TAG_OUTSIDE_ANNOTATED_SCOPE, context, null)
    }
}

private object LogTagRenderFactory : BaseDiagnosticRendererFactory() {
    @Suppress("ktlint:standard:property-naming")
    override val MAP by KtDiagnosticFactoryToRendererMap("LogTag") {
        it.put(
            LOG_TAG_OUTSIDE_ANNOTATED_SCOPE,
            "LOG_TAG may only be used within a declaration annotated with @LogTag",
        )
    }
}
