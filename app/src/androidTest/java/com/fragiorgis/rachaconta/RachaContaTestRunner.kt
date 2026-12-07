package com.fragiorgis.rachaconta

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import java.io.File

class RachaContaTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, AppDeTeste::class.java.name, context)
}

class AppDeTeste : Application() {
    override fun getNoBackupFilesDir(): File =
        File(cacheDir, "historico-teste").apply { mkdirs() }
}
