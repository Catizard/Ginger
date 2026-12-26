package com.github.catizard.ginger.mail.model

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class SendMailVo(
    val from: String = "",
    @JsonFormat(with = [JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY])
    val to: List<String> = emptyList(),
    @JsonFormat(with = [JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY])
    val cc: List<String> = emptyList(),
    @JsonFormat(with = [JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY])
    val bcc: List<String> = emptyList(),
    val replyTo: String? = null,
    val subject: String = "",
    val text: String? = null,
    val html: String? = null,
    val headers: Map<String, String> = emptyMap(),
)

data class SendMailResult(
    val messageID: String,
    val recipients: List<String>,
)
