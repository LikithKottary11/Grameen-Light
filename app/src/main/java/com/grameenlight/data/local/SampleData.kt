package com.grameenlight.data.local

import com.grameenlight.data.local.entity.EnergyStats
import com.grameenlight.data.local.entity.StreetPole
import com.grameenlight.domain.LightStatus

object SampleData {
    val poles = (1..50).map {
        StreetPole(
            poleId = "P-$it",
            poleNumber = "GL-${100 + it}",
            latitude = 12.9716 + (it * 0.0005),
            longitude = 77.5946 + (it * 0.0005),
            wardName = "Ward ${((it - 1) / 10) + 1}",
            status = LightStatus.Working,
            lastUpdated = System.currentTimeMillis()
        )
    }

    val stats = listOf(
        EnergyStats("2026-05", 18, 132.5, 108.7, 24),
        EnergyStats("2026-04", 11, 86.0, 70.5, 12),
        EnergyStats("2026-03", 8, 64.5, 52.8, 6)
    )
}
