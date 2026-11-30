package com.campusone.app.core.navigation

import androidx.navigation.compose.currentBackStackEntryAsState
import com.campusone.app.feature.dashboard.presentation.StudentBottomNavigationBar
import com.campusone.app.feature.dashboard.presentation.StudentBottomTab
import com.campusone.app.feature.dashboard.presentation.StudentDashboardRouter
import com.campusone.app.feature.dashboard.presentation.studentBottomTabFor

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.campusone.app.feature.auth.presentation.LoginScreen
import com.campusone.app.feature.auth.presentation.OtpVerificationScreen
import com.campusone.app.feature.auth.presentation.PendingVerificationScreen
import com.campusone.app.feature.auth.presentation.PasswordResetScreen
import com.campusone.app.feature.auth.presentation.SplashScreen
import com.campusone.app.feature.dashboard.presentation.AllModulesScreen
import com.campusone.app.feature.admin.users.presentation.AdminUserProvisioningScreen
import com.campusone.app.feature.profile.presentation.ProfileScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier

// Admin / Syllabus / Communication screens
import com.campusone.app.feature.admin.oversight.presentation.AdminOversightScreen
import com.campusone.app.feature.admin.users.presentation.AdminManagedUsersScreen
import com.campusone.app.feature.admin.masterdata.presentation.AdminMasterDataScreen
import com.campusone.app.feature.academic.lifecycle.presentation.search.AdminStudentSearchScreen
import com.campusone.app.feature.academic.lifecycle.presentation.details.AdminStudentAcademicDetailsScreen
import com.campusone.app.feature.academic.lifecycle.presentation.promotion.AdminPromotionScreen
import com.campusone.app.feature.academic.lifecycle.presentation.operation.AdminPromotionOperationScreen
import com.campusone.app.feature.academic.lifecycle.presentation.sectionchange.AdminSectionChangeScreen
import com.campusone.app.feature.academic.lifecycle.presentation.correction.AdminAcademicCorrectionScreen
import com.campusone.app.feature.admin.communication.presentation.dashboard.AdminCommunicationDashboardScreen
import com.campusone.app.feature.admin.communication.presentation.notices.AdminNoticeListScreen
import com.campusone.app.feature.admin.communication.presentation.events.AdminEventListScreen
import com.campusone.app.feature.syllabus.presentation.SyllabusOverviewScreen
import com.campusone.app.feature.syllabus.presentation.SubjectSyllabusDetailsScreen
import com.campusone.app.feature.syllabus.admin.presentation.AdminSyllabusVersionListScreen
import com.campusone.app.feature.syllabus.admin.presentation.AdminSyllabusVersionDetailsScreen
import com.campusone.app.feature.syllabus.admin.presentation.AdminSyllabusUploadScreen
import com.campusone.app.feature.syllabus.admin.presentation.AdminSyllabusEditScreen
import com.campusone.app.feature.notices.presentation.NoticeDetailsScreen
import com.campusone.app.feature.notices.presentation.NoticeFormScreen
import com.campusone.app.feature.events.presentation.EventDetailsScreen
import com.campusone.app.feature.events.presentation.EventFormScreen
import com.campusone.app.feature.events.presentation.EventListScreen
import com.campusone.app.feature.events.presentation.TeacherEventListScreen
import com.campusone.app.feature.notices.presentation.NoticeListScreen
import com.campusone.app.feature.notices.presentation.TeacherNoticeListScreen
import com.campusone.app.feature.classes.presentation.TimetableScreen
import com.campusone.app.feature.attendance.presentation.AttendanceSummaryScreen
import com.campusone.app.feature.attendance.presentation.AttendanceDetailsScreen
import com.campusone.app.feature.attendance.presentation.MarkAttendanceScreen
import com.campusone.app.feature.classes.presentation.ClassDetailsScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String,
    isLoggedIn: Boolean,
    onLoginSuccess: () -> Unit
) {
    val studentNavigationEnabled = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val selectedStudentTab = studentBottomTabFor(currentRoute)

    androidx.compose.material3.Scaffold(
        bottomBar = {
            if (studentNavigationEnabled.value) {
                selectedStudentTab?.let { selectedTab ->
                    StudentBottomNavigationBar(selectedTab = selectedTab) { tab ->
                        val destination = when (tab) {
                            StudentBottomTab.HOME -> Screen.Dashboard.route
                            StudentBottomTab.SCHEDULE -> Screen.Timetable.route
                            StudentBottomTab.MODULES -> Screen.AllModules.createRoute("STUDENT")
                            StudentBottomTab.NOTICES -> Screen.NoticeList.route
                            StudentBottomTab.PROFILE -> Screen.Profile.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    ) { contentPadding ->
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.padding(contentPadding)
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                isLoggedIn = isLoggedIn,
                onAuthenticated = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onLoginClick = {
                    navController.navigate(Screen.Login.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = onLoginSuccess,
                onForgotPassword = { email, collegeCode ->
                    navController.navigate(Screen.PasswordReset.createRoute(email, collegeCode))
                }
            )
        }

        composable(
            route = Screen.PasswordReset.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType; defaultValue = "" },
                navArgument("collegeCode") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            PasswordResetScreen(
                email = entry.arguments?.getString("email").orEmpty(),
                collegeCode = entry.arguments?.getString("collegeCode").orEmpty(),
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.OtpVerification.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("collegeCode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val collegeCode = backStackEntry.arguments?.getString("collegeCode") ?: ""

            OtpVerificationScreen(
                email = email,
                collegeCode = collegeCode,
                onBackClick = { navController.popBackStack() },
                onVerified = onLoginSuccess,
                onPendingVerification = {
                    navController.navigate(Screen.PendingVerification.route) {
                        popUpTo(Screen.Login.route) { inclusive = false }
                    }
                }
            )
        }

        composable(Screen.PendingVerification.route) {
            PendingVerificationScreen(
                onBackToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.PendingVerification.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            StudentDashboardRouter(
                onClassesClick = {
                    navController.navigate(Screen.Timetable.route)
                },
                onClassClick = { sessionId ->
                    navController.navigate(Screen.ClassDetails.createRoute(sessionId))
                },
                onSyllabusClick = {
                    navController.navigate(Screen.SyllabusOverview.route)
                },
                onNoticesClick = {
                    navController.navigate(Screen.NoticeList.route)
                },
                onNoticeClick = { noticeId ->
                    navController.navigate(Screen.NoticeDetails.createRoute(noticeId))
                },
                onEventsClick = {
                    navController.navigate(Screen.EventList.route)
                },
                onEventClick = { eventId ->
                    navController.navigate(Screen.EventDetails.createRoute(eventId))
                },
                onAllModulesClick = { role ->
                    navController.navigate(Screen.AllModules.createRoute(role))
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                },
                onAttendanceClick = {
                    navController.navigate(Screen.AttendanceSummary.route)
                },
                onStudentRoleDetected = { isStudent ->
                    studentNavigationEnabled.value = isStudent
                }
            )
        }

        composable(
            route = Screen.AllModules.route,
            arguments = listOf(navArgument("userRole") { type = NavType.StringType })
        ) { backStackEntry ->
            val userRole = backStackEntry.arguments?.getString("userRole") ?: ""
            AllModulesScreen(
                userRole = userRole,
                onBackClick = { navController.popBackStack() },
                onModuleClick = { module ->
                    when (module) {
                        "timetable" -> navController.navigate(Screen.Timetable.route)
                        "attendance" -> navController.navigate(Screen.AttendanceSummary.route)
                        "notices" -> navController.navigate(Screen.NoticeList.route)
                        "events" -> navController.navigate(Screen.EventList.route)
                        "syllabus" -> navController.navigate(Screen.SyllabusOverview.route)
                        "admin_user_provisioning" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminUserProvisioning.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "admin_master_data" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminMasterData.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "admin_oversight" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminOversight.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "admin_academic" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminAcademic.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "admin_communication" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminCommunication.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "admin_syllabus" -> if (userRole == "ADMIN") {
                            navController.navigate(Screen.AdminSyllabus.route)
                        } else {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "manage_notices" -> when (userRole) {
                            "ADMIN" -> navController.navigate(Screen.AdminNotices.route)
                            "TEACHER" -> navController.navigate(Screen.TeacherNotices.route)
                            else -> navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        "manage_events" -> when (userRole) {
                            "ADMIN" -> navController.navigate(Screen.AdminEvents.route)
                            "TEACHER" -> navController.navigate(Screen.TeacherEvents.route)
                            else -> navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                        else -> {
                            navController.navigate(Screen.FeaturePlaceholder.createRoute(module))
                        }
                    }
                }
            )
        }

        composable(Screen.Timetable.route) {
            TimetableScreen(
                onClassClick = { sessionId ->
                    navController.navigate(Screen.ClassDetails.createRoute(sessionId))
                }
            )
        }

        composable(
            route = Screen.ClassDetails.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) {
            ClassDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onMarkAttendanceClick = { sessionId ->
                    navController.navigate(Screen.MarkAttendance.createRoute(sessionId))
                }
            )
        }

        composable(
            route = Screen.MarkAttendance.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) {
            MarkAttendanceScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.AttendanceSummary.route) {
            AttendanceSummaryScreen(
                onBackClick = { navController.popBackStack() },
                onSubjectClick = { subjectId, subjectName ->
                    navController.navigate(Screen.AttendanceDetails.createRoute(subjectId, subjectName))
                }
            )
        }

        composable(
            route = Screen.AttendanceDetails.route,
            arguments = listOf(
                navArgument("subjectId") { type = NavType.StringType },
                navArgument("subjectName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName").orEmpty()
            AttendanceDetailsScreen(
                subjectName = subjectName,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.NoticeList.route) {
            NoticeListScreen(
                onBackClick = { navController.popBackStack() },
                onNoticeClick = { noticeId -> navController.navigate(Screen.NoticeDetails.createRoute(noticeId)) }
            )
        }

        composable(Screen.EventList.route) {
            EventListScreen(
                onBackClick = { navController.popBackStack() },
                onEventClick = { eventId -> navController.navigate(Screen.EventDetails.createRoute(eventId)) }
            )
        }

        composable(Screen.TeacherNotices.route) {
            TeacherNoticeListScreen(
                onBackClick = { navController.popBackStack() },
                onCreateClick = { navController.navigate("notice-form") },
                onNoticeClick = { noticeId -> navController.navigate(Screen.NoticeDetails.createRoute(noticeId)) }
            )
        }

        composable(Screen.TeacherEvents.route) {
            TeacherEventListScreen(
                onBackClick = { navController.popBackStack() },
                onCreateClick = { navController.navigate("event-form") },
                onEventClick = { eventId -> navController.navigate(Screen.EventDetails.createRoute(eventId)) }
            )
        }

        composable(Screen.AdminUserProvisioning.route) {
            AdminUserProvisioningScreen(
                onBackClick = { navController.popBackStack() },
                onManageUsersClick = { navController.navigate(Screen.AdminManagedUsers.route) }
            )
        }

        composable(Screen.AdminManagedUsers.route) {
            AdminManagedUsersScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.AdminMasterData.route) {
            AdminMasterDataScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.AdminOversight.route) {
            AdminOversightScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.AdminAcademic.route) {
            AdminStudentSearchScreen(
                onBackClick = { navController.popBackStack() },
                onStudentClick = { studentId ->
                    navController.navigate(Screen.AdminStudentDetails.createRoute(studentId))
                }
            )
        }

        composable(
            route = Screen.AdminStudentDetails.route,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
            AdminStudentAcademicDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onPromoteClick = { id -> navController.navigate(Screen.AdminPromotion.createRoute(id)) },
                onSectionChangeClick = { id -> navController.navigate(Screen.AdminSectionChange.createRoute(id)) },
                onCorrectionClick = { historyId ->
                    navController.navigate(Screen.AdminCorrection.createRoute(studentId, historyId))
                }
            )
        }

        composable(
            route = Screen.AdminPromotion.route,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) {
            AdminPromotionScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = { operationId ->
                    navController.navigate(Screen.AdminPromotionOperation.createRoute(operationId))
                }
            )
        }

        composable(
            route = Screen.AdminPromotionOperation.route,
            arguments = listOf(navArgument("operationId") { type = NavType.StringType })
        ) {
            AdminPromotionOperationScreen(onBackClick = { navController.popBackStack() })
        }

        composable(
            route = Screen.AdminSectionChange.route,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) {
            AdminSectionChangeScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = { operationId ->
                    navController.navigate(Screen.AdminPromotionOperation.createRoute(operationId))
                }
            )
        }

        composable(
            route = Screen.AdminCorrection.route,
            arguments = listOf(
                navArgument("studentId") { type = NavType.StringType },
                navArgument("historyId") { type = NavType.StringType }
            )
        ) {
            AdminAcademicCorrectionScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = { operationId ->
                    navController.navigate(Screen.AdminPromotionOperation.createRoute(operationId))
                }
            )
        }

        composable(Screen.AdminCommunication.route) {
            AdminCommunicationDashboardScreen(
                onBackClick = { navController.popBackStack() },
                onManageNoticesClick = { navController.navigate(Screen.AdminNotices.route) },
                onManageEventsClick = { navController.navigate(Screen.AdminEvents.route) }
            )
        }

        composable(Screen.AdminNotices.route) {
            AdminNoticeListScreen(
                onBackClick = { navController.popBackStack() },
                onNoticeClick = { noticeId -> navController.navigate(Screen.NoticeDetails.createRoute(noticeId)) }
            )
        }

        composable(Screen.AdminEvents.route) {
            AdminEventListScreen(
                onBackClick = { navController.popBackStack() },
                onEventClick = { eventId -> navController.navigate(Screen.EventDetails.createRoute(eventId)) }
            )
        }

        composable(Screen.AdminSyllabus.route) {
            AdminSyllabusVersionListScreen(
                onBackClick = { navController.popBackStack() },
                onVersionClick = { versionId ->
                    navController.navigate(Screen.AdminSyllabusVersionDetails.createRoute(versionId))
                },
                onUploadClick = { navController.navigate(Screen.AdminSyllabusUpload.route) }
            )
        }

        composable(
            route = Screen.AdminSyllabusVersionDetails.route,
            arguments = listOf(navArgument("versionId") { type = NavType.StringType })
        ) {
            AdminSyllabusVersionDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onEditUnitClick = { unitId, title ->
                    navController.navigate(Screen.AdminSyllabusEdit.createUnitRoute(unitId, title))
                },
                onEditTopicClick = { topicId, title, description ->
                    navController.navigate(Screen.AdminSyllabusEdit.createTopicRoute(topicId, title, description))
                }
            )
        }

        composable(Screen.AdminSyllabusUpload.route) {
            AdminSyllabusUploadScreen(
                onBackClick = { navController.popBackStack() },
                onUploadSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AdminSyllabusEdit.route,
            arguments = listOf(
                navArgument("unitId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("topicId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("initialTitle") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("initialDescription") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) {
            AdminSyllabusEditScreen(
                onBackClick = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }

        composable(Screen.SyllabusOverview.route) {
            SyllabusOverviewScreen(
                onBackClick = { navController.popBackStack() },
                onSubjectClick = { subjectId, subjectName -> navController.navigate(Screen.SubjectSyllabusDetails.createRoute(subjectId, subjectName)) }
            )
        }

        composable(
            route = Screen.SubjectSyllabusDetails.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType }, navArgument("subjectName") { type = NavType.StringType })
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Subject"
            SubjectSyllabusDetailsScreen(
                subjectName = subjectName,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.NoticeDetails.route,
            arguments = listOf(navArgument("noticeId") { type = NavType.StringType })
        ) {
            NoticeDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onEditClick = { noticeId -> navController.navigate(Screen.NoticeForm.createRoute(noticeId)) }
            )
        }

        composable(
            route = Screen.EventDetails.route,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) {
            EventDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onEditClick = { eventId -> navController.navigate(Screen.EventForm.createRoute(eventId)) }
            )
        }

        composable(
            route = Screen.NoticeForm.route,
            arguments = listOf(
                navArgument("noticeId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            NoticeFormScreen(onBackClick = { navController.popBackStack() })
        }

        composable(
            route = Screen.EventForm.route,
            arguments = listOf(
                navArgument("eventId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            EventFormScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.FeaturePlaceholder.route,
            arguments = listOf(navArgument("featureName") { type = NavType.StringType })
        ) { backStackEntry ->
            val featureName = backStackEntry.arguments?.getString("featureName") ?: "Feature"
            Scaffold { paddingValues ->
                Text(
                    text = "$featureName is not part of this navigation phase yet.",
                    modifier = Modifier.padding(paddingValues),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
}
