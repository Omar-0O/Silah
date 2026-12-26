package io.github.omar0o.silah.domain.usecase

import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelativeStatus
import javax.inject.Inject

class CalculateRelativeStatusUseCase @Inject constructor() {

    operator fun invoke(
        relative: Relative,
        nowMillis: Long = System.currentTimeMillis()
    ): RelativeStatus {
        if (relative.lastContactDate <= 0L) {
            return RelativeStatus.WARM
        }
        val diffMs = (nowMillis - relative.lastContactDate).coerceAtLeast(0L)
        val diffDays = (diffMs / 86_400_000L).toInt()
        val interval = relative.contactIntervalDays.coerceAtLeast(1)

        return when {
            diffDays >= interval -> RelativeStatus.OVERDUE
            diffDays >= interval / 2 -> RelativeStatus.DUE_SOON
            else -> RelativeStatus.GOOD
        }
    }
}
