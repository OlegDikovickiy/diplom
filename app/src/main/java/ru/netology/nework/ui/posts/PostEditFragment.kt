package ru.netology.nework.ui.posts

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentPostEditBinding
import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Coordinates
import ru.netology.nework.util.SimpleImageLoader
import java.io.ByteArrayOutputStream

class PostEditFragment : Fragment() {

    private var _binding: FragmentPostEditBinding? = null
    private val binding: FragmentPostEditBinding
        get() = _binding ?: error("FragmentPostEditBinding is null")

    private var postId: Long = NEW_POST_ID
    private var selectedAttachment: Attachment? = null
    private var selectedAttachmentName: String? = null
    private var selectedCameraBitmap: Bitmap? = null
    private var selectedCoordinates: Coordinates? = null
    private var selectedMentionedUsers: List<String> = emptyList()
    private var link: String? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) {
            return@registerForActivityResult
        }

        selectedCameraBitmap = bitmap
        selectedAttachment = Attachment(
            url = CAMERA_ATTACHMENT_URL,
            type = AttachmentType.IMAGE,
        )
        selectedAttachmentName = getString(R.string.attachment_image)
        binding.attachmentError.visibility = View.GONE

        updateAttachmentInfo()
    }

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        handleSelectedAttachment(uri, AttachmentType.IMAGE)
    }

    private val audioPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        handleSelectedAttachment(uri, AttachmentType.AUDIO)
    }

    private val videoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        handleSelectedAttachment(uri, AttachmentType.VIDEO)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPostEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        postId = requireArguments().getLong(ARG_POST_ID, NEW_POST_ID)

        setupToolbarTitle()
        setupAppBarMenu()
        setupResultListeners()
        setupInitialPostData()
        setupClickListeners()
    }

    private fun setupToolbarTitle() {
        val title = if (postId == NEW_POST_ID) {
            getString(R.string.new_post)
        } else {
            getString(R.string.edit_post)
        }

        (requireActivity() as AppCompatActivity).supportActionBar?.title = title
    }

    private fun setupAppBarMenu() {
        val menuHost: MenuHost = requireActivity()

        menuHost.addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_post_edit, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    return when (menuItem.itemId) {
                        R.id.save -> {
                            savePost()
                            true
                        }

                        else -> false
                    }
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
    }

    private fun setupResultListeners() {
        val savedStateHandle = findNavController().currentBackStackEntry?.savedStateHandle ?: return

        savedStateHandle.getLiveData<Boolean>(KEY_LOCATION_SELECTED).observe(viewLifecycleOwner) { selected ->
            selectedCoordinates = if (selected) {
                val latitude = savedStateHandle.get<Double>(KEY_LOCATION_LATITUDE) ?: TEST_LATITUDE
                val longitude = savedStateHandle.get<Double>(KEY_LOCATION_LONGITUDE) ?: TEST_LONGITUDE

                Coordinates(
                    latitude = latitude,
                    longitude = longitude,
                )
            } else {
                null
            }

            updateLocationInfo()

            savedStateHandle.remove<Boolean>(KEY_LOCATION_SELECTED)
            savedStateHandle.remove<Double>(KEY_LOCATION_LATITUDE)
            savedStateHandle.remove<Double>(KEY_LOCATION_LONGITUDE)
        }

        savedStateHandle.getLiveData<ArrayList<String>>(KEY_MENTIONED_USERS).observe(viewLifecycleOwner) { users ->
            selectedMentionedUsers = users.toList()
            updateMentionedInfo()

            savedStateHandle.remove<ArrayList<String>>(KEY_MENTIONED_USERS)
        }
    }

    private fun setupInitialPostData() {
        if (postId == NEW_POST_ID) {
            updateAttachmentInfo()
            updateLocationInfo()
            updateMentionedInfo()
            updateLinkInfo()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.postsRepository.getPostById(postId)
            }.onSuccess { post ->
                binding.content.setText(post.content)

                link = post.link
                selectedAttachment = post.attachment
                selectedAttachmentName = post.attachment?.let { attachment ->
                    when (attachment.type) {
                        AttachmentType.IMAGE -> getString(R.string.attachment_image)
                        AttachmentType.VIDEO -> getString(R.string.attachment_video)
                        AttachmentType.AUDIO -> getString(R.string.attachment_audio)
                    }
                }

                selectedCoordinates = post.coordinates
                selectedMentionedUsers = post.mentionedUsers

                updateAttachmentInfo()
                updateLocationInfo()
                updateMentionedInfo()
                updateLinkInfo()
            }.onFailure { error ->
                Log.e("PostEditFragment", "Post loading for edit error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.post_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()

                findNavController().navigateUp()
            }
        }
    }

    private fun setupClickListeners() {
        binding.content.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.content.error = null
            }
        }

        binding.photoButton.setOnClickListener {
            cameraLauncher.launch(null)
        }

        binding.attachmentButton.setOnClickListener {
            showAttachmentDialog()
        }

        binding.locationButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_postEditFragment_to_locationPickerFragment,
                bundleOf(
                    ARG_LOCATION_SELECTED to (selectedCoordinates != null),
                    ARG_LOCATION_LATITUDE to (selectedCoordinates?.latitude ?: TEST_LATITUDE),
                    ARG_LOCATION_LONGITUDE to (selectedCoordinates?.longitude ?: TEST_LONGITUDE),
                ),
            )
        }

        binding.mentionedButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_postEditFragment_to_mentionedUsersPickerFragment,
                bundleOf(
                    ARG_SELECTED_USERS to selectedMentionedUsers.toTypedArray(),
                ),
            )
        }

        binding.removeAttachmentButton.setOnClickListener {
            selectedAttachment = null
            selectedAttachmentName = null
            selectedCameraBitmap = null
            binding.attachmentError.visibility = View.GONE
            updateAttachmentInfo()
        }
    }

    private fun showAttachmentDialog() {
        val actions = arrayOf(
            getString(R.string.choose_from_gallery),
            getString(R.string.choose_audio),
            getString(R.string.choose_video),
            getString(R.string.add_link),
            getString(R.string.clear_link),
        )

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.attachment)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> imagePicker.launch("image/*")
                    1 -> audioPicker.launch("audio/*")
                    2 -> videoPicker.launch("video/*")
                    3 -> showLinkDialog()
                    4 -> {
                        link = null
                        updateLinkInfo()
                    }
                }
            }
            .show()
    }

    private fun showLinkDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            setText(link.orEmpty())
            hint = getString(R.string.link_optional)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
            setPadding(48, 24, 48, 24)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.link)
            .setView(input)
            .setPositiveButton(R.string.apply) { _, _ ->
                link = input.text?.toString()?.trim()?.takeIf { it.isNotBlank() }
                updateLinkInfo()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun handleSelectedAttachment(uri: Uri?, type: AttachmentType) {
        if (uri == null) {
            return
        }

        val size = getFileSize(uri)

        if (size != null && size > MAX_ATTACHMENT_SIZE_BYTES) {
            binding.attachmentError.text = getString(R.string.attachment_size_error)
            binding.attachmentError.visibility = View.VISIBLE

            Toast.makeText(
                requireContext(),
                R.string.attachment_size_error,
                Toast.LENGTH_SHORT,
            ).show()

            return
        }

        selectedCameraBitmap = null
        selectedAttachment = Attachment(
            url = uri.toString(),
            type = type,
        )
        selectedAttachmentName = getFileName(uri) ?: getAttachmentTypeName(type)
        binding.attachmentError.visibility = View.GONE

        updateAttachmentInfo()
    }

    private fun savePost() {
        val content = binding.content.text?.toString()?.trim().orEmpty()

        if (content.isBlank()) {
            binding.content.error = getString(R.string.post_content_empty_error)
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                val attachmentForServer = uploadAttachmentIfNeeded()

                NetworkProvider.postsRepository.savePost(
                    id = postId,
                    content = content,
                    link = link,
                    attachment = attachmentForServer,
                    mentionedUsers = selectedMentionedUsers,
                    coordinates = selectedCoordinates,
                )
            }.onSuccess {
                Toast.makeText(
                    requireContext(),
                    if (postId == NEW_POST_ID) {
                        R.string.post_created
                    } else {
                        R.string.post_saved
                    },
                    Toast.LENGTH_SHORT,
                ).show()

                findNavController().navigateUp()
            }.onFailure { error ->
                Log.e("PostEditFragment", "Post save error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.post_save_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private suspend fun uploadAttachmentIfNeeded(): Attachment? {
        val attachment = selectedAttachment ?: return null

        val isLocalAttachment = attachment.url.startsWith("content://") ||
                attachment.url.startsWith("file://") ||
                attachment.url.startsWith("local://")

        if (!isLocalAttachment) {
            return attachment
        }

        val mediaPart = when {
            attachment.url == CAMERA_ATTACHMENT_URL && selectedCameraBitmap != null -> {
                createCameraMediaPart(selectedCameraBitmap ?: return null)
            }

            attachment.url.startsWith("content://") || attachment.url.startsWith("file://") -> {
                createUriMediaPart(Uri.parse(attachment.url), attachment.type)
            }

            else -> null
        } ?: return null

        val uploadedMediaId = NetworkProvider.mediaRepository.uploadMedia(mediaPart)

        return Attachment(
            url = uploadedMediaId,
            type = attachment.type,
        )
    }

    private fun createCameraMediaPart(bitmap: Bitmap): MultipartBody.Part {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)

        val requestBody = outputStream
            .toByteArray()
            .toRequestBody("image/jpeg".toMediaTypeOrNull())

        return MultipartBody.Part.createFormData(
            name = MEDIA_PART_NAME,
            filename = CAMERA_FILE_NAME,
            body = requestBody,
        )
    }

    private fun createUriMediaPart(
        uri: Uri,
        type: AttachmentType,
    ): MultipartBody.Part? {
        val mimeType = requireContext().contentResolver.getType(uri)
            ?: type.defaultMimeType()

        val fileName = getFileName(uri) ?: type.defaultFileName()

        val bytes = requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.readBytes()
        } ?: return null

        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())

        return MultipartBody.Part.createFormData(
            name = MEDIA_PART_NAME,
            filename = fileName,
            body = requestBody,
        )
    }

    private fun AttachmentType.defaultMimeType(): String {
        return when (this) {
            AttachmentType.IMAGE -> "image/jpeg"
            AttachmentType.VIDEO -> "video/mp4"
            AttachmentType.AUDIO -> "audio/mpeg"
        }
    }

    private fun AttachmentType.defaultFileName(): String {
        return when (this) {
            AttachmentType.IMAGE -> "image.jpg"
            AttachmentType.VIDEO -> "video.mp4"
            AttachmentType.AUDIO -> "audio.mp3"
        }
    }

    private fun updateAttachmentInfo() {
        val attachment = selectedAttachment

        if (attachment == null) {
            binding.attachmentPreviewContainer.visibility = View.GONE
            binding.attachmentPreview.setImageDrawable(null)
            binding.nonImageAttachmentPreview.visibility = View.GONE
            return
        }

        binding.attachmentPreviewContainer.visibility = View.VISIBLE

        when (attachment.type) {
            AttachmentType.IMAGE -> {
                binding.attachmentPreview.visibility = View.VISIBLE
                binding.nonImageAttachmentPreview.visibility = View.GONE

                val cameraBitmap = selectedCameraBitmap
                if (cameraBitmap != null) {
                    binding.attachmentPreview.setImageBitmap(cameraBitmap)
                } else if (
                    attachment.url.startsWith("content://") ||
                    attachment.url.startsWith("file://")
                ) {
                    binding.attachmentPreview.setImageURI(Uri.parse(attachment.url))
                } else {
                    SimpleImageLoader.load(
                        imageView = binding.attachmentPreview,
                        url = attachment.url,
                    )
                }
            }

            AttachmentType.AUDIO -> {
                binding.attachmentPreview.visibility = View.GONE
                binding.nonImageAttachmentPreview.visibility = View.VISIBLE
                binding.nonImageAttachmentIcon.setImageResource(R.drawable.ic_audio)
                binding.nonImageAttachmentText.text =
                    selectedAttachmentName ?: getString(R.string.attachment_audio)
            }

            AttachmentType.VIDEO -> {
                binding.attachmentPreview.visibility = View.GONE
                binding.nonImageAttachmentPreview.visibility = View.VISIBLE
                binding.nonImageAttachmentIcon.setImageResource(R.drawable.ic_video)
                binding.nonImageAttachmentText.text =
                    selectedAttachmentName ?: getString(R.string.attachment_video)
            }
        }
    }

    private fun updateLocationInfo() {
        val coordinates = selectedCoordinates

        if (coordinates == null) {
            binding.locationInfo.visibility = View.GONE
            return
        }

        binding.locationInfo.visibility = View.VISIBLE
        binding.locationInfo.text = getString(
            R.string.location_selected_format,
            coordinates.latitude,
            coordinates.longitude,
        )
    }

    private fun updateMentionedInfo() {
        if (selectedMentionedUsers.isEmpty()) {
            binding.mentionedInfo.visibility = View.GONE
            return
        }

        binding.mentionedInfo.visibility = View.VISIBLE
        binding.mentionedInfo.text = selectedMentionedUsers.joinToString()
    }

    private fun updateLinkInfo() {
        val currentLink = link

        if (currentLink.isNullOrBlank()) {
            binding.linkInfo.visibility = View.GONE
            return
        }

        binding.linkInfo.visibility = View.VISIBLE
        binding.linkInfo.text = currentLink
    }

    private fun getAttachmentTypeName(type: AttachmentType): String {
        return when (type) {
            AttachmentType.IMAGE -> getString(R.string.attachment_image)
            AttachmentType.VIDEO -> getString(R.string.attachment_video)
            AttachmentType.AUDIO -> getString(R.string.attachment_audio)
        }
    }

    private fun getFileSize(uri: Uri): Long? {
        val cursor = requireContext().contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null,
            null,
            null,
        )

        cursor?.use {
            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)

            if (sizeIndex >= 0 && it.moveToFirst()) {
                val size = it.getLong(sizeIndex)

                if (size >= 0) {
                    return size
                }
            }
        }

        return try {
            requireContext().contentResolver.openAssetFileDescriptor(uri, "r")?.use {
                it.length.takeIf { length -> length >= 0 }
            }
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
        const val ARG_POST_ID = "postId"
        const val NEW_POST_ID = 0L

        const val ARG_LOCATION_SELECTED = "locationSelected"
        const val ARG_LOCATION_LATITUDE = "locationLatitude"
        const val ARG_LOCATION_LONGITUDE = "locationLongitude"

        const val ARG_SELECTED_USERS = "selectedUsers"

        const val KEY_LOCATION_SELECTED = "selectedLocation"
        const val KEY_LOCATION_LATITUDE = "selectedLatitude"
        const val KEY_LOCATION_LONGITUDE = "selectedLongitude"
        const val KEY_MENTIONED_USERS = "selectedMentionedUsers"

        const val MAX_ATTACHMENT_SIZE_BYTES = 15L * 1024L * 1024L

        const val TEST_LATITUDE = 55.751244
        const val TEST_LONGITUDE = 37.618423

        const val CAMERA_ATTACHMENT_URL = "local://camera-photo"
        const val MEDIA_PART_NAME = "file"
        const val CAMERA_FILE_NAME = "camera-photo.jpg"
        const val JPEG_QUALITY = 90
    }
}