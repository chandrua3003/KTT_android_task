package com.example.ktt_task.ui.auth

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ktt_task.databinding.ItemLoggedUserBinding

data class Account(val id: String, val name: String, val email: String)

class UserAccountAdapter(
    private val accounts: List<Account>,
    private val onClick: (Account) -> Unit,
) : RecyclerView.Adapter<UserAccountAdapter.AccountViewHolder>() {

    inner class AccountViewHolder(val binding: ItemLoggedUserBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(account: Account) {
            binding.tvName.text = account.name
            binding.tvmail.text = account.email
            binding.tvInitial.text = account.name.trim().firstOrNull()?.uppercase().orEmpty()
            binding.root.setOnClickListener { onClick(account) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountViewHolder {
        val binding = ItemLoggedUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AccountViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AccountViewHolder, position: Int) {
        holder.bind(accounts[position])
    }

    override fun getItemCount() = accounts.size
}
