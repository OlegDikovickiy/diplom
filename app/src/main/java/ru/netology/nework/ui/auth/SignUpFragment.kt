package ru.netology.nework.ui.auth

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentSignUpBinding

class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding: FragmentSignUpBinding
        get() = _binding ?: error("FragmentSignUpBinding is null")

    private var selectedAvatarUri: Uri? = null

    private val avatarPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) {
            return@registerForActivityResult
        }

        val validationResult = validateAvatar(uri)

        if (validationResult == null) {
            selectedAvatarUri = uri
            binding.avatarPreview.setImageURI(uri)
            binding.avatarPreview.visibility = View.VISIBLE
            binding.avatarPlaceholder.visibility = View.GONE
            binding.avatarError.visibility = View.GONE
        } else {
            selectedAvatarUri = null
            binding.avatarPreview.setImageDrawable(null)
            binding.avatarPreview.visibility = View.GONE
            binding.avatarPlaceholder.visibility = View.VISIBLE
            binding.avatarError.text = validationResult
            binding.avatarError.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupFieldErrorReset()

        binding.avatarContainer.setOnClickListener {
            avatarPicker.launch("image/*")
        }

        binding.repeatPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                signUp()
                true
            } else {
                false
            }
        }

        binding.signUpButton.setOnClickListener {
            signUp()
        }
    }

    private fun setupFieldErrorReset() {
        binding.login.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.loginLayout.error = null
            }
        }

        binding.name.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.nameLayout.error = null
            }
        }

        binding.password.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.passwordLayout.error = null
            }
        }

        binding.repeatPassword.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.repeatPasswordLayout.error = null
            }
        }
    }

    private fun signUp() {
        val login = binding.login.text?.toString()?.trim().orEmpty()
        val name = binding.name.text?.toString()?.trim().orEmpty()
        val password = binding.password.text?.toString()?.trim().orEmpty()
        val repeatPassword = binding.repeatPassword.text?.toString()?.trim().orEmpty()

        var isValid = true

        if (login.isBlank()) {
            binding.loginLayout.error = getString(R.string.login_empty_error)
            isValid = false
        } else {
            binding.loginLayout.error = null
        }

        if (name.isBlank()) {
            binding.nameLayout.error = getString(R.string.name_empty_error)
            isValid = false
        } else {
            binding.nameLayout.error = null
        }

        if (password.isBlank()) {
            binding.passwordLayout.error = getString(R.string.password_empty_error)
            isValid = false
        } else {
            binding.passwordLayout.error = null
        }

        if (repeatPassword.isBlank()) {
            binding.repeatPasswordLayout.error = getString(R.string.repeat_password_empty_error)
            isValid = false
        } else if (password != repeatPassword) {
            binding.repeatPasswordLayout.error = getString(R.string.passwords_do_not_match_error)
            isValid = false
        } else {
            binding.repeatPasswordLayout.error = null
        }

        selectedAvatarUri?.let { uri ->
            val avatarError = validateAvatar(uri)

            if (avatarError != null) {
                binding.avatarError.text = avatarError
                binding.avatarError.visibility = View.VISIBLE
                isValid = false
            } else {
                binding.avatarError.visibility = View.GONE
            }
        }

        if (!isValid) {
            return
        }

        val avatarPart = selectedAvatarUri?.let { uri ->
            createAvatarPart(uri)
        }

        setLoading(true)

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.authRepository.signUp(
                    login = login,
                    password = password,
                    name = name,
                    avatar = avatarPart,
                )
            }.onSuccess {
                setLoading(false)

                Toast.makeText(
                    requireContext(),
                    R.string.sign_up_success,
                    Toast.LENGTH_SHORT,
                ).show()

                requireActivity().invalidateOptionsMenu()
                findNavController().navigateUp()
            }.onFailure { error ->
                setLoading(false)

                val messageRes = if (error is HttpException && error.code() == HTTP_BAD_REQUEST) {
                    R.string.sign_up_bad_request
                } else {
                    R.string.sign_up_bad_request
                }

                Toast.makeText(
                    requireContext(),
                    messageRes,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun createAvatarPart(uri: Uri): MultipartBody.Part? {
        return try {
            val mimeType = requireContext().contentResolver.getType(uri) ?: DEFAULT_IMAGE_MIME_TYPE
            val fileName = getFileName(uri) ?: DEFAULT_AVATAR_FILE_NAME

            val bytes = requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            } ?: return null

            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())

            MultipartBody.Part.createFormData(
                name = AVATAR_PART_NAME,
                filename = fileName,
                body = requestBody,
            )
        } catch (exception: Exception) {
            binding.avatarError.text = getString(R.string.avatar_read_error)
            binding.avatarError.visibility = View.VISIBLE
            null
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.loginLayout.isEnabled = !isLoading
        binding.nameLayout.isEnabled = !isLoading
        binding.passwordLayout.isEnabled = !isLoading
        binding.repeatPasswordLayout.isEnabled = !isLoading
        binding.avatarContainer.isEnabled = !isLoading
        binding.signUpButton.isEnabled = !isLoading

        // Если в layout нет progress — эта строка не нужна.
        // Оставляем только отключение полей и кнопки.
    }

    private fun validateAvatar(uri: Uri): String? {
        if (!isAllowedImageType(uri)) {
            return getString(R.string.avatar_format_error)
        }

        val size = getImageSize(uri) ?: return getString(R.string.avatar_read_error)
        val width = size.first
        val height = size.second

        if (width <= 0 || height <= 0) {
            return getString(R.string.avatar_read_error)
        }

        if (width > MAX_AVATAR_SIZE || height > MAX_AVATAR_SIZE) {
            return getString(R.string.avatar_size_error)
        }

        return null
    }

    private fun isAllowedImageType(uri: Uri): Boolean {
        val mimeType = requireContext().contentResolver.getType(uri)

        if (mimeType != null) {
            return mimeType in ALLOWED_IMAGE_TYPES
        }

        val fileName = getFileName(uri)?.lowercase().orEmpty()

        return fileName.endsWith(".jpg") ||
                fileName.endsWith(".jpeg") ||
                fileName.endsWith(".png")
    }

    private fun getImageSize(uri: Uri): Pair<Int, Int>? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getImageSizeByImageDecoder(uri)
        } else {
            getImageSizeByBitmapFactory(uri)
        }
    }

    private fun getImageSizeByImageDecoder(uri: Uri): Pair<Int, Int>? {
        return try {
            val source = ImageDecoder.createSource(requireContext().contentResolver, uri)

            var imageSize: Pair<Int, Int>? = null

            ImageDecoder.decodeDrawable(source) { decoder, info, _ ->
                imageSize = info.size.width to info.size.height
                decoder.setTargetSize(1, 1)
            }

            imageSize
        } catch (exception: Exception) {
            getImageSizeByBitmapFactory(uri)
        }
    }

    private fun getImageSizeByBitmapFactory(uri: Uri): Pair<Int, Int>? {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        return try {
            requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            } ?: return null

            options.outWidth to options.outHeight
        } catch (exception: Exception) {
            null
        }
    }

    private fun getFileName(uri: Uri): String? {
        val cursor = requireContext().contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (nameIndex >= 0 && it.moveToFirst()) {
                return it.getString(nameIndex)
            }
        }

        return null
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val HTTP_BAD_REQUEST = 400
        const val MAX_AVATAR_SIZE = 2048
        const val AVATAR_PART_NAME = "file"
        const val DEFAULT_IMAGE_MIME_TYPE = "image/jpeg"
        const val DEFAULT_AVATAR_FILE_NAME = "avatar.jpg"

        val ALLOWED_IMAGE_TYPES = setOf(
            "image/jpeg",
            "image/jpg",
            "image/png",
        )
    }
}