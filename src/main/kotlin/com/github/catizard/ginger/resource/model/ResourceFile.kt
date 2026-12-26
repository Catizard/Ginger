package com.github.catizard.ginger.resource.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.time.Instant

class ResourceFile(
    val id: Int = 0,
    val fileName: String,
    val fileSize: Long,
    val resourceCategory: String,
    val resourceType: String,
    val directoryID: String,
    val sha256: String,
    val md5: String,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
) {
    // Make mybatis happy
    constructor(): this(fileName = "", fileSize = 0, resourceCategory = "", resourceType = "", directoryID = "", sha256 = "", md5 = "")
}

class QueryResourceFileVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,

    val resourceCategory: String? = null,
    val resourceType: String? = null,
    val fileName: String? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterResourceVo(
    // When passed in, it means to update a resource instead of creating a new one
    @JsonProperty("ID")
    val id: Int? = null,

    @JsonProperty("SHA256")
    @field:NotBlank(message = "SHA256 cannot be empty")
    val sha256: String,

    @JsonProperty("MD5")
    @field:NotBlank(message = "MD5 cannot be empty")
    val md5: String,

    @JsonProperty("FileName")
    @field:NotBlank(message = "FileName cannot be empty")
    val fileName: String,

    @JsonProperty("FileSize")
    @field:Positive(message = "FileSize is not positive")
    val fileSize: Long,

    @JsonProperty("ResourceCategory")
    @field:NotBlank(message = "ResourceCategory cannot be empty")
    val resourceCategory: String,

    @JsonProperty("ResourceType")
    @field:NotBlank(message = "ResourceType cannot be empty")
    val resourceType: String,

    @JsonProperty("DirectoryID")
    @field:NotBlank(message = "DirectoryID cannot be empty")
    val directoryID: String,
)

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterResourceConfirmVo(
    @JsonProperty("ID")
    val id: Int,

    @JsonProperty("Cert")
    val cert: String,
)

class RegisterResourceDto(
    val id: Int,
    val cert: String
)
