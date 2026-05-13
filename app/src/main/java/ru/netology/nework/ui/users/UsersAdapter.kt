package ru.netology.nework.ui.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.databinding.ItemUserBinding
import ru.netology.nework.model.User

class UsersAdapter(
    private val users: List<User>,
    private val onUserClick: (User) -> Unit,
) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return UserViewHolder(binding, onUserClick)
    }

    override fun getItemCount(): Int = users.size

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    class UserViewHolder(
        private val binding: ItemUserBinding,
        private val onUserClick: (User) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.avatar.text = user.name.firstOrNull()?.uppercase() ?: "?"
            binding.name.text = user.name
            binding.login.text = "@${user.login}"

            binding.card.setOnClickListener {
                onUserClick(user)
            }
        }
    }
}