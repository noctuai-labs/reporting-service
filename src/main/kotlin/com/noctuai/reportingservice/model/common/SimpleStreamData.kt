package com.noctuai.reportingservice.model.common

data class SimpleStreamData(
    val id: String,
    val name: String,
    val tags: List<StreamTag>
)
