package ru.netology.nework.ui.users

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ru.netology.nework.R
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentUserDetailsBinding

class UserDetailsFragment : Fragment(R.layout.fragment_user_details) {

    private var _binding: FragmentUserDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentUserDetailsBinding.bind(view)

        val userId = requireArguments().getLong("userId")
        val user = FakeRepository.getUserById(userId) ?: return

        binding.avatar.text = user.name.firstOrNull()?.uppercase() ?: "?"
        binding.name.text = user.name
        binding.login.text = "@${user.login}"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}