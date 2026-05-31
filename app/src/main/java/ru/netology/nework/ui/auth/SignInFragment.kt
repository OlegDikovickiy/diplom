package ru.netology.nework.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentSignInBinding

class SignInFragment : Fragment() {

    private var _binding: FragmentSignInBinding? = null
    private val binding: FragmentSignInBinding
        get() = _binding ?: error("FragmentSignInBinding is null")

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

        setLoading(true)

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.authRepository.signIn(
                    login = login,
                    password = password,
                )
            }.onSuccess {
                setLoading(false)

                Toast.makeText(
                    requireContext(),
                    R.string.sign_in_success,
                    Toast.LENGTH_SHORT,
                ).show()

                requireActivity().invalidateOptionsMenu()
                findNavController().navigateUp()
            }.onFailure { error ->
                setLoading(false)

                val messageRes = if (error is HttpException && error.code() == HTTP_BAD_REQUEST) {
                    R.string.sign_in_bad_request
                } else {
                    R.string.sign_in_bad_request
                }

                Toast.makeText(
                    requireContext(),
                    messageRes,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.signInButton.isEnabled = !isLoading
        binding.loginLayout.isEnabled = !isLoading
        binding.passwordLayout.isEnabled = !isLoading
        binding.signUpLink.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val HTTP_BAD_REQUEST = 400
    }
}