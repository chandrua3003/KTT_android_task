package com.example.ktt_task.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.ktt_task.data.SessionManager
import com.example.ktt_task.data.UserRepository
import com.example.ktt_task.common.BaseActivity
import com.example.ktt_task.databinding.ActivityLoginBinding
import com.example.ktt_task.location.LocationScheduler
import com.example.ktt_task.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>(ActivityLoginBinding::inflate) {

    @Inject
    lateinit var userRepository: UserRepository

    @Inject
    lateinit var session: SessionManager

    private var signupMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        applyMode()

        binding.tvToggle.setOnClickListener {
            signupMode = !signupMode
            applyMode()
        }

        binding.btnSubmit.setOnClickListener { submit() }
    }

    private fun applyMode() {
        binding.tilName.isVisible = signupMode
        if (signupMode) {
            binding.tvTitle.text = "Create account"
            binding.tvSubtitle.text = "Sign up to get started"
            binding.btnSubmit.text = "Sign up"
            binding.tvToggle.text = "Already have an account? Login"
        } else {
            binding.tvTitle.text = "Welcome back"
            binding.tvSubtitle.text = "Login to continue"
            binding.btnSubmit.text = "Login"
            binding.tvToggle.text = "Don't have an account? Sign up"
        }
    }

    private fun submit() {
        val name = binding.etName.text?.toString().orEmpty()
        val email = binding.etEmail.text?.toString().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (email.isBlank() || password.isBlank() || (signupMode && name.isBlank())) {
            toast("Please fill all fields")
            return
        }

        binding.btnSubmit.isEnabled = false
        lifecycleScope.launch {
            val result = if (signupMode) {
                userRepository.signup(name, email, password)
            } else {
                userRepository.login(email, password)
            }
            binding.btnSubmit.isEnabled = true
            result.onSuccess { userId ->
                session.signIn(userId)
                LocationScheduler.schedule(applicationContext)
                goToMain()
            }.onFailure {
                toast(it.message ?: "Something went wrong")
            }
        }
    }

    private fun goToMain() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
