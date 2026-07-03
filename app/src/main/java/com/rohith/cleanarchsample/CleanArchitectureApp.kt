package com.rohith.cleanarchsample

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Base Application class annotated with [HiltAndroidApp] to kickstart Hilt dependency injection.
 */
@HiltAndroidApp
class CleanArchitectureApp : Application()
