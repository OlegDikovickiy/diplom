package ru.netology.nework.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.netology.nework.R
import ru.netology.nework.data.AppSession
import ru.netology.nework.databinding.FragmentSignInBinding

class SignInFragment : Fragment() {

    private var _binding: FragmentSignInBinding? = null
    private val binding: FragmentSignInBinding
        get() = _binding ?: error("FragmentSignInBinding is null")

    private companion object {
        const val TEST_LOGIN = "test"
        const val TEST_PASSWORD = "123456"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.login.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.loginLayout.error = null
            }
        }

        binding.password.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.passwordLayout.error = null
            }
        }

        binding.password.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                signIn()
                true
            } else {
                false
            }
        }

        binding.signInButton.setOnClickListener {
            signIn()
        }

        binding.signUpLink.setOnClickListener {
            findNavController().navigate(R.id.signUpFragment)
        }
    }

    private fun signIn() {
        val login = binding.login.text?.toString()?.trim().orEmpty()
        val password = binding.password.text?.toString()?.trim().orEmpty()

        var isValid = true

        if (login.isBlank()) {
            binding.loginLayout.error = getString(R.string.login_empty_error)
            isValid = false
        } else {
            binding.loginLayout.error = null
        }

        if (password.isBlank()) {
            binding.passwordLayout.error = getString(R.string.password_empty_error)
            isValid = false
        } else {
            binding.passwordLayout.error = null
        }

        if (!isValid) {
            return
        }

        if (login != TEST_LOGIN || password != TEST_PASSWORD) {
            Toast.makeText(
                requireContext(),
                R.string.sign_in_bad_request,
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        AppSession.isAuthenticated = true

        Toast.makeText(
            requireContext(),
            R.string.sign_in_success,
            Toast.LENGTH_SHORT,
        ).show()

        requireActivity().invalidateOptionsMenu()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}