// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 ale-cyber-hub

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "chetiempofa"
include(":app")
