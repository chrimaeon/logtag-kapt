/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

val stagingRepository = rootDir.resolve("../../../../../../build/local-staging").canonicalFile

fun RepositoryHandler.logTagStaging() {
    exclusiveContent {
        forRepository { maven(stagingRepository) }
        filter { includeGroup("com.cmgapps.logtag") }
    }
}

pluginManagement.repositories {
    logTagStaging()
    mavenCentral()
    google()
}

dependencyResolutionManagement.repositories {
    logTagStaging()
    mavenCentral()
    google()
}
