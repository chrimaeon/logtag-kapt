/*
 * Copyright (c) 2027. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.logtag

import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.instanceOf
import org.hamcrest.Matchers.nullValue
import org.jetbrains.kotlin.cli.create
import org.jetbrains.kotlin.compiler.plugin.AbstractCliOption
import org.jetbrains.kotlin.compiler.plugin.CliOption
import org.jetbrains.kotlin.compiler.plugin.CliOptionProcessingException
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.junit.jupiter.api.Test

class LogTagCliProcessorShould {
    private val processor = LogTagCliProcessor()
    private val configuration = CompilerConfiguration.create()

    @Test
    fun `use the same plugin ID as the compiler registrar`() {
        assertThat(processor.pluginId, equalTo(LogTagCompilerRegistrar().pluginId))
    }

    @Test
    fun `enable the plugin`() {
        process("enabled", "true")

        assertThat(configuration[LogTagConfigurationKeys.ENABLED], equalTo(true))
    }

    @Test
    fun `store an explicit false when disabled`() {
        process("enabled", "false")

        assertThat(configuration[LogTagConfigurationKeys.ENABLED], equalTo(false))
    }

    @Test
    fun `parse the minimum SDK as an integer`() {
        process("android.minSdk", "25")

        assertThat(configuration[LogTagConfigurationKeys.ANDROID_MIN_SDK], equalTo(25))
    }

    @Test
    fun `store the custom tag name`() {
        process("tagName", "MY_TAG")

        assertThat(configuration[LogTagConfigurationKeys.TAG_NAME], equalTo("MY_TAG"))
    }

    @Test
    fun `reject a non-numeric minimum SDK`() {
        val error = runCatching { process("android.minSdk", "invalid") }.exceptionOrNull()

        assertThat(error, instanceOf(NumberFormatException::class.java))
    }

    @Test
    fun `leave the minimum SDK unset after invalid input`() {
        try {
            process("android.minSdk", "invalid")
        } catch (_: NumberFormatException) {
            // Inspect the configuration after the rejected option.
        }

        assertThat(configuration[LogTagConfigurationKeys.ANDROID_MIN_SDK], nullValue())
    }

    @Test
    fun `reject an unknown option`() {
        assertThat(processUnknownOption(), instanceOf(CliOptionProcessingException::class.java))
    }

    @Test
    fun `identify an unknown option in the error message`() {
        assertThat(processUnknownOption()?.message, equalTo("Unknown option: unknown"))
    }

    private fun processUnknownOption(): Throwable? {
        val unknown: AbstractCliOption = CliOption("unknown", "<value>", "Unknown option")
        return runCatching { processor.processOption(unknown, "value", configuration) }.exceptionOrNull()
    }

    private fun process(
        name: String,
        value: String,
    ) {
        val option = processor.pluginOptions.single { it.optionName == name }
        processor.processOption(option, value, configuration)
    }
}
