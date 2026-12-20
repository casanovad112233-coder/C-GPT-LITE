package com.cgptlite.app.settings

import android.content.Context

class ProviderPreferenceStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "cgpt_local_settings", Context.MODE_PRIVATE
    )

    fun preferredProvider(): String =
        preferences.getString(KEY_PREFERRED_PROVIDER, DEFAULT_PROVIDER) ?: DEFAULT_PROVIDER

    fun setPreferredProvider(provider: String) {
        require(provider in SUPPORTED_PROVIDERS)
        check(preferences.edit().putString(KEY_PREFERRED_PROVIDER, provider).commit()) {
            "Could not save the provider preference."
        }
    }

    companion object {
        const val DEFAULT_PROVIDER = "OpenAI"
        val SUPPORTED_PROVIDERS = setOf("OpenAI", "Gemini", "Claude", "Grok", "DeepSeek", "Z.AI GLM")
        private const val KEY_PREFERRED_PROVIDER = "preferred_provider"
    }
}
