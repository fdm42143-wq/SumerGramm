package com.example

import android.app.Application
import com.example.data.SessionTokenStore
import com.example.data.SupabaseApi

class SumerGramApp : Application() {
    lateinit var api: SupabaseApi
        private set

    lateinit var sessionStore: SessionTokenStore
        private set

    override fun onCreate() {
        super.onCreate()
        api = SupabaseApi()
        sessionStore = SessionTokenStore(this)
    }
}
