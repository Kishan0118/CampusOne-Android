package com.campusone.app.feature.dashboard.presentation

import com.campusone.app.core.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudentDashboardExperienceTest {

    @Test
    fun `student top-level destinations select their bottom navigation item`() {
        assertEquals(StudentBottomTab.HOME, studentBottomTabFor(Screen.Dashboard.route))
        assertEquals(StudentBottomTab.SCHEDULE, studentBottomTabFor(Screen.Timetable.route))
        assertEquals(StudentBottomTab.MODULES, studentBottomTabFor(Screen.AttendanceSummary.route))
        assertEquals(StudentBottomTab.MODULES, studentBottomTabFor(Screen.SyllabusOverview.route))
        assertEquals(StudentBottomTab.MODULES, studentBottomTabFor(Screen.EventList.route))
        assertEquals(StudentBottomTab.MODULES, studentBottomTabFor(Screen.AllModules.route))
        assertEquals(StudentBottomTab.NOTICES, studentBottomTabFor(Screen.NoticeList.route))
        assertEquals(StudentBottomTab.PROFILE, studentBottomTabFor(Screen.Profile.route))
    }

    @Test
    fun `detail and authentication routes do not show student bottom navigation`() {
        assertNull(studentBottomTabFor(Screen.NoticeDetails.route))
        assertNull(studentBottomTabFor(Screen.EventDetails.route))
        assertNull(studentBottomTabFor(Screen.Login.route))
    }
}
