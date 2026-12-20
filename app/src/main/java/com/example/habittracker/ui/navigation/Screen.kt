package com.example.habittracker.ui.navigation

sealed class Screen(val route : String) {
    object TaskScreen : Screen("task_screen")
    object CalendarScreen : Screen("calendar_screen")
    object SpheresScreen : Screen("spheres_screen")
    object SettingsScreen : Screen("settings_screen")
    object AddTaskScreen : Screen("add_task_screen?taskId={taskId}") {
        fun createRoute(taskId: Long? = null) =
            if (taskId == null) "add_task_screen" else "add_task_screen?taskId=$taskId"
    }
    object AddSphereScreen : Screen("add_sphere_screen?sphereId={sphereId}") {
        fun createRoute(sphereId: Long? = null) =
            if (sphereId == null) "add_sphere_screen" else "add_sphere_screen?sphereId=$sphereId"
    }
    object SphereDetailScreen : Screen("sphere_detail_screen/{sphereId}") {
        fun createRoute(sphereId: Long) = "sphere_detail_screen/$sphereId"
    }
}