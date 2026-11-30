package com.campusone.app.core.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object PasswordReset : Screen("password-reset?email={email}&collegeCode={collegeCode}") {
        fun createRoute(email: String, collegeCode: String): String =
            "password-reset?email=${java.net.URLEncoder.encode(email, "UTF-8")}&collegeCode=${java.net.URLEncoder.encode(collegeCode, "UTF-8")}"
    }
    object OtpVerification : Screen("otp-verification/{email}/{collegeCode}") {
        fun createRoute(email: String, collegeCode: String): String =
            "otp-verification/${java.net.URLEncoder.encode(email, "UTF-8")}/${java.net.URLEncoder.encode(collegeCode, "UTF-8") }"
    }
    object PendingVerification : Screen("pending-verification")
    object Dashboard : Screen("dashboard")
    object Timetable : Screen("timetable")
    object ClassDetails : Screen("class-details/{sessionId}") {
        fun createRoute(sessionId: String): String =
            "class-details/${java.net.URLEncoder.encode(sessionId, "UTF-8")}"
    }
    object MarkAttendance : Screen("mark-attendance/{sessionId}") {
        fun createRoute(sessionId: String): String =
            "mark-attendance/${java.net.URLEncoder.encode(sessionId, "UTF-8")}"
    }
    object AttendanceSummary : Screen("attendance-summary")
    object AttendanceDetails : Screen("attendance-details/{subjectId}/{subjectName}") {
        fun createRoute(subjectId: String, subjectName: String): String =
            "attendance-details/${java.net.URLEncoder.encode(subjectId, "UTF-8")}/${java.net.URLEncoder.encode(subjectName, "UTF-8")}"
    }
    object NoticeList : Screen("notices")
    object EventList : Screen("events")
    object TeacherNotices : Screen("teacher-notices")
    object TeacherEvents : Screen("teacher-events")
    object AdminUserProvisioning : Screen("admin-user-provisioning")
    object AdminManagedUsers : Screen("admin-managed-users")
    object AdminMasterData : Screen("admin-master-data")

    // Admin feature entry screens
    object AdminOversight : Screen("admin-oversight")
    object AdminAcademic : Screen("admin-academic")
    object AdminStudentDetails : Screen("admin-student/{studentId}") {
        fun createRoute(studentId: String): String =
            "admin-student/${java.net.URLEncoder.encode(studentId, "UTF-8") }"
    }
    object AdminPromotion : Screen("admin-promotion/{studentId}") {
        fun createRoute(studentId: String): String =
            "admin-promotion/${java.net.URLEncoder.encode(studentId, "UTF-8") }"
    }
    object AdminPromotionOperation : Screen("admin-promotion-operation/{operationId}") {
        fun createRoute(operationId: String): String =
            "admin-promotion-operation/${java.net.URLEncoder.encode(operationId, "UTF-8")}"
    }
    object AdminSectionChange : Screen("admin-section-change/{studentId}") {
        fun createRoute(studentId: String): String =
            "admin-section-change/${java.net.URLEncoder.encode(studentId, "UTF-8")}"
    }
    object AdminCorrection : Screen("admin-correction/{studentId}/{historyId}") {
        fun createRoute(studentId: String, historyId: String): String =
            "admin-correction/${java.net.URLEncoder.encode(studentId, "UTF-8")}/${java.net.URLEncoder.encode(historyId, "UTF-8")}"
    }

    object AdminCommunication : Screen("admin-communication")
    object AdminNotices : Screen("admin-notices")
    object AdminEvents : Screen("admin-events")

    object AdminSyllabus : Screen("admin-syllabus")

    object AllModules : Screen("all-modules/{userRole}") {
        fun createRoute(userRole: String): String =
            "all-modules/${java.net.URLEncoder.encode(userRole, "UTF-8") }"
    }
    object Profile : Screen("profile")
    object FeaturePlaceholder : Screen("feature/{featureName}") {
        fun createRoute(featureName: String): String =
            "feature/${java.net.URLEncoder.encode(featureName, "UTF-8") }"
    }

    // Syllabus screens
    object SyllabusOverview : Screen("syllabus-overview")
    object SubjectSyllabusDetails : Screen("subject-syllabus/{subjectId}/{subjectName}") {
        fun createRoute(subjectId: String, subjectName: String): String =
            "subject-syllabus/${java.net.URLEncoder.encode(subjectId, "UTF-8")}/${java.net.URLEncoder.encode(subjectName, "UTF-8") }"
    }

    // Notice / Event details
    object NoticeDetails : Screen("notice/{noticeId}") {
        fun createRoute(noticeId: String): String =
            "notice/${java.net.URLEncoder.encode(noticeId, "UTF-8") }"
    }
    object NoticeForm : Screen("notice-form?noticeId={noticeId}") {
        fun createRoute(noticeId: String): String =
            "notice-form?noticeId=${java.net.URLEncoder.encode(noticeId, "UTF-8")}"
    }
    object EventDetails : Screen("event/{eventId}") {
        fun createRoute(eventId: String): String =
            "event/${java.net.URLEncoder.encode(eventId, "UTF-8") }"
    }
    object EventForm : Screen("event-form?eventId={eventId}") {
        fun createRoute(eventId: String): String =
            "event-form?eventId=${java.net.URLEncoder.encode(eventId, "UTF-8")}"
    }

    object AdminSyllabusVersionDetails : Screen("admin-syllabus-version/{versionId}") {
        fun createRoute(versionId: String): String =
            "admin-syllabus-version/${java.net.URLEncoder.encode(versionId, "UTF-8")}"
    }
    object AdminSyllabusUpload : Screen("admin-syllabus-upload")
    object AdminSyllabusEdit : Screen("admin-syllabus-edit?unitId={unitId}&topicId={topicId}&initialTitle={initialTitle}&initialDescription={initialDescription}") {
        fun createUnitRoute(unitId: String, title: String): String =
            "admin-syllabus-edit?unitId=${java.net.URLEncoder.encode(unitId, "UTF-8")}&initialTitle=${java.net.URLEncoder.encode(title, "UTF-8")}"

        fun createTopicRoute(topicId: String, title: String, description: String?): String =
            "admin-syllabus-edit?topicId=${java.net.URLEncoder.encode(topicId, "UTF-8")}&initialTitle=${java.net.URLEncoder.encode(title, "UTF-8")}&initialDescription=${java.net.URLEncoder.encode(description.orEmpty(), "UTF-8")}"
    }
}
