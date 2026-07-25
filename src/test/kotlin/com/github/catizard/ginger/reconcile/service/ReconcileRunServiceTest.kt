package com.github.catizard.ginger.reconcile.service

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.reconcile.QueryReconcileRunVo
import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ReconcileRunServiceTest: BaseMariaDBTest() {
    @Autowired
    private lateinit var reconcileRunService: ReconcileRunService

    @Nested
    @Transactional()
    inner class SmokeTest {
        @Test
        fun `end properly`() {
            val run = reconcileRunService.start(ReconcileRunType.AUDIT_MISMATCH_FILES)
            // Pretend we are doing a heavy task
            Thread.sleep(1000)
            reconcileRunService.endProperly(run)

            val reconcileRuns = reconcileRunService.selectList(QueryReconcileRunVo())
            assertEquals(1, reconcileRuns.size)
            assertEquals(reconcileRuns[0].result, "O")
            assertNotEquals(reconcileRuns[0].triggerBy, "")
            assertNotNull(reconcileRuns[0].endAt)
            assertNotNull(reconcileRuns[0].elapsedTime)

            reconcileRunService.delete(run.id)
        }

        @Test
        fun `end abnormally`() {
            val run = reconcileRunService.start(ReconcileRunType.AUDIT_MISMATCH_FILES)
            try {
                throw RuntimeException("TEST")
            } catch (ex: Exception) {
                reconcileRunService.endWithException(run, ex)
            }

            val reconcileRuns = reconcileRunService.selectList(QueryReconcileRunVo())
            assertEquals(1, reconcileRuns.size)
            assertEquals(reconcileRuns[0].result, "E")
            assertEquals(reconcileRuns[0].message, "TEST")
            assertNotEquals(reconcileRuns[0].triggerBy, "")
            assertNotNull(reconcileRuns[0].endAt)
            assertNotNull(reconcileRuns[0].elapsedTime)

            reconcileRunService.delete(run.id)
        }
    }
}