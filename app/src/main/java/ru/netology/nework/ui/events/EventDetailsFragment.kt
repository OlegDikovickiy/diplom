package ru.netology.nework.ui.events

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import ru.netology.nework.R
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentEventDetailsBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.EventType
import ru.netology.nework.util.DateTimeFormatter

class EventDetailsFragment : Fragment(R.layout.fragment_event_details) {

    private var _binding: FragmentEventDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentEventDetailsBinding.bind(view)

        val eventId = requireArguments().getLong("eventId")
        val event = FakeRepository.getEventById(eventId) ?: return

        binding.attachment.isVisible = event.attachment != null
        binding.attachment.text = when (event.attachment?.type) {
            AttachmentType.IMAGE -> getString(R.string.attachment_image)
            AttachmentType.VIDEO -> getString(R.string.attachment_video)
            AttachmentType.AUDIO -> getString(R.string.attachment_audio)
            null -> ""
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

        binding.map.text = if (event.coordinates != null) {
            getString(
                R.string.map_marker_format,
                event.coordinates.latitude,
                event.coordinates.longitude,
            )
        } else {
            getString(R.string.no_coordinates)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}