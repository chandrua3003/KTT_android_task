package com.example.ktt_task.ui

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ktt_task.common.BaseActivity
import com.example.ktt_task.data.SessionManager
import com.example.ktt_task.data.UserRepository
import com.example.ktt_task.databinding.ActivityChooseAccountBinding
import com.example.ktt_task.location.LocationScheduler
import com.example.ktt_task.ui.auth.Account
import com.example.ktt_task.ui.auth.LoginActivity
import com.example.ktt_task.ui.auth.UserAccountAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChooseAccountActivity : BaseActivity<ActivityChooseAccountBinding>(
    ActivityChooseAccountBinding::inflate
) {

    @Inject
    lateinit var session: SessionManager

    @Inject
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding.cardAddAccount.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        showAccounts()
    }

    private fun showAccounts() {
        val accounts = session.signedInUserIds.mapNotNull { id ->
            userRepository.getById(id)?.let { Account(id, it.name, it.email) }
        }
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = UserAccountAdapter(accounts) { account ->
            session.switchTo(account.id)
            LocationScheduler.schedule(applicationContext)
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }
}
