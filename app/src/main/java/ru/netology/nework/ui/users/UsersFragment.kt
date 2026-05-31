package ru.netology.nework.ui.users

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentUsersBinding
import ru.netology.nework.model.User

class UsersFragment : Fragment(R.layout.fragment_users) {

    private var _binding: FragmentUsersBinding? = null
    private val binding: FragmentUsersBinding
        get() = _binding ?: error("FragmentUsersBinding is null")

    private lateinit var adapter: UsersAdapter
    private var allUsers: List<User> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentUsersBinding.bind(view)

        adapter = UsersAdapter(
            users = emptyList(),
            onUserClick = { user ->
                findNavController().navigate(
                    R.id.action_usersFragment_to_userDetailsFragment,
                    bundleOf("userId" to user.id),
                )
            },
        )

        binding.usersList.adapter = adapter

        setupSearch()
        loadUsers()
    }

    private fun setupSearch() {
        binding.search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int,
                ) {
                    filterUsers(s?.toString().orEmpty())
                }

                override fun afterTextChanged(s: Editable?) = Unit
            },
        )
    }

    private fun loadUsers() {
        binding.progress.isVisible = true
        binding.error.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.usersRepository.getUsers()
            }.onSuccess { users ->
                allUsers = users
                showUsers(users)
            }.onFailure { error ->
                Log.e("UsersFragment", "Users loading error", error)

                allUsers = emptyList()
                showUsers(emptyList())

                binding.error.isVisible = true
            }
        }
    }

    private fun filterUsers(query: String) {
        val normalizedQuery = query.trim().lowercase()

        if (normalizedQuery.isBlank()) {
            showUsers(allUsers)
            return
        }

        val filteredUsers = allUsers.filter { user ->
            user.login.lowercase().contains(normalizedQuery) ||
                    user.name.lowercase().contains(normalizedQuery)
        }

        showUsers(filteredUsers)
    }

    private fun showUsers(users: List<User>) {
        binding.progress.isVisible = false
        adapter.submitList(users)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}