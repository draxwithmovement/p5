package com.example.mahasiswaapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mahasiswaapp.ui.screens.*
import com.example.mahasiswaapp.ui.theme.MahasiswaAppTheme

object Routes {
    const val Home = "home"
    const val MahasiswaList = "mahasiswa_list"
    const val DosenList = "dosen_list"
    const val MahasiswaForm = "mahasiswa_form"
    const val MahasiswaEdit = "mahasiswa_edit/{nim}"
    const val MahasiswaDetail = "mahasiswa_detail/{nim}" // <- placeholder {nim} wajib

    fun mahasiswaDetailRoute(nim: String): String =
        "mahasiswa_detail/${Uri.encode(nim)}"

    fun mahasiswaEditRoute(nim: String): String =
        "mahasiswa_edit/${Uri.encode(nim)}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MahasiswaAppTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Routes.Home,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    // Home
                    composable(Routes.Home) {
                        HomeScreen(
                            onMahasiswaListClick = { navController.navigate(Routes.MahasiswaList) },
                            onDosenListClick = { navController.navigate(Routes.DosenList) }
                        )
                    }

                    // Mahasiswa list (single definition, cocok dengan MahasiswaListScreen.kt yang Anda punya)
                    composable(Routes.MahasiswaList) {
                        MahasiswaListScreen(
                            onMahasiswaClick = { mahasiswa ->
                                mahasiswa.nim?.let { nim ->
                                    navController.navigate(Routes.mahasiswaDetailRoute(nim))
                                }
                            },
                            onAddMahasiswaClick = {
                                navController.navigate(Routes.MahasiswaForm)
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // Dosen list
                    composable(Routes.DosenList) {
                        DosenListScreen(onNavigateBack = { navController.popBackStack() })
                    }

                    // Mahasiswa detail (pakai navArgument "nim")
                    composable(
                        route = Routes.MahasiswaDetail,
                        arguments = listOf(navArgument("nim") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val nim = backStackEntry.arguments?.getString("nim") ?: ""
                        MahasiswaDetailScreen(
                            nim = nim,
                            onNavigateBack = { navController.popBackStack() },
                            onEditMahasiswa = { nimToEdit ->
                                navController.navigate(Routes.mahasiswaEditRoute(nimToEdit))
                            },
                            onDeleteSuccess = {
                                // beri tahu previous entry untuk refresh jika perlu
                                navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshMahasiswa", true)
                                navController.popBackStack()
                            }
                        )
                    }

                    // Tambah mahasiswa
                    composable(Routes.MahasiswaForm) {
                        MahasiswaFormScreen(
                            onNavigateBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshMahasiswa", true)
                                navController.popBackStack()
                            }
                        )
                    }

                    // Edit mahasiswa (route dengan arg nim)
                    composable(
                        route = Routes.MahasiswaEdit,
                        arguments = listOf(navArgument("nim") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val nim = backStackEntry.arguments?.getString("nim") ?: ""
                        MahasiswaEditScreen(
                            nim = nim,
                            onNavigateBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshMahasiswa", true)
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
