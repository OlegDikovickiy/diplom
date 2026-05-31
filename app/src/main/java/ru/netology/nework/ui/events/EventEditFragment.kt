package ru.netology.nework.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.BottomSheetEventOptionsBinding
import ru.netology.nework.databinding.FragmentEventEditBinding
import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Coordinates
import ru.netology.nework.model.EventType
import ru.netology.nework.util.DateTimeFormatter
import ru.netology.nework.util.SimpleImageLoader
import java.io.ByteArrayOutputStream
import java.util.Calendar

class EventEditFragment : Fragment() {

    private var _binding: FragmentEventEditBinding? = null
    private val binding: FragmentEventEditBinding
        get() = _binding ?: error("FragmentEventEditBinding is null")

    private var eventId: Long = NEW_EVENT_ID
    private var selectedAttachment: Attachment? = null
    private var selectedAttachmentName: String? = null
    private var selectedCameraBitmap: Bitmap? = null
    private var selectedCoordinates: Coordinates? = null
    private var selectedSpeakers: List<String> = emptyList()
    private var link: String? = null
    private var eventDatetime: Long = System.currentTimeMillis() + DAY_IN_MILLIS
    private var eventType: EventType = EventType.ONLINE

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
        _binding = FragmentEventEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        eventId = requireArguments().getLong(ARG_EVENT_ID, NEW_EVENT_ID)

        setupToolbarTitle()
        setupAppBarMenu()
        setupResultListeners()
        setupInitialEventData()
        setupClickListeners()
    }

    private fun setupToolbarTitle() {
        val title = if (eventId == NEW_EVENT_ID) {
            getString(R.string.new_event)
        } else {
            getString(R.string.edit_event)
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
                            saveEvent()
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

        savedStateHandle.getLiveData<ArrayList<String>>(KEY_SPEAKERS).observe(viewLifecycleOwner) { speakers ->
            selectedSpeakers = speakers.toList()
            updateSpeakersInfo()

            savedStateHandle.remove<ArrayList<String>>(KEY_SPEAKERS)
        }
    }

    private fun setupInitialEventData() {
        if (eventId == NEW_EVENT_ID) {
            updateEventOptionsInfo()
            updateAttachmentInfo()
            updateLocationInfo()
            updateSpeakersInfo()
            updateLinkInfo()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.getEventById(eventId)
            }.onSuccess { event ->
                binding.content.setText(event.content)

                eventDatetime = event.datetime
                eventType = event.type
                link = event.link
                selectedAttachment = event.attachment
                selectedAttachmentName = event.attachment?.let { attachment ->
                    when (attachment.type) {
                        AttachmentType.IMAGE -> getString(R.string.attachment_image)
                        AttachmentType.VIDEO -> getString(R.string.attachment_video)
                        AttachmentType.AUDIO -> getString(R.string.attachment_audio)
                    }
                }

                selectedCoordinates = event.coordinates
                selectedSpeakers = event.speakers

                updateEventOptionsInfo()
                updateAttachmentInfo()
                updateLocationInfo()
                updateSpeakersInfo()
                updateLinkInfo()
            }.onFailure { error ->
                Log.e("EventEditFragment", "Event loading for edit error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.event_loading_error,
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

        binding.speakersButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_eventEditFragment_to_speakersPickerFragment,
                bundleOf(ARG_SELECTED_SPEAKERS to selectedSpeakers.toTypedArray()),
            )
        }

        binding.locationButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_eventEditFragment_to_locationPickerFragment,
                bundleOf(
                    ARG_LOCATION_SELECTED to (selectedCoordinates != null),
                    ARG_LOCATION_LATITUDE to (selectedCoordinates?.latitude ?: TEST_LATITUDE),
                    ARG_LOCATION_LONGITUDE to (selectedCoordinates?.longitude ?: TEST_LONGITUDE),
                ),
            )
        }

        binding.eventOptionsButton.setOnClickListener {
            showEventOptionsBottomSheet()
        }

        binding.removeAttachmentButton.setOnClickListener {
            selectedAttachment = null
            selectedAttachmentName = null
            selectedCameraBitmap = null
            binding.attachmentError.visibility = View.GONE
            updateAttachmentInfo()
        }
    }

    private fun showEventOptionsBottomSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val sheetBinding = BottomSheetEventOptionsBinding.inflate(layoutInflater)

        sheetBinding.eventDate.setText(DateTimeFormatter.format(eventDatetime))

        when (eventType) {
            EventType.ONLINE -> sheetBinding.typeOnline.isChecked = true
            EventType.OFFLINE -> sheetBinding.typeOffline.isChecked = true
        }

        sheetBinding.eventDate.setOnClickListener {
            showDateTimePicker {
                sheetBinding.eventDate.setText(DateTimeFormatter.format(eventDatetime))
                updateEventOptionsInfo()
            }
        }

        sheetBinding.typeGroup.setOnCheckedChangeListener { _, checkedId ->
            eventType = if (checkedId == R.id.typeOffline) {
                EventType.OFFLINE
            } else {
                EventType.ONLINE
            }

            updateEventOptionsInfo()
        }

        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    private fun showDateTimePicker(onDateSelected: () -> Unit) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = eventDatetime
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)

                        eventDatetime = calendar.timeInMillis
                        onDateSelected()
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true,
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        ).show()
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

    private fun saveEvent() {
        val content = binding.content.text?.toString()?.trim().orEmpty()

        if (content.isBlank()) {
            binding.content.error = getString(R.string.event_content_empty_error)
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                val attachmentForServer = uploadAttachmentIfNeeded()

                NetworkProvider.eventsRepository.saveEvent(
                    id = eventId,
                    content = content,
                    datetime = eventDatetime,
                    type = eventType,
                    link = link,
                    attachment = attachmentForServer,
                    speakers = selectedSpeakers,
                    coordinates = selectedCoordinates,
                )
            }.onSuccess {
                Toast.makeText(
                    requireContext(),
                    if (eventId == NEW_EVENT_ID) {
                        R.string.event_created
                    } else {
                        R.string.event_saved
                    },
                    Toast.LENGTH_SHORT,
                ).show()

                findNavController().navigateUp()
            }.onFailure { error ->
                Log.e("EventEditFragment", "Event save error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.event_save_error,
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

    private fun updateEventOptionsInfo() {
        val typeText = when (eventType) {
            EventType.ONLINE -> getString(R.string.event_type_online_short)
            EventType.OFFLINE -> getString(R.string.event_type_offline_short)
        }

        binding.eventOptionsInfo.text = getString(
            R.string.event_options_info_format,
            DateTimeFormatter.format(eventDatetime),
            typeText,
        )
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

    private fun updateSpeakersInfo() {
        if (selectedSpeakers.isEmpty()) {
            binding.speakersInfo.visibility = View.GONE
            return
        }

        binding.speakersInfo.visibility = View.VISIBLE
        binding.speakersInfo.text = selectedSpeakers.joinToString()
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
        const val ARG_EVENT_ID = "eventId"
        const val NEW_EVENT_ID = 0L

        const val ARG_LOCATION_SELECTED = "locationSelected"
        const val ARG_LOCATION_LATITUDE = "locationLatitude"
        const val ARG_LOCATION_LONGITUDE = "locationLongitude"

        const val ARG_SELECTED_SPEAKERS = "selectedSpeakers"

        const val KEY_LOCATION_SELECTED = "selectedLocation"
        const val KEY_LOCATION_LATITUDE = "selectedLatitude"
        const val KEY_LOCATION_LONGITUDE = "selectedLongitude"
        const val KEY_SPEAKERS = "selectedSpeakers"

        const val MAX_ATTACHMENT_SIZE_BYTES = 15L * 1024L * 1024L

        const val TEST_LATITUDE = 55.751244
        const val TEST_LONGITUDE = 37.618423

        const val DAY_IN_MILLIS = 86_400_000L
        const val CAMERA_ATTACHMENT_URL = "local://camera-photo"

        const val MEDIA_PART_NAME = "file"
        const val CAMERA_FILE_NAME = "camera-photo.jpg"
        const val JPEG_QUALITY = 90
    }
}