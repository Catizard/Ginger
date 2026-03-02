package com.github.catizard.ginger.files

import java.util.Date

class HealthReportDto(
    val fileCount: Int,
    val missCount: Int,
    val processDate: Date
)