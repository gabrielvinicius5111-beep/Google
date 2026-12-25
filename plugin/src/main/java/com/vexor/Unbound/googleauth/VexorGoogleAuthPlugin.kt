package com.vexor.unbound.googleauth

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

class VexorGoogleAuthPlugin(godot: Godot) : GodotPlugin(godot) {
    companion object {
        private const val REQUEST_GOOGLE_SIGN_IN = 4817
        // Substitua pelo OAuth Client ID do tipo WEB (server client ID), não pelo Android Client ID.
        private const val SERVER_CLIENT_ID = "423068134057-rrjd0tdhf3ngebug3gohfnfvcn5fogon.apps.googleusercontent.com"
    }

    override fun getPluginName() = "VexorGoogleAuth"

    override fun getPluginSignals(): Set<SignalInfo> = setOf(
        SignalInfo("google_id_token", String::class.java),
        SignalInfo("google_login_error", String::class.java)
    )

    override fun getPluginMethods(): List<String> = listOf("signIn")

    @UsedByGodot
    fun signIn() {
        val activity = getActivity() ?: run {
            emitSignal("google_login_error", "Atividade Android indisponível.")
            return
        }
        if (SERVER_CLIENT_ID.startsWith("423068134057-rrjd0tdhf3ngebug3gohfnfvcn5fogon.apps.googleusercontent.com")) {
            emitSignal("google_login_error", "Configure o Web Client ID no plugin Android.")
            return
        }
        activity.runOnUiThread {
            try {
                val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestIdToken(SERVER_CLIENT_ID)
                    .build()
                val client = GoogleSignIn.getClient(activity, options)
                activity.startActivityForResult(client.signInIntent, REQUEST_GOOGLE_SIGN_IN)
            } catch (e: Exception) {
                emitSignal("google_login_error", e.message ?: "Não foi possível abrir o Google.")
            }
        }
    }

    override fun onMainActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onMainActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_GOOGLE_SIGN_IN) return
        if (resultCode != Activity.RESULT_OK || data == null) {
            emitSignal("google_login_error", "Login cancelado ou não concluído.")
            return
        }
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(data)
                .getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                emitSignal("google_login_error", "Google não retornou ID token. Confira o OAuth Web Client ID.")
            } else {
                emitSignal("google_id_token", idToken)
            }
        } catch (e: ApiException) {
            emitSignal("google_login_error", "Falha Google Sign-In: ${e.statusCode}")
        } catch (e: Exception) {
            emitSignal("google_login_error", e.message ?: "Erro no login Google.")
        }
    }
}
