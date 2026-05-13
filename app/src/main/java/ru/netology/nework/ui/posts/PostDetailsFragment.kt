package ru.netology.nework.ui.posts

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import ru.netology.nework.R
import ru.netology.nework.data.FakeRepository
import ru.netology.nework.databinding.FragmentPostDetailsBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.util.DateTimeFormatter

class PostDetailsFragment : Fragment(R.layout.fragment_post_details) {

    private var _binding: FragmentPostDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPostDetailsBinding.bind(view)

        val postId = requireArguments().getLong("postId")
        val post = FakeRepository.getPostById(postId) ?: return

        binding.published.text = DateTimeFormatter.format(post.published)
        binding.content.text = post.content

        binding.attachment.isVisible = post.attachment != null
        binding.attachment.text = when (post.attachment?.type) {
            AttachmentType.IMAGE -> getString(R.string.attachment_image)
            AttachmentType.VIDEO -> getString(R.string.attachment_video)
            AttachmentType.AUDIO -> getString(R.string.attachment_audio)
            null -> ""
        }

        binding.likeCount.text = post.likes.toString()

        val mentionedCount = post.mentionedUsers.size
        binding.mentionedCount.text = mentionedCount.toString()
        binding.mentionedContainer.isVisible = mentionedCount > 0

        binding.mentionedAvatar1.isVisible = mentionedCount >= 1
        binding.mentionedAvatar2.isVisible = mentionedCount >= 2

        binding.mentionedAvatar1.text = post.mentionedUsers
            .getOrNull(0)
            ?.removePrefix("@")
            ?.firstOrNull()
            ?.uppercase()
            ?: ""

        binding.mentionedAvatar2.text = post.mentionedUsers
            .getOrNull(1)
            ?.removePrefix("@")
            ?.firstOrNull()
            ?.uppercase()
            ?: ""

        binding.job.text = getString(
            R.string.author_job_format,
            post.authorJob ?: getString(R.string.looking_for_job),
        )

        binding.map.text = if (post.coordinates != null) {
            getString(
                R.string.map_marker_format,
                post.coordinates.latitude,
                post.coordinates.longitude,
            )
        } else {
            getString(R.string.no_coordinates)
        }

        binding.likerAvatar1.text = "А"
        binding.likerAvatar2.text = "М"
        binding.likerAvatar3.text = "И"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}