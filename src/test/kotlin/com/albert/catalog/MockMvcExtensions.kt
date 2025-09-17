package com.albert.catalog

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockHttpServletRequestDsl
import org.springframework.test.web.servlet.MockMvcResultMatchersDsl
import java.util.Base64

fun MockHttpServletRequestDsl.addAcceptHeader(acceptHeader: String) {
    header(HttpHeaders.ACCEPT, acceptHeader)
}

fun MockHttpServletRequestDsl.addJsonContent(content: String) {
    this.contentType = MediaType.APPLICATION_JSON
    this.content = content
}

fun MockHttpServletRequestDsl.addBasicAuthHeader(username: String, password: String) {
    val credentials = "$username:$password"
    val encodedCredentials = Base64.getEncoder().encodeToString(credentials.toByteArray())
    header(HttpHeaders.AUTHORIZATION, "Basic $encodedCredentials")
}

fun MockMvcResultMatchersDsl.jsonContent(expectedJson: String) {
    this.content {
        json(expectedJson.trimIndent())
    }
}

fun createMockCsvFile(filename: String, content: String): MockMultipartFile {
    return MockMultipartFile(
        "file",
        filename,
        MediaType.TEXT_PLAIN_VALUE,
        content.toByteArray()
    )
}
