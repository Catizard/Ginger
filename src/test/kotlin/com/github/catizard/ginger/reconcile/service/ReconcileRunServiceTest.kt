package com.github.catizard.ginger.reconcile.service

import com.github.catizard.ginger.BaseMariaDBTest
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ReconcileRunServiceTest: BaseMariaDBTest() {
}