package ru.netology.nework.ui.users

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.netology.nework.R
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentUsersBinding

class UsersFragment : Fragment(R.layout.fragment_users) {

    private var _binding: FragmentUsersBinding? = null
    private val binding: FragmentUsersBinding
        get() = _binding ?: error("FragmentUsersBinding is null")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentUsersBinding.bind(view)

        binding.usersList.adapter = UsersAdapter(
            users = FakeRepository.users,
            onUserClick = { user ->
                findNavController().navigate(
                    R.id.action_usersFragment_to_userDetailsFragment,
                    bundleOf("userId" to user.id),
                )
            },
        )
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}