package com.noctuai.reportingservice.model.renderer

import com.fasterxml.jackson.annotation.JsonValue

sealed interface RendererEventType {
    @get:JsonValue
    val jsonValue: String

    enum class PPE(override val jsonValue: String) : RendererEventType {
        MISSING_VEST("VEST"),
        MISSING_HARD_HAT("HARD_HAT")
    }

    enum class FireSmokeBased(override val jsonValue: String) : RendererEventType {
        SMOKE("SMOKE"),
        FIRE("FIRE")
    }

    data object Fall : RendererEventType {
        override val jsonValue = "FALL"
    }

    data object Intruder : RendererEventType {
        override val jsonValue = "INTRUDER"
    }
}
