package ru.netology.nework.ui.events

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentEventDetailsBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Event
import ru.netology.nework.model.EventType
import ru.netology.nework.util.DateTimeFormatter
import ru.netology.nework.util.ExternalMediaOpener
import ru.netology.nework.util.MapOpener
import ru.netology.nework.util.SimpleImageLoader
import ru.netology.nework.util.StaticMapTileUrlResolver

class EventDetailsFragment : Fragment(R.layout.fragment_event_details) {

    private var _binding: FragmentEventDetailsBinding? = null
    private val binding: FragmentEventDetailsBinding
        get() = _binding ?: error("FragmentEventDetailsBinding is null")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentEventDetailsBinding.bind(view)

        val eventId = requireArguments().getLong(ARG_EVENT_ID)

        loadEvent(eventId)
    }

    private fun loadEvent(eventId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.eventsRepository.getEventById(eventId)
            }.onSuccess { event ->
                renderEvent(event)
            }.onFailure { error ->
                Log.e("EventDetailsFragment", "Event details loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.event_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()

                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private fun renderEvent(event: Event) {
        binding.attachmentImage.isVisible = event.attachment?.type == AttachmentType.IMAGE
        binding.attachmentContainer.isVisible =
            event.attachment?.type == AttachmentType.AUDIO ||
                    event.attachment?.type == AttachmentType.VIDEO

        when (event.attachment?.type) {
            AttachmentType.IMAGE -> {
                SimpleImageLoader.load(
                    imageView = binding.attachmentImage,
                    url = event.attachment.url,
                )

                binding.attachmentImage.setOnClickListener {
                    ExternalMediaOpener.open(requireContext(), event.attachment)
                }
            }

            AttachmentType.VIDEO -> {
                binding.attachmentIcon.setImageResource(R.drawable.ic_video)
                binding.attachment.text = getString(R.string.attachment_video)
            }

            AttachmentType.AUDIO -> {
                binding.attachmentIcon.setImageResource(R.drawable.ic_audio)
                binding.attachment.text = getString(R.string.attachment_audio)
            }

            null -> Unit
        }

        binding.attachmentContainer.setOnClickListener {
            ExternalMediaOpener.open(requireContext(), event.attachment)
        }

        binding.eventType.text = when (event.type) {
            EventType.ONLINE -> getString(R.string.event_type_online_short)
            EventType.OFFLINE -> getString(R.string.event_type_offline_short)
        }

        binding.eventDate.text = DateTimeFormatter.format(event.datetime)
        binding.content.text = event.content

        binding.speakersContainer.isVisible = event.speakers.isNotEmpty()
        binding.speakerAvatar1.isVisible = event.speakers.size >= 1
        binding.speakerAvatar2.isVisible = event.speakers.size >= 2
        binding.speakerAvatar3.isVisible = event.speakers.size >= 3

        binding.speakerAvatar1.text = event.speakers.getOrNull(0)?.firstOrNull()?.uppercase() ?: ""
        binding.speakerAvatar2.text = event.speakers.getOrNull(1)?.firstOrNull()?.uppercase() ?: ""
        binding.speakerAvatar3.text = event.speakers.getOrNull(2)?.firstOrNull()?.uppercase() ?: ""

        binding.likeCount.text = event.likes.toString()
        binding.likerAvatar1.text = "А"
        binding.likerAvatar2.text = "М"
        binding.likerAvatar3.text = "И"

        binding.participantsCount.text = event.participants.size.toString()
        binding.participantsContainer.isVisible = event.participants.isNotEmpty()
        binding.participantAvatar1.isVisible = event.participants.size >= 1
        binding.participantAvatar2.isVisible = event.participants.size >= 2

        binding.participantAvatar1.text = event.participants.getOrNull(0)?.firstOrNull()?.uppercase() ?: ""
        binding.participantAvatar2.text = event.participants.getOrNull(1)?.firstOrNull()?.uppercase() ?: ""

        binding.job.text = getString(
            R.string.author_job_format,
            event.authorJob ?: getString(R.string.looking_for_job),
        )

        binding.mapContainer.isVisible = event.coordinates != null

        event.coordinates?.let { coordinates ->
            binding.mapText.text = getString(
                R.string.location_selected_format,
                coordinates.latitude,
                coordinates.longitude,
            )

            SimpleImageLoader.load(
                imageView = binding.mapImage,
                url = StaticMapTileUrlResolver.resolve(
                    latitude = coordinates.latitude,
                    longitude = coordinates.longitude,
                ),
            )
        }

        binding.mapContainer.setOnClickListener {
            MapOpener.open(requireContext(), event.coordinates)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_EVENT_ID = "eventId"
    }
}