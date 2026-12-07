package com.sadaqahcode.muslimlauncher.util

import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus.Default
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus.NotDefault
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus.Unknown
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultLauncherDetectorTest {
    @Test
    fun confirmedHomeRoleIsDefault() {
        assertEquals(Default, confirmHomeRole(Default, NotDefault))
    }

    @Test
    fun anotherLauncherIsConfirmedOnlyWhenBothChecksAgree() {
        assertEquals(NotDefault, confirmHomeRole(NotDefault, NotDefault))
        assertEquals(Unknown, confirmHomeRole(NotDefault, Default))
        assertEquals(Unknown, confirmHomeRole(NotDefault, Unknown))
        assertEquals(Unknown, confirmHomeRole(Unknown, NotDefault))
    }
}
