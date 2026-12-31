// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 ale-cyber-hub

plugins {
    alias(libs.plugins.android.application) apply false
    // AGP 9 ha Kotlin integrato: questo plugin non si applica ai moduli,
    // serve solo a fissare la versione di KGP sul classpath.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
