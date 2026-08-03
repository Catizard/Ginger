package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.BaseMariaDBTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class FilesServiceTest : BaseMariaDBTest() {

    @Autowired
    lateinit var fileEntryService: FilesService
}